package missao.telas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.utils.Disposable;

/**
 * Recursos gráficos compartilhados por todas as telas: o SpriteBatch (que
 * desenha imagens e textos) e as fontes.
 *
 * Esses objetos ocupam memória de vídeo, que o Java não libera sozinho: por
 * isso são criados uma única vez e liberados em dispose(), chamado quando o
 * jogo fecha.
 */
public class Recursos implements Disposable {

    private final SpriteBatch batch;
    private final BitmapFont fonteTitulo;
    private final BitmapFont fonteTexto;
    private final BitmapFont fontePequena;

    public Recursos() {
        batch = new SpriteBatch();

        // A fonte DejaVu (licença livre, ver assets/fontes/LICENCA-DejaVu.txt)
        // é convertida em imagens de letras, já com os acentos do português.
        FreeTypeFontGenerator negrito = new FreeTypeFontGenerator(Gdx.files.internal("fontes/DejaVuSans-Bold.ttf"));
        FreeTypeFontGenerator normal = new FreeTypeFontGenerator(Gdx.files.internal("fontes/DejaVuSans.ttf"));
        fonteTitulo = gerar(negrito, 44, Color.ORANGE);
        fonteTexto = gerar(normal, 24, Color.WHITE);
        fontePequena = gerar(normal, 16, Color.LIGHT_GRAY);
        // O gerador só é necessário durante a criação das fontes
        negrito.dispose();
        normal.dispose();
    }

    private static BitmapFont gerar(FreeTypeFontGenerator gerador, int tamanho, Color cor) {
        FreeTypeFontParameter parametros = new FreeTypeFontParameter();
        parametros.size = tamanho;
        parametros.color = cor;
        return gerador.generateFont(parametros);
    }

    public SpriteBatch getBatch() {
        return batch;
    }

    public BitmapFont getFonteTitulo() {
        return fonteTitulo;
    }

    public BitmapFont getFonteTexto() {
        return fonteTexto;
    }

    public BitmapFont getFontePequena() {
        return fontePequena;
    }

    @Override
    public void dispose() {
        batch.dispose();
        fonteTitulo.dispose();
        fonteTexto.dispose();
        fontePequena.dispose();
    }
}
