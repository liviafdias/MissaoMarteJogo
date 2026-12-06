package missao.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class NaveTest {

    private final Mapa mapa = new Mapa(2);

    @Test
    @DisplayName("A nave começa na plataforma de pouso (0,0)")
    void comecaNaPlataforma() {
        Nave nave = new Nave("T", 3, 3);
        assertTrue(mapa.ehBase(nave.getX(), nave.getY()));
    }

    @Test
    @DisplayName("Mover dentro do mapa atualiza a posição")
    void moverDentroDoMapa() {
        Nave nave = new Nave("T", 3, 3);
        assertTrue(nave.mover(Direcao.DIREITA, mapa));
        assertTrue(nave.mover(Direcao.CIMA, mapa));
        assertEquals(1, nave.getX());
        assertEquals(-1, nave.getY());
    }

    @Test
    @DisplayName("A nave não sai do mapa e continua no mesmo lugar")
    void naoSaiDoMapa() {
        Nave nave = new Nave("T", 3, 3);
        nave.mover(Direcao.ESQUERDA, mapa);
        nave.mover(Direcao.ESQUERDA, mapa);
        assertFalse(nave.mover(Direcao.ESQUERDA, mapa));
        assertEquals(-2, nave.getX());
        assertEquals(0, nave.getY());
    }

    @Test
    @DisplayName("Embarca passageiros só até a capacidade")
    void embarcaAteACapacidade() {
        Nave nave = new Nave("T", 2, 3);
        assertTrue(nave.embarcar(new Professor("P1", 1, 0)));
        assertTrue(nave.embarcar(new Engenheiro("E1", 2, 0)));
        assertTrue(nave.estaCheia());
        assertFalse(nave.embarcar(new Astronauta("A1", 0, 1)));
        assertEquals(2, nave.getQuantidadeEmbarcada());
    }

    @Test
    @DisplayName("As vidas não ficam negativas")
    void vidasNaoFicamNegativas() {
        Nave nave = new Nave("T", 1, 1);
        nave.perderVida();
        nave.perderVida();
        assertEquals(0, nave.getVidas());
        assertTrue(nave.semVidas());
    }
}
