package missao.telas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

/**
 * Base das telas: todas desenham em uma área virtual de 960 x 720, que o
 * FitViewport ajusta ao tamanho real da janela (ou da tela do celular)
 * mantendo a proporção.
 *
 * Na Sprint 4 (Android), a base também oferece botões de toque: cada tela
 * monta os seus em {@link #botoes}, desenha com {@link #desenharBotoes} e
 * pergunta {@link #botaoTocado()} a cada quadro. Os botões funcionam com o
 * dedo no celular e com o clique do mouse no computador.
 */
public abstract class TelaBase extends ScreenAdapter {

    public static final float LARGURA = 960;
    public static final float ALTURA = 720;

    protected final JogoMissaoMarte jogo;
    protected final Recursos recursos;
    protected final Viewport viewport = new FitViewport(LARGURA, ALTURA);
    protected final BotoesDeToque botoes = new BotoesDeToque();
    private final Vector2 pontoTocado = new Vector2();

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
        // Fundo em pixel art (céu e horizonte de Marte), igual em todas as telas
        batch.begin();
        batch.draw(recursos.getIcone("fundo"), 0, 0, LARGURA, ALTURA);
        batch.end();
        desenhar(batch, delta);
    }

    @Override
    public void resize(int largura, int altura) {
        viewport.update(largura, altura, true);
    }

    /**
     * true se alguma das teclas foi apertada neste quadro.
     * Quem pede ESC também recebe o botão Voltar do Android.
     */
    protected static boolean apertou(int... teclas) {
        for (int tecla : teclas) {
            if (Gdx.input.isKeyJustPressed(tecla)) {
                return true;
            }
            if (tecla == Input.Keys.ESCAPE && Gdx.input.isKeyJustPressed(Input.Keys.BACK)) {
                return true;
            }
        }
        return false;
    }

    /** true se o aparelho tem tela de toque (celular/tablet); false no computador. */
    protected static boolean telaDeToque() {
        return Gdx.input.isPeripheralAvailable(Input.Peripheral.MultitouchScreen);
    }

    /** true no quadro em que o dedo encostou na tela (ou o mouse clicou). */
    protected static boolean tocou() {
        return Gdx.input.justTouched();
    }

    /**
     * Id do botão tocado neste quadro, ou null. O ponto do toque vem em pixels
     * da tela real; o viewport converte para as coordenadas virtuais 960 x 720,
     * levando em conta as faixas pretas do FitViewport (retrato ou paisagem).
     */
    protected String botaoTocado() {
        return tocadoEm(botoes);
    }

    /** Igual a botaoTocado, para outro conjunto de áreas (ex.: campos de texto, que não são desenhados como botões). */
    protected String tocadoEm(BotoesDeToque areas) {
        if (!Gdx.input.justTouched()) {
            return null;
        }
        pontoTocado.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(pontoTocado);
        return areas.tocado(pontoTocado.x, pontoTocado.y);
    }

    /** Desenha os botões (chamar entre batch.begin() e batch.end()). */
    protected void desenharBotoes(SpriteBatch batch) {
        BitmapFont fonte = recursos.getFonteTexto();
        for (BotoesDeToque.Botao b : botoes.todos()) {
            batch.setColor(Paleta.BORDA_BOTAO);
            batch.draw(recursos.getPixel(), b.x, b.y, b.largura, b.altura);
            batch.setColor(b.destaque ? Paleta.FUNDO_BOTAO_DESTAQUE : Paleta.FUNDO_BOTAO);
            batch.draw(recursos.getPixel(), b.x + 2, b.y + 2, b.largura - 4, b.altura - 4);
            batch.setColor(Color.WHITE);
            fonte.draw(batch, b.texto, b.x, b.y + (b.altura + fonte.getCapHeight()) / 2, b.largura, Align.center, false);
        }
    }

    /** Lê teclado (ou toque) e decide o que fazer. */
    protected abstract void tratarEntrada();

    /** Desenha a tela. */
    protected abstract void desenhar(SpriteBatch batch, float delta);
}
