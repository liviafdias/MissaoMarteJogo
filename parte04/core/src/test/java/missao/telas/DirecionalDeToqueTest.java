package missao.telas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missao.dominio.Direcao;

/** Fase 7.3: geometria do direcional (centro em 100,100, raio 80). */
class DirecionalDeToqueTest {

    private final DirecionalDeToque direcional = new DirecionalDeToque(100, 100, 80);

    @Test
    @DisplayName("Vale o eixo dominante: 4 direções, sem diagonais (y para cima = CIMA)")
    void direcoes() {
        assertEquals(Direcao.DIREITA, direcional.direcaoNoPonto(160, 110));
        assertEquals(Direcao.ESQUERDA, direcional.direcaoNoPonto(40, 90));
        assertEquals(Direcao.CIMA, direcional.direcaoNoPonto(110, 170));
        assertEquals(Direcao.BAIXO, direcional.direcaoNoPonto(95, 30));
    }

    @Test
    @DisplayName("Zona morta no centro não escolhe direção")
    void zonaMorta() {
        assertNull(direcional.direcaoNoPonto(100, 100));
        assertNull(direcional.direcaoNoPonto(110, 105));
    }

    @Test
    @DisplayName("Toque começa só dentro do círculo, mas arrastar para fora continua valendo")
    void dentroEFora() {
        assertTrue(direcional.contem(150, 100));
        assertFalse(direcional.contem(200, 100));
        assertEquals(Direcao.DIREITA, direcional.direcaoNoPonto(260, 120));
    }
}
