package missao.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MapaTest {

    @Test
    @DisplayName("Tamanho 2 vai de -2 a 2, com 25 casas")
    void limitesETotalDeCasas() {
        Mapa mapa = new Mapa(2);
        assertEquals(-2, mapa.getMin());
        assertEquals(2, mapa.getMax());
        assertEquals(25, mapa.totalDeCasas());
        assertTrue(mapa.contem(2, -2));
        assertFalse(mapa.contem(3, 0));
    }

    @Test
    @DisplayName("A plataforma de pouso fica na origem")
    void baseNaOrigem() {
        Mapa mapa = new Mapa(5);
        assertTrue(mapa.ehBase(0, 0));
        assertFalse(mapa.ehBase(0, 1));
    }

    @Test
    @DisplayName("Tamanho fora da faixa 2 a 15 é recusado")
    void tamanhoForaDaFaixa() {
        assertThrows(IllegalArgumentException.class, () -> new Mapa(1));
        assertThrows(IllegalArgumentException.class, () -> new Mapa(16));
    }

    @Test
    @DisplayName("Coordenadas sorteadas ficam sempre dentro do mapa")
    void coordenadaAleatoriaDentroDoMapa() {
        Mapa mapa = new Mapa(3);
        Random random = new Random(42);
        for (int i = 0; i < 1000; i++) {
            int c = mapa.coordenadaAleatoria(random);
            assertTrue(c >= -3 && c <= 3, "fora do mapa: " + c);
        }
    }
}
