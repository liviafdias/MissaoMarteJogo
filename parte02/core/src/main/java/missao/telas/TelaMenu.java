package missao.telas;

import java.io.UncheckedIOException;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;

/**
 * Menu principal da versão gráfica, com as mesmas opções do console.
 * Apagar o ranking e sair pedem confirmação (S/N), como no console.
 */
public class TelaMenu extends TelaBase {

    private static final String[] OPCOES = {
        "1. Nova missão",
        "2. Ranking",
        "3. Apagar ranking",
        "4. Sair"
    };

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

    @Override
    protected void tratarEntrada() {
        if (pergunta != Pergunta.NENHUMA) {
            tratarConfirmacao();
            return;
        }
        if (apertou(Input.Keys.NUM_1, Input.Keys.NUMPAD_1)) {
            jogo.trocarTela(new TelaConfiguracao(jogo));
        } else if (apertou(Input.Keys.NUM_2, Input.Keys.NUMPAD_2)) {
            jogo.trocarTela(new TelaRanking(jogo));
        } else if (apertou(Input.Keys.NUM_3, Input.Keys.NUMPAD_3)) {
            pergunta = Pergunta.APAGAR_RANKING;
        } else if (apertou(Input.Keys.NUM_4, Input.Keys.NUMPAD_4, Input.Keys.ESCAPE)) {
            pergunta = Pergunta.SAIR;
        }
    }

    private void tratarConfirmacao() {
        if (apertou(Input.Keys.S)) {
            if (pergunta == Pergunta.SAIR) {
                Gdx.app.exit();
            } else {
                apagarRanking();
            }
            pergunta = Pergunta.NENHUMA;
        } else if (apertou(Input.Keys.N, Input.Keys.ESCAPE)) {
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
        recursos.getFontePequena().draw(batch, "Resgate os passageiros e volte à plataforma de pouso",
                0, ALTURA - 185, LARGURA, Align.center, false);

        float y = ALTURA - 290;
        for (String opcao : OPCOES) {
            recursos.getFonteTexto().draw(batch, opcao, LARGURA / 2 - 130, y);
            y -= 50;
        }

        String rodape;
        if (pergunta == Pergunta.APAGAR_RANKING) {
            rodape = "Você realmente deseja apagar o histórico de ranking? (S/N)";
        } else if (pergunta == Pergunta.SAIR) {
            rodape = "Você realmente deseja sair do jogo? (S/N)";
        } else {
            rodape = aviso;
        }
        recursos.getFonteTexto().draw(batch, rodape, 0, 150, LARGURA, Align.center, false);
        recursos.getFontePequena().draw(batch, "Pressione o número da opção  |  ESC sai", 0, 60, LARGURA, Align.center, false);
        batch.end();
    }

    @Override
    public void hide() {
        Gdx.app.log(JogoMissaoMarte.ETIQUETA, "TelaMenu.hide()");
    }
}
