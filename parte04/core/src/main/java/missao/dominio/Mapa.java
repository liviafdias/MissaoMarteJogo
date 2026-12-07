package missao.dominio;

import java.util.Random;

/**
 * Área jogável quadrada, de -tamanho a +tamanho nos dois eixos.
 * Os limites viajam juntos em um único objeto, em vez de quatro parâmetros.
 */
public class Mapa {

    public static final int TAMANHO_MINIMO = 2;
    public static final int TAMANHO_MAXIMO = 15;
    public static final int TAMANHO_PADRAO = 5;

    /** A plataforma de pouso fica sempre na origem. */
    public static final int BASE_X = 0;
    public static final int BASE_Y = 0;

    private final int tamanho;
    private final int min;
    private final int max;
    /** true: quem sai por uma borda entra pela borda oposta (fase 7, semestres). */
    private final boolean toroidal;

    public Mapa(int tamanho) {
        if (tamanho < TAMANHO_MINIMO || tamanho > TAMANHO_MAXIMO) {
            throw new IllegalArgumentException(
                    "Tamanho do mapa deve estar entre " + TAMANHO_MINIMO + " e " + TAMANHO_MAXIMO);
        }
        this.tamanho = tamanho;
        this.min = -tamanho;
        this.max = tamanho;
        this.toroidal = false;
    }

    /** Mapa com bordas que se ligam (sair pela direita entra pela esquerda, e assim por diante). */
    public static Mapa toroidal(int tamanho) {
        return new Mapa(tamanho, true);
    }

    private Mapa(int tamanho, boolean toroidal) {
        if (tamanho < TAMANHO_MINIMO || tamanho > TAMANHO_MAXIMO) {
            throw new IllegalArgumentException(
                    "Tamanho do mapa deve estar entre " + TAMANHO_MINIMO + " e " + TAMANHO_MAXIMO);
        }
        this.tamanho = tamanho;
        this.min = -tamanho;
        this.max = tamanho;
        this.toroidal = toroidal;
    }

    public boolean ehToroidal() {
        return toroidal;
    }

    private int lado() {
        return max - min + 1;
    }

    /** Leva uma coordenada para dentro do mapa, dando a volta pela borda oposta. */
    public int ajustar(int coordenada) {
        return Math.floorMod(coordenada - min, lado()) + min;
    }

    /** Distância em casas entre dois pontos, considerando o atalho pela borda no mapa toroidal. */
    public int distancia(int x1, int y1, int x2, int y2) {
        int dx = Math.abs(x1 - x2);
        int dy = Math.abs(y1 - y2);
        if (toroidal) {
            dx = Math.min(dx, lado() - dx);
            dy = Math.min(dy, lado() - dy);
        }
        return dx + dy;
    }

    public int getTamanho() {
        return tamanho;
    }

    public int getMin() {
        return min;
    }

    public int getMax() {
        return max;
    }

    public int totalDeCasas() {
        int lado = max - min + 1;
        return lado * lado;
    }

    public boolean contem(int x, int y) {
        return x >= min && x <= max && y >= min && y <= max;
    }

    public boolean ehBase(int x, int y) {
        return x == BASE_X && y == BASE_Y;
    }

    public int coordenadaAleatoria(Random random) {
        return random.nextInt(max - min + 1) + min;
    }
}
