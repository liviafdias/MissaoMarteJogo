package missao.telas;

import java.time.Clock;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Function;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;

import missao.aplicacao.GeradorDeMissao;
import missao.aplicacao.online.ContaOnline;
import missao.aplicacao.online.EnderecoDoServidor;
import missao.aplicacao.online.FalhaOnline;
import missao.aplicacao.online.ServicoOnline;
import missao.aplicacao.ranking.Ranking;
import missao.infraestrutura.ClienteHttpDoServidor;
import missao.infraestrutura.RankingEmArquivo;

/**
 * Classe principal do jogo gráfico, entregue ao libGDX pelo lançador de cada
 * plataforma (LancadorDesktop e AndroidLauncher).
 *
 * O libGDX chama os métodos abaixo em momentos definidos: é o ciclo de vida
 * da aplicação. Cada chamada é registrada no terminal com a etiqueta
 * "CicloDeVida", para que dê para observar a ordem em que acontecem.
 *
 * Também monta, uma vez, os objetos compartilhados pelas telas: o ranking,
 * o gerador de missões, o sorteio e o relógio (os mesmos da parte01) e, na
 * parte03, a conta online e o acesso ao servidor.
 */
public class JogoMissaoMarte extends Game {

    static final String ETIQUETA = "CicloDeVida";
    private static final String ARQUIVO_RANKING = "ranking.json";
    private static final String PREFERENCIAS = "missao-marte-unifor";
    private static final String CHAVE_SERVIDOR = "servidor";
    private static final String CHAVE_SONS = "sons";
    private static final String CHAVE_MUSICA = "musica";
    private static final String CHAVE_VIBRACAO = "vibracao";

    private Recursos recursos;
    private Ranking ranking;
    private GeradorDeMissao gerador;
    private Random random;
    private Clock relogio;
    private boolean primeiroQuadro = true;

    private final ContaOnline conta = new ContaOnline();
    private OpcoesDoJogo opcoes = OpcoesDoJogo.padrao();
    private Preferences preferencias;
    private String enderecoDoServidor;
    private ServicoOnline servicoOnline;
    /** Uma thread separada para falar com o servidor sem congelar a tela. */
    private ExecutorService threadDeRede;
    /** Endereço usado na primeira execução (cada plataforma pode indicar o seu). */
    private final String servidorPadrao;

    /** Desktop: servidor padrão em http://localhost:8080 (ou na variável MISSAO_SERVIDOR). */
    public JogoMissaoMarte() {
        this(System.getenv("MISSAO_SERVIDOR") != null ? System.getenv("MISSAO_SERVIDOR") : EnderecoDoServidor.PADRAO);
    }

    /** Permite ao lançador indicar outro servidor padrão (no emulador Android, http://10.0.2.2:8080). */
    public JogoMissaoMarte(String servidorPadrao) {
        this.servidorPadrao = servidorPadrao;
    }

    /** Uma vez, quando a aplicação abre: carrega recursos e mostra a primeira tela. */
    @Override
    public void create() {
        Gdx.app.log(ETIQUETA, "create()");
        recursos = new Recursos();
        random = new Random();
        relogio = Clock.systemDefaultZone();
        gerador = new GeradorDeMissao(random);
        // Gdx.files.local: pasta de onde o jogo roda no desktop; armazenamento do app no Android
        ranking = new Ranking(new RankingEmArquivo(Gdx.files.local(ARQUIVO_RANKING).file().toPath()));

        threadDeRede = Executors.newSingleThreadExecutor(tarefa -> {
            Thread thread = new Thread(tarefa, "missao-rede");
            thread.setDaemon(true); // não impede o jogo de fechar
            return thread;
        });
        // O endereço do servidor fica nas preferências do libGDX (arquivo do usuário, fora do projeto).
        // Na primeira vez, usa o padrão indicado pelo lançador da plataforma.
        preferencias = Gdx.app.getPreferences(PREFERENCIAS);
        opcoes = new OpcoesDoJogo(preferencias.getBoolean(CHAVE_SONS, true),
                preferencias.getBoolean(CHAVE_MUSICA, true), preferencias.getBoolean(CHAVE_VIBRACAO, true));
        aplicarOpcoes();
        String salvo = preferencias.getString(CHAVE_SERVIDOR, servidorPadrao);
        try {
            usarServidor(EnderecoDoServidor.normalizar(salvo));
        } catch (IllegalArgumentException e) {
            usarServidor(EnderecoDoServidor.PADRAO);
        }

        // Android: o botão Voltar chega ao jogo como tecla (em vez de fechar o app);
        // cada tela o trata como ESC.
        Gdx.input.setCatchKey(Input.Keys.BACK, true);

        setScreen(new TelaMenu(this));
    }

    /** Ao abrir e sempre que a janela muda de tamanho. */
    @Override
    public void resize(int largura, int altura) {
        Gdx.app.log(ETIQUETA, "resize(" + largura + ", " + altura + ")");
        super.resize(largura, altura);
    }

    /** A cada quadro (cerca de 60 vezes por segundo): a tela atual desenha. */
    @Override
    public void render() {
        if (primeiroQuadro) {
            // Mensagens de log sem acento: alguns terminais do Windows exibem acentos errado
            Gdx.app.log(ETIQUETA, "render() - primeiro quadro (depois repete ~60 vezes por segundo)");
            primeiroQuadro = false;
        }
        super.render();
    }

    /** Quando a aplicação perde o foco (janela minimizada; app para o fundo no Android). */
    @Override
    public void pause() {
        Gdx.app.log(ETIQUETA, "pause()");
        super.pause();
    }

    /** Quando a aplicação volta. */
    @Override
    public void resume() {
        Gdx.app.log(ETIQUETA, "resume()");
        super.resume();
    }

    /** Uma vez, ao fechar: libera a tela atual e os recursos gráficos. */
    @Override
    public void dispose() {
        Gdx.app.log(ETIQUETA, "dispose()");
        Screen atual = getScreen();
        if (atual != null) {
            atual.hide();
            atual.dispose();
        }
        threadDeRede.shutdownNow();
        recursos.dispose();
    }

    /** Troca de tela e libera a anterior, para não deixar recursos ativos. */
    public void trocarTela(Screen nova) {
        Screen anterior = getScreen();
        setScreen(nova);
        if (anterior != null) {
            anterior.dispose();
        }
    }

    public Recursos getRecursos() {
        return recursos;
    }

    public Ranking getRanking() {
        return ranking;
    }

    public GeradorDeMissao getGerador() {
        return gerador;
    }

    public Random getRandom() {
        return random;
    }

    public Clock getRelogio() {
        return relogio;
    }

    public OpcoesDoJogo getOpcoes() {
        return opcoes;
    }

    /** Aplica as opções (sons e música) e grava nas preferências para a próxima vez. */
    public void aplicarOpcoes() {
        recursos.setSonsLigados(opcoes.sons());
        recursos.setMusicaLigada(opcoes.musica());
        preferencias.putBoolean(CHAVE_SONS, opcoes.sons());
        preferencias.putBoolean(CHAVE_MUSICA, opcoes.musica());
        preferencias.putBoolean(CHAVE_VIBRACAO, opcoes.vibracao());
        preferencias.flush();
    }

    /** Vibra o aparelho (só no Android; no computador não faz nada), se a opção estiver ligada. */
    public void vibrar(int milissegundos) {
        if (opcoes.vibracao()) {
            Gdx.input.vibrate(milissegundos);
        }
    }

    public ContaOnline getConta() {
        return conta;
    }

    public String getEnderecoDoServidor() {
        return enderecoDoServidor;
    }

    /** Troca o servidor usado (endereço já padronizado) e lembra a escolha para a próxima vez. */
    public void usarServidor(String endereco) {
        if (!endereco.equals(enderecoDoServidor) && conta.conectado()) {
            conta.encerrar(); // o token só vale no servidor que o criou
        }
        enderecoDoServidor = endereco;
        servicoOnline = new ClienteHttpDoServidor(endereco);
        preferencias.putString(CHAVE_SERVIDOR, endereco);
        preferencias.flush();
    }

    /**
     * Executa uma chamada ao servidor na thread de rede e entrega o resultado
     * de volta à thread de desenho.
     *
     * Por que assim: uma requisição HTTP pode levar segundos. Se rodasse dentro
     * do render(), a janela congelaria. O libGDX só permite mexer na tela pela
     * thread de desenho, então a resposta volta por Gdx.app.postRunnable, que
     * agenda o código para o início do próximo quadro.
     */
    public <T> void executarOnline(Function<ServicoOnline, T> chamada,
                                   Consumer<T> aoConcluir, Consumer<FalhaOnline> aoFalhar) {
        ServicoOnline servico = servicoOnline;
        threadDeRede.execute(() -> {
            try {
                T resultado = chamada.apply(servico);
                Gdx.app.postRunnable(() -> aoConcluir.accept(resultado));
            } catch (FalhaOnline falha) {
                Gdx.app.postRunnable(() -> aoFalhar.accept(falha));
            } catch (RuntimeException e) {
                FalhaOnline falha = new FalhaOnline(FalhaOnline.Tipo.ERRO_DO_SERVIDOR, "Erro inesperado na comunicação.", e);
                Gdx.app.postRunnable(() -> aoFalhar.accept(falha));
            }
        });
    }
}
