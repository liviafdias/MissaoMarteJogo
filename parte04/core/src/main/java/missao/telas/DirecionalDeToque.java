package missao.telas;

import missao.dominio.Direcao;

/**
 * Geometria do direcional de toque (fase 7.3): um círculo na tela.
 *
 * A direção vem da posição do dedo em relação ao centro: vale o eixo
 * dominante (4 direções, sem diagonais). Perto do centro há uma zona morta,
 * onde nada acontece. Coordenadas do mundo virtual (y para cima, como no
 * libGDX). Sem libGDX: testável sozinha.
 */
final class DirecionalDeToque {

    /** Fração do raio, a partir do centro, que não escolhe direção. */
    static final float ZONA_MORTA = 0.25f;

    private final float centroX;
    private final float centroY;
    private final float raio;

    DirecionalDeToque(float centroX, float centroY, float raio) {
        this.centroX = centroX;
        this.centroY = centroY;
        this.raio = raio;
    }

    /** O toque começou dentro do círculo? */
    boolean contem(float x, float y) {
        float dx = x - centroX;
        float dy = y - centroY;
        return dx * dx + dy * dy <= raio * raio;
    }

    /** Direção indicada pelo dedo, ou null na zona morta. Fora do círculo continua valendo (arrastar). */
    Direcao direcaoNoPonto(float x, float y) {
        float dx = x - centroX;
        float dy = y - centroY;
        float minimo = raio * ZONA_MORTA;
        if (dx * dx + dy * dy < minimo * minimo) {
            return null;
        }
        if (Math.abs(dx) >= Math.abs(dy)) {
            return dx > 0 ? Direcao.DIREITA : Direcao.ESQUERDA;
        }
        return dy > 0 ? Direcao.CIMA : Direcao.BAIXO; // y para cima na tela = CIMA no jogo
    }

    float getCentroX() {
        return centroX;
    }

    float getCentroY() {
        return centroY;
    }

    float getRaio() {
        return raio;
    }
}
