package missao.telas;

import java.io.UncheckedIOException;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;

/**
 * Menu principal da versão gráfica. Além das opções do console, a parte03
 * acrescenta o ranking global, o histórico e a conta online.
 * Apagar o ranking local e sair pedem confirmação (S/N), como no console.
 *
 * Sprint 4: as opções viraram botões (toque ou clique). O número da opção
 * continua funcionando no teclado; os dois caminhos chegam ao mesmo método.
 * Fase 7.4: História, Controles e Opções (10 opções; a tecla 0 é Sair).
 */
public class TelaMenu extends TelaBase {

    private static final String[] OPCOES = {
        "1  Jogar",
        "2  História",
        "3  Controles",
        "4  Opções",
        "5  Ranking local",
        "6  Ranking global",
        "7  Meu histórico",
        "8  Conta online",
        "9  Apagar ranking",
        "0  Sair"
    };
    private static final int SAIR = 10;
    private static final float LARGURA_BOTAO = 360;
    private static final float ALTURA_BOTAO = 56;

    /** Pergunta de confirmação em aberto, se houver. */
    private enum Pergunta { NENHUMA, APAGAR_RANKING, SAIR }

    private Pergunta pergunta = Pergunta.NENHUMA;
    private String aviso = "";

    public TelaMenu(JogoMissaoMarte jogo) {
        super(jogo);
    }

    @Override
    public void show() {
        Gdx.app.log(JogoMissaoMarte.ETIQUETA, "TelaMenu.show()");
    }

    /** Remonta os botões conforme o estado: as 10 opções, ou Sim/Não durante uma pergunta. */
    private void montarBotoes() {
        botoes.limpar();
        if (pergunta != Pergunta.NENHUMA) {
            botoes.adicionar("sim", "Sim", 300, 50, 160, 64, true);
            botoes.adicionar("nao", "Não", 500, 50, 160, 64);
            return;
        }
        for (int i = 0; i < OPCOES.length; i++) {
            int coluna = i / 5;
            int linha = i % 5;
            float x = coluna == 0 ? 110 : 490;
            float y = 410 - linha * (ALTURA_BOTAO + 10);
            botoes.adicionar(String.valueOf(i + 1), OPCOES[i], x, y, LARGURA_BOTAO, ALTURA_BOTAO, i == 0);
        }
    }

    @Override
    protected void tratarEntrada() {
        montarBotoes();
        String tocado = botaoTocado();
        if (pergunta != Pergunta.NENHUMA) {
            tratarConfirmacao(tocado);
            return;
        }
        int[][] teclas = {
            { Input.Keys.NUM_1, Input.Keys.NUMPAD_1 }, { Input.Keys.NUM_2, Input.Keys.NUMPAD_2 },
            { Input.Keys.NUM_3, Input.Keys.NUMPAD_3 }, { Input.Keys.NUM_4, Input.Keys.NUMPAD_4 },
            { Input.Keys.NUM_5, Input.Keys.NUMPAD_5 }, { Input.Keys.NUM_6, Input.Keys.NUMPAD_6 },
            { Input.Keys.NUM_7, Input.Keys.NUMPAD_7 }, { Input.Keys.NUM_8, Input.Keys.NUMPAD_8 },
            { Input.Keys.NUM_9, Input.Keys.NUMPAD_9 }, { Input.Keys.NUM_0, Input.Keys.NUMPAD_0, Input.Keys.ESCAPE },
        };
        for (int opcao = 1; opcao <= OPCOES.length; opcao++) {
            if (apertou(teclas[opcao - 1]) || String.valueOf(opcao).equals(tocado)) {
                escolher(opcao);
                return;
            }
        }
    }

    /** Ponto único das opções: teclado e toque chegam aqui. */
    private void escolher(int opcao) {
        switch (opcao) {
            case 1:
                jogo.trocarTela(new TelaConfiguracao(jogo));
                break;
            case 2:
                jogo.trocarTela(TelaDeTexto.historia(jogo));
                break;
            case 3:
                jogo.trocarTela(TelaDeTexto.controles(jogo, telaDeToque()));
                break;
            case 4:
                jogo.trocarTela(new TelaOpcoes(jogo));
                break;
            case 5:
                jogo.trocarTela(new TelaRanking(jogo));
                break;
            case 6:
                jogo.trocarTela(new TelaRankingGlobal(jogo));
                break;
            case 7:
                jogo.trocarTela(new TelaHistorico(jogo));
                break;
            case 8:
                jogo.trocarTela(new TelaConta(jogo));
                break;
            case 9:
                pergunta = Pergunta.APAGAR_RANKING;
                break;
            default:
                pergunta = Pergunta.SAIR;
        }
    }

    private void tratarConfirmacao(String tocado) {
        if (apertou(Input.Keys.S) || "sim".equals(tocado)) {
            if (pergunta == Pergunta.SAIR) {
                Gdx.app.exit();
            } else {
                apagarRanking();
            }
            pergunta = Pergunta.NENHUMA;
        } else if (apertou(Input.Keys.N, Input.Keys.ESCAPE) || "nao".equals(tocado)) {
            aviso = "Operação cancelada.";
            pergunta = Pergunta.NENHUMA;
        }
    }

    private void apagarRanking() {
        try {
            jogo.getRanking().apagar();
            aviso = "Histórico de ranking apagado!";
        } catch (UncheckedIOException e) {
            aviso = e.getMessage();
        }
    }

    @Override
    protected void desenhar(SpriteBatch batch, float delta) {
        batch.begin();
        recursos.getFonteTitulo().draw(batch, "MISSÃO MARTE UNIFOR", 0, ALTURA - 120, LARGURA, Align.center, false);
        recursos.getFontePequena().draw(batch, "Graduação em Marte: leve as disciplinas ao Campus e chegue à Formatura",
                0, ALTURA - 185, LARGURA, Align.center, false);
        String situacao = jogo.getConta().conectado()
                ? "Conectado como " + jogo.getConta().getNome()
                : "Modo convidado (partidas só no ranking local)";
        recursos.getFontePequena().draw(batch, situacao, 0, ALTURA - 225, LARGURA, Align.center, false);

        if (pergunta == Pergunta.NENHUMA) {
            desenharBotoes(batch);
        }

        String rodape;
        if (pergunta == Pergunta.APAGAR_RANKING) {
            rodape = "Você realmente deseja apagar o ranking local? (S/N)";
        } else if (pergunta == Pergunta.SAIR) {
            rodape = "Você realmente deseja sair do jogo? (S/N)";
        } else {
            rodape = aviso;
        }
        if (pergunta == Pergunta.NENHUMA) {
            recursos.getFonteTexto().draw(batch, rodape, 0, 135, LARGURA, Align.center, false);
            String dica = telaDeToque() ? "Toque numa opção" : "Pressione o número da opção (ou clique)  |  ESC sai";
            recursos.getFontePequena().draw(batch, dica, 0, 40, LARGURA, Align.center, false);
        } else {
            recursos.getFonteTexto().draw(batch, rodape, 0, 160, LARGURA, Align.center, false);
            desenharBotoes(batch);
        }
        batch.end();
    }

    @Override
    public void hide() {
        Gdx.app.log(JogoMissaoMarte.ETIQUETA, "TelaMenu.hide()");
    }
}
