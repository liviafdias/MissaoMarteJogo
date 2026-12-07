package missao.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Fase 7 — CT-01 e CT-02: mapa que atravessa a borda, e o mapa antigo intacto. */
class MapaToroidalTest {

    @Test
    @DisplayName("CT-01: sair por qualquer borda leva à borda oposta")
    void atravessaAsQuatroBordas() {
        Mapa mapa = Mapa.toroidal(2); // de -2 a 2
        Nave nave = new Nave("T", 1, 3);
        nave.mover(Direcao.DIREITA, mapa);
        nave.mover(Direcao.DIREITA, mapa);
        assertTrue(nave.mover(Direcao.DIREITA, mapa));
        assertEquals(-2, nave.getX(), "direita -> esquerda");
        assertTrue(nave.mover(Direcao.ESQUERDA, mapa));
        assertEquals(2, nave.getX(), "esquerda -> direita");

        Nave outra = new Nave("U", 1, 3);
        outra.mover(Direcao.CIMA, mapa);
        outra.mover(Direcao.CIMA, mapa);
        assertTrue(outra.mover(Direcao.CIMA, mapa));
        assertEquals(2, outra.getY(), "cima -> baixo");
        assertTrue(outra.mover(Direcao.BAIXO, mapa));
        assertEquals(-2, outra.getY(), "baixo -> cima");
    }

    @Test
    @DisplayName("CT-02: o mapa antigo continua bloqueando a borda")
    void mapaAntigoBloqueia() {
        Mapa mapa = new Mapa(2);
        Nave nave = new Nave("T", 1, 3);
        nave.mover(Direcao.DIREITA, mapa);
        nave.mover(Direcao.DIREITA, mapa);
        assertFalse(nave.mover(Direcao.DIREITA, mapa));
        assertEquals(2, nave.getX());
        assertFalse(mapa.ehToroidal());
    }

    @Test
    @DisplayName("Distância considera o atalho pela borda só no mapa toroidal")
    void distancia() {
        assertEquals(1, Mapa.toroidal(2).distancia(2, 0, -2, 0));
        assertEquals(4, new Mapa(2).distancia(2, 0, -2, 0));
        assertEquals(2, Mapa.toroidal(5).distancia(5, 5, -5, -5));
        assertEquals(-5, Mapa.toroidal(5).ajustar(6));
        assertEquals(5, Mapa.toroidal(5).ajustar(-6));
    }
}
