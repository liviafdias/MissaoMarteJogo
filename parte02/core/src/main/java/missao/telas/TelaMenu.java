package missao.telas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;

/**
 * Menu principal da versão gráfica, com as mesmas opções do console.
 * Nesta etapa (MM-04), as opções 1 e 2 ainda mostram um aviso: a partida
 * gráfica é ligada na MM-05.
 */
public class TelaMenu extends TelaBase {

    private static final String[] OPCOES = {
        "1. Nova missão",
        "2. Ranking",
        "3. Apagar ranking",
        "4. Sair"
    };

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
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1) || Gdx.input.isKeyJustPressed(Input.Keys.NUMPAD_1)) {
            aviso = "A partida gráfica chega na próxima etapa (MM-05).";
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_2) || Gdx.input.isKeyJustPressed(Input.Keys.NUMPAD_2)
                || Gdx.input.isKeyJustPressed(Input.Keys.NUM_3) || Gdx.input.isKeyJustPressed(Input.Keys.NUMPAD_3)) {
            aviso = "O ranking gráfico chega na próxima etapa.";
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_4) || Gdx.input.isKeyJustPressed(Input.Keys.NUMPAD_4)
                || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            Gdx.app.exit();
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

        recursos.getFontePequena().draw(batch, aviso, 0, 150, LARGURA, Align.center, false);
        recursos.getFontePequena().draw(batch, "Pressione o número da opção  |  ESC sai", 0, 60, LARGURA, Align.center, false);
        batch.end();
    }

    @Override
    public void hide() {
        Gdx.app.log(JogoMissaoMarte.ETIQUETA, "TelaMenu.hide()");
    }
}
