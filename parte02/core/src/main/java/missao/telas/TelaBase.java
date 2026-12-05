package missao.telas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

/**
 * Base das telas: todas desenham em uma área virtual de 960 x 720, que o
 * FitViewport ajusta ao tamanho real da janela (ou da tela do celular)
 * mantendo a proporção.
 */
public abstract class TelaBase extends ScreenAdapter {

    public static final float LARGURA = 960;
    public static final float ALTURA = 720;

    protected final JogoMissaoMarte jogo;
    protected final Recursos recursos;
    protected final Viewport viewport = new FitViewport(LARGURA, ALTURA);

    protected TelaBase(JogoMissaoMarte jogo) {
        this.jogo = jogo;
        this.recursos = jogo.getRecursos();
    }

    @Override
    public final void render(float delta) {
        tratarEntrada();
        ScreenUtils.clear(0.06f, 0.03f, 0.10f, 1f);
        viewport.apply();
        SpriteBatch batch = recursos.getBatch();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        desenhar(batch, delta);
    }

    @Override
    public void resize(int largura, int altura) {
        viewport.update(largura, altura, true);
    }

    /** true se alguma das teclas foi apertada neste quadro. */
    protected static boolean apertou(int... teclas) {
        for (int tecla : teclas) {
            if (Gdx.input.isKeyJustPressed(tecla)) {
                return true;
            }
        }
        return false;
    }

    /** Lê teclado (ou toque) e decide o que fazer. */
    protected abstract void tratarEntrada();

    /** Desenha a tela. */
    protected abstract void desenhar(SpriteBatch batch, float delta);
}
