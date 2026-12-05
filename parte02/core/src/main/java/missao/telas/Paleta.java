package missao.telas;

import com.badlogic.gdx.graphics.Color;

/**
 * Cores da versão com formas simples (MM-05). Na MM-06, os círculos
 * coloridos serão substituídos por imagens (sprites).
 */
final class Paleta {

    static final Color CASA = new Color(0.22f, 0.12f, 0.10f, 1f);
    static final Color PLATAFORMA = new Color(0.95f, 0.55f, 0.10f, 1f);

    private Paleta() {
    }

    /** Cor de cada elemento, a partir do símbolo que o próprio elemento informa. */
    static Color corDo(char simbolo) {
        switch (simbolo) {
            case '^':
                return Color.CYAN;
            case 'P':
                return Color.GOLD;
            case 'E':
                return Color.LIME;
            case 'A':
                return Color.VIOLET;
            case 'o':
                return Color.GRAY;
            case '+':
                return Color.SCARLET;
            default:
                return Color.WHITE;
        }
    }
}
