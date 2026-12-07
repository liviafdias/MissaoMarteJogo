package missao.telas;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;

/**
 * O objetivo do jogo em três passos com ícones e setas: a nave, os livros e o
 * Campus. Desenhado na tela da História. Só desenho, sem regras.
 */
final class PassosDoObjetivo {

    private static final float LADO = 56;
    /** Altura que o desenho ocupa (ícones e três linhas de texto). */
    static final float ALTURA = 136;

    private PassosDoObjetivo() {
    }

    static void desenhar(SpriteBatch batch, Recursos recursos, float topo) {
        float[] centros = { 210, 480, 750 };
        Texture[] icones = { recursos.getImagem('^'), recursos.getImagem('L'), recursos.getPlataforma() };
        String[] textos = {
            "Você pilota a nave\n(direcional ou setas)",
            "Passe por cima dos livros\npara pegá-los",
            "Leve ao Campus: os pontos\nentram na entrega",
        };
        BitmapFont pequena = recursos.getFontePequena();
        Color antes = new Color(pequena.getColor());
        pequena.setColor(Color.WHITE);
        for (int i = 0; i < 3; i++) {
            batch.draw(icones[i], centros[i] - LADO / 2, topo - LADO, LADO, LADO);
            pequena.draw(batch, textos[i], centros[i] - 130, topo - LADO - 8, 260, Align.center, true);
        }
        pequena.setColor(antes);
        BitmapFont seta = recursos.getFonteTitulo();
        for (int i = 0; i < 2; i++) {
            seta.draw(batch, ">", (centros[i] + centros[i + 1]) / 2 - 20, topo - 6, 40, Align.center, false);
        }
    }
}
