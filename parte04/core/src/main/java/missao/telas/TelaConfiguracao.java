package missao.telas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;

import missao.aplicacao.Graduacao;
import missao.aplicacao.ModoDeJogo;

/**
 * Início da "Graduação em Marte" em dois passos: nome do piloto e modo de
 * jogo (Clássico ou Contra o tempo).
 *
 * Fase 7: o tamanho do mapa e a dificuldade deixaram de ser escolhidos aqui;
 * eles vêm de cada semestre (GradeDoCurso).
 *
 * O nome é digitado letra a letra: por isso esta tela usa um InputAdapter,
 * que recebe cada caractere digitado (keyTyped). Cada botão de toque é
 * traduzido para a tecla equivalente e passa pelo mesmo tratarTecla do
 * teclado: um só caminho de lógica. No celular, o teclado virtual abre
 * sozinho no passo do nome.
 */
public class TelaConfiguracao extends TelaBase {

    private static final int TAMANHO_MAXIMO_NOME = 15;

    private enum Passo { NOME, MODO }

    private Passo passo = Passo.NOME;
    private final StringBuilder nome = new StringBuilder();
    private ModoDeJogo modo = ModoDeJogo.CLASSICO;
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
        if (passo == Passo.NOME) {
            if (tecla == Input.Keys.BACKSPACE && nome.length() > 0) {
                nome.deleteCharAt(nome.length() - 1);
            } else if (confirmar) {
                passo = Passo.MODO;
            }
            return true;
        }
        // Passo MODO
        if (tecla == Input.Keys.LEFT || tecla == Input.Keys.UP || tecla == Input.Keys.C) {
            modo = ModoDeJogo.CLASSICO;
        } else if (tecla == Input.Keys.RIGHT || tecla == Input.Keys.DOWN || tecla == Input.Keys.T) {
            modo = ModoDeJogo.CONTRA_O_TEMPO;
        } else if (confirmar) {
            iniciarGraduacao();
        } else if (tecla == Input.Keys.BACKSPACE) {
            passo = Passo.NOME;
        }
        return true;
    }

    private void iniciarGraduacao() {
        String piloto = nome.toString().trim().isEmpty() ? "Piloto Anônimo" : nome.toString().trim();
        Graduacao graduacao = new Graduacao(modo, piloto, jogo.getGerador(), jogo.getRandom(), jogo.getRelogio());
        jogo.trocarTela(new TelaObjetivoDoSemestre(jogo, graduacao));
    }

    /** Botões do passo atual. O id de cada botão é o código da tecla equivalente. */
    private void montarBotoes() {
        botoes.limpar();
        float y = 75;
        float altura = 64;
        if (passo == Passo.NOME) {
            botoes.adicionar(tecla(Input.Keys.ESCAPE), "Voltar", 50, y, 200, altura);
            botoes.adicionar("teclado", "Teclado", 380, y, 200, altura);
            botoes.adicionar(tecla(Input.Keys.ENTER), "Avançar", 710, y, 200, altura, true);
        } else {
            botoes.adicionar(tecla(Input.Keys.BACKSPACE), "Voltar", 50, y, 200, altura);
            botoes.adicionar(tecla(Input.Keys.ENTER), "Começar", 710, y, 200, altura, true);
            // As duas opções de modo são cartões clicáveis (o texto é desenhado por cima)
            botoes.adicionar(tecla(Input.Keys.C), "", 144, ALTURA - 358, 672, 66, modo == ModoDeJogo.CLASSICO);
            botoes.adicionar(tecla(Input.Keys.T), "", 144, ALTURA - 428, 672, 66, modo == ModoDeJogo.CONTRA_O_TEMPO);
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
        recursos.getFonteTitulo().draw(batch, "GRADUAÇÃO EM MARTE", 0, ALTURA - 80, LARGURA, Align.center, false);

        float x = 160;
        recursos.getFontePequena().draw(batch, "Nome do piloto:", x, ALTURA - 170);
        recursos.getFonteTexto().draw(batch,
                (passo == Passo.NOME ? "> " : "  ") + nome + (passo == Passo.NOME && cursorVisivel ? "_" : ""),
                x, ALTURA - 200);

        desenharBotoes(batch); // antes do texto: os cartões dos modos ficam por baixo dele
        if (passo == Passo.MODO) {
            recursos.getFontePequena().draw(batch, "Modo de jogo:", x, ALTURA - 270);
            desenharModo(batch, ModoDeJogo.CLASSICO, x, ALTURA - 300,
                    "4 semestres. Cuidado com os créditos e as faltas.");
            desenharModo(batch, ModoDeJogo.CONTRA_O_TEMPO, x, ALTURA - 370,
                    "Os mesmos semestres, com combustível medido em segundos.");
        }

        recursos.getFontePequena().draw(batch, instrucao(), 0, 170, LARGURA, Align.center, false);
        if (!telaDeToque()) { // no celular, os botões já dizem o que fazer
            recursos.getFontePequena().draw(batch, "ENTER avança  |  BACKSPACE volta  |  ESC cancela",
                    0, 50, LARGURA, Align.center, false);
        }
        batch.end();
    }

    private void desenharModo(SpriteBatch batch, ModoDeJogo opcao, float x, float y, String descricao) {
        boolean escolhido = modo == opcao;
        Color original = new Color(recursos.getFonteTexto().getColor());
        recursos.getFonteTexto().setColor(escolhido ? Paleta.TEXTO_GANHO : Color.LIGHT_GRAY);
        recursos.getFonteTexto().draw(batch, (escolhido ? "> " : "  ") + opcao, x, y);
        recursos.getFonteTexto().setColor(original);
        recursos.getFontePequena().draw(batch, descricao, x + 40, y - 32);
    }

    private String instrucao() {
        if (passo == Passo.NOME) {
            return "Digite o nome (até " + TAMANHO_MAXIMO_NOME + " letras). Sem nome = Piloto Anônimo.";
        }
        return ""; // na escolha do modo os botões já bastam
    }
}
