package missao.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Fase 7: inimigo dos semestres, que anda uma casa por turno (dá para desviar). */
class ProcrastinacaoTest {

    @Test
    @DisplayName("Anda exatamente uma casa por turno, atravessando a borda no mapa toroidal")
    void andaUmaCasa() {
        Mapa mapa = Mapa.toroidal(2);
        Random random = new Random(3);
        Procrastinacao prova = new Procrastinacao(2, 2);
        for (int turno = 0; turno < 200; turno++) {
            int x = prova.getX();
            int y = prova.getY();
            prova.mover(random, mapa);
            assertEquals(1, mapa.distancia(x, y, prova.getX(), prova.getY()), "turno " + turno);
            assertTrue(mapa.contem(prova.getX(), prova.getY()));
        }
    }

    @Test
    @DisplayName("Sem casa livre ao redor, a prova fica onde estava (não pula duas casas)")
    void cercadaFicaParada() {
        Missao m = new Missao(Mapa.toroidal(2), new Nave("T", 1, 3));
        Procrastinacao prova = new Procrastinacao(2, 2);
        m.addInimigo(prova);
        m.addAsteroide(new Asteroide(1, 2));
        m.addAsteroide(new Asteroide(-2, 2)); // vizinha pela borda
        m.addAsteroide(new Asteroide(2, 1));
        m.addAsteroide(new Asteroide(2, -2)); // vizinha pela borda

        m.moverInimigos(new Random(5));

        assertEquals(2, prova.getX());
        assertEquals(2, prova.getY());
        assertEquals("Procrastinação", prova.getDescricao());
        assertEquals('Z', prova.getSimbolo());
    }
}
