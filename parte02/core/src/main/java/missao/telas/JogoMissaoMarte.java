package missao.telas;

import java.time.Clock;
import java.util.Random;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;

import missao.aplicacao.GeradorDeMissao;
import missao.aplicacao.ranking.Ranking;
import missao.infraestrutura.RankingEmArquivo;

/**
 * Classe principal do jogo gráfico, entregue ao libGDX pelo lançador de cada
 * plataforma (desktop agora, Android na Sprint 4).
 *
 * O libGDX chama os métodos abaixo em momentos definidos: é o ciclo de vida
 * da aplicação. Cada chamada é registrada no terminal com a etiqueta
 * "CicloDeVida", para que dê para observar a ordem em que acontecem.
 *
 * Também monta, uma vez, os objetos compartilhados pelas telas: o ranking,
 * o gerador de missões, o sorteio e o relógio (os mesmos da parte01).
 */
public class JogoMissaoMarte extends Game {

    static final String ETIQUETA = "CicloDeVida";
    private static final String ARQUIVO_RANKING = "ranking.json";

    private Recursos recursos;
    private Ranking ranking;
    private GeradorDeMissao gerador;
    private Random random;
    private Clock relogio;
    private boolean primeiroQuadro = true;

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
}
