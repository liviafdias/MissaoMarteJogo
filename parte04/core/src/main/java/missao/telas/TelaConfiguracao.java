package missao.telas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;

import missao.dominio.Dificuldade;
import missao.dominio.Mapa;

/**
 * Configuração da missão em três passos, como no console:
 * nome do piloto, tamanho do mapa e dificuldade.
 *
 * O nome é digitado letra a letra: por isso esta tela usa um InputAdapter,
 * que recebe cada caractere digitado (keyTyped), em vez de verificar teclas
 * a cada quadro.
 *
 * Sprint 4: cada passo tem botões de toque. Um botão é traduzido para a tecla
 * equivalente e passa pelo mesmo tratarTecla do teclado: um só caminho de lógica.
 * No celular, o teclado virtual abre sozinho no passo do nome.
 */
public class TelaConfiguracao extends TelaBase {

    private static final int TAMANHO_MAXIMO_NOME = 15;

    private enum Passo { NOME, MAPA, DIFICULDADE }

    private Passo passo = Passo.NOME;
    private final StringBuilder nome = new StringBuilder();
    private int tamanhoMapa = Mapa.TAMANHO_PADRAO;
    private Dificuldade dificuldade = Dificuldade.MEDIO;
    private float tempo;

    private final InputAdapter teclado = new InputAdapter() {
        @Override
        public boolean keyTyped(char caractere) {
            if (passo == Passo.NOME && nomeAceita(caractere) && nome.length() < TAMANHO_MAXIMO_NOME) {
                nome.append(caractere);
                return true;
            }
            return false;
        }

        @Override
        public boolean keyDown(int tecla) {
            return tratarTecla(tecla);
        }
    };

    public TelaConfiguracao(JogoMissaoMarte jogo) {
        super(jogo);
        // Conectado: o nome da conta já vem preenchido (dá para apagar e trocar)
        if (jogo.getConta().conectado()) {
            for (char c : jogo.getConta().getNome().toCharArray()) {
                if (nomeAceita(c) && nome.length() < TAMANHO_MAXIMO_NOME) {
                    nome.append(c);
                }
            }
        }
    }

    /** Letras (com acento), números, espaço, ponto e hífen; sem vírgulas nem aspas. */
    static boolean nomeAceita(char caractere) {
        return Character.isLetterOrDigit(caractere) || caractere == ' ' || caractere == '.' || caractere == '-';
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(teclado);
        atualizarTecladoVirtual();
    }

    @Override
    public void hide() {
        Gdx.input.setOnscreenKeyboardVisible(false);
        Gdx.input.setInputProcessor(null);
    }

    /** No celular, o teclado virtual só fica aberto no passo do nome. */
    private void atualizarTecladoVirtual() {
        if (telaDeToque() && jogo.getScreen() == this) { // não reabre depois de trocar de tela
            Gdx.input.setOnscreenKeyboardVisible(passo == Passo.NOME);
        }
    }

    private boolean tratarTecla(int tecla) {
        boolean tratada = tratarTeclaNoPasso(tecla == Input.Keys.BACK ? Input.Keys.ESCAPE : tecla);
        atualizarTecladoVirtual();
        return tratada;
    }

    private boolean tratarTeclaNoPasso(int tecla) {
        if (tecla == Input.Keys.ESCAPE) {
            jogo.trocarTela(new TelaMenu(jogo));
            return true;
        }
        boolean confirmar = tecla == Input.Keys.ENTER || tecla == Input.Keys.NUMPAD_ENTER;
        switch (passo) {
            case NOME:
                if (tecla == Input.Keys.BACKSPACE && nome.length() > 0) {
                    nome.deleteCharAt(nome.length() - 1);
                } else if (confirmar) {
                    passo = Passo.MAPA;
                }
                return true;
            case MAPA:
                if (tecla == Input.Keys.LEFT || tecla == Input.Keys.DOWN) {
                    tamanhoMapa = Math.max(Mapa.TAMANHO_MINIMO, tamanhoMapa - 1);
                } else if (tecla == Input.Keys.RIGHT || tecla == Input.Keys.UP) {
                    tamanhoMapa = Math.min(Mapa.TAMANHO_MAXIMO, tamanhoMapa + 1);
                } else if (confirmar) {
                    passo = Passo.DIFICULDADE;
                } else if (tecla == Input.Keys.BACKSPACE) {
                    passo = Passo.NOME;
                }
                return true;
            case DIFICULDADE:
                if (tecla == Input.Keys.LEFT || tecla == Input.Keys.DOWN) {
                    dificuldade = vizinha(-1);
                } else if (tecla == Input.Keys.RIGHT || tecla == Input.Keys.UP) {
                    dificuldade = vizinha(+1);
                } else if (tecla == Input.Keys.F) {
                    dificuldade = Dificuldade.FACIL;
                } else if (tecla == Input.Keys.M) {
                    dificuldade = Dificuldade.MEDIO;
                } else if (tecla == Input.Keys.D) {
                    dificuldade = Dificuldade.DIFICIL;
                } else if (confirmar) {
                    iniciarMissao();
                } else if (tecla == Input.Keys.BACKSPACE) {
                    passo = Passo.MAPA;
                }
                return true;
            default:
                return false;
        }
    }

    private Dificuldade vizinha(int passoNaLista) {
        Dificuldade[] todas = Dificuldade.values();
        int indice = Math.max(0, Math.min(todas.length - 1, dificuldade.ordinal() + passoNaLista));
        return todas[indice];
    }

    private void iniciarMissao() {
        String piloto = nome.toString().trim().isEmpty() ? "Piloto Anônimo" : nome.toString().trim();
        jogo.trocarTela(new TelaPartida(jogo, piloto, new Mapa(tamanhoMapa), dificuldade));
    }

    /** Botões do passo atual. O id de cada botão é o código da tecla equivalente. */
    private void montarBotoes() {
        botoes.limpar();
        float y = 75;
        float altura = 64;
        switch (passo) {
            case NOME:
                botoes.adicionar(tecla(Input.Keys.ESCAPE), "Voltar", 50, y, 200, altura);
                botoes.adicionar("teclado", "Teclado", 380, y, 200, altura);
                botoes.adicionar(tecla(Input.Keys.ENTER), "Avançar", 710, y, 200, altura, true);
                break;
            case MAPA:
                botoes.adicionar(tecla(Input.Keys.BACKSPACE), "Voltar", 50, y, 200, altura);
                botoes.adicionar(tecla(Input.Keys.LEFT), "-", 270, y, 200, altura);
                botoes.adicionar(tecla(Input.Keys.RIGHT), "+", 490, y, 200, altura);
                botoes.adicionar(tecla(Input.Keys.ENTER), "Avançar", 710, y, 200, altura, true);
                break;
            default:
                botoes.adicionar(tecla(Input.Keys.BACKSPACE), "Voltar", 40, y, 168, altura);
                botoes.adicionar(tecla(Input.Keys.F), "Fácil", 218, y, 168, altura);
                botoes.adicionar(tecla(Input.Keys.M), "Médio", 396, y, 168, altura);
                botoes.adicionar(tecla(Input.Keys.D), "Difícil", 574, y, 168, altura);
                botoes.adicionar(tecla(Input.Keys.ENTER), "Decolar", 752, y, 168, altura, true);
        }
    }

    private static String tecla(int codigo) {
        return String.valueOf(codigo);
    }

    @Override
    protected void tratarEntrada() {
        // O teclado chega pelo InputAdapter; aqui só os toques nos botões.
        montarBotoes();
        String tocado = botaoTocado();
        if (tocado == null) {
            return;
        }
        if (tocado.equals("teclado")) {
            Gdx.input.setOnscreenKeyboardVisible(true);
        } else {
            tratarTecla(Integer.parseInt(tocado));
        }
    }

    @Override
    protected void desenhar(SpriteBatch batch, float delta) {
        tempo += delta;
        boolean cursorVisivel = ((int) (tempo * 2)) % 2 == 0;

        batch.begin();
        recursos.getFonteTitulo().draw(batch, "NOVA MISSÃO", 0, ALTURA - 90, LARGURA, Align.center, false);

        float x = 200;
        desenharCampo(batch, x, ALTURA - 220, Passo.NOME, "Nome do piloto:",
                nome + (passo == Passo.NOME && cursorVisivel ? "_" : ""));
        desenharCampo(batch, x, ALTURA - 320, Passo.MAPA, "Tamanho do mapa:",
                String.format("< %d >   (de %d a %d)", tamanhoMapa, -tamanhoMapa, tamanhoMapa));
        desenharCampo(batch, x, ALTURA - 420, Passo.DIFICULDADE, "Dificuldade:",
                String.format("< %s >   %d pontos, %d vidas", dificuldade,
                        dificuldade.getPontosIniciais(), dificuldade.getVidas()));

        recursos.getFontePequena().draw(batch, instrucao(), 0, 170, LARGURA, Align.center, false);
        desenharBotoes(batch);
        recursos.getFontePequena().draw(batch, "ENTER avança  |  BACKSPACE volta  |  ESC cancela",
                0, 50, LARGURA, Align.center, false);
        batch.end();
    }

    private void desenharCampo(SpriteBatch batch, float x, float y, Passo dono, String rotulo, String valor) {
        boolean ativo = passo == dono;
        boolean jaPreenchido = passo.ordinal() > dono.ordinal();
        if (!ativo && !jaPreenchido) {
            return;
        }
        recursos.getFontePequena().draw(batch, rotulo, x, y + 30);
        recursos.getFonteTexto().draw(batch, (ativo ? "> " : "  ") + valor, x, y);
    }

    private String instrucao() {
        switch (passo) {
            case NOME:
                return "Digite o nome (até " + TAMANHO_MAXIMO_NOME + " letras). Sem nome = Piloto Anônimo.";
            case MAPA:
                return "Use - e + (ou as setas) para escolher o tamanho.";
            default:
                return "Escolha a dificuldade (ou F, M, D) e decole.";
        }
    }
}
