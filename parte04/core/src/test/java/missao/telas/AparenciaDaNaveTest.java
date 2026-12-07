package missao.telas;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Fase 7.5: aparência da nave (só apresentação). */
class AparenciaDaNaveTest {

    @Test
    @DisplayName("Com 3 faltas permitidas: intacta, arranhada, muito danificada")
    void danoPorFaltas() {
        assertEquals(0, AparenciaDaNave.nivelDeDano(3, 3));
        assertEquals(1, AparenciaDaNave.nivelDeDano(2, 3));
        assertEquals(2, AparenciaDaNave.nivelDeDano(1, 3));
        assertEquals(2, AparenciaDaNave.nivelDeDano(0, 3));
    }

    @Test
    @DisplayName("Com mais vidas (partidas antigas), só a última fica muito danificada")
    void outrasQuantidades() {
        assertEquals(0, AparenciaDaNave.nivelDeDano(5, 5));
        assertEquals(1, AparenciaDaNave.nivelDeDano(4, 5));
        assertEquals(1, AparenciaDaNave.nivelDeDano(2, 5));
        assertEquals(2, AparenciaDaNave.nivelDeDano(1, 5));
    }

    @Test
    @DisplayName("A chama alterna entre os 3 quadros, 14 por segundo")
    void quadrosDaChama() {
        assertEquals(0, AparenciaDaNave.quadroDaChama(0f));
        assertEquals(1, AparenciaDaNave.quadroDaChama(1f / 14 + 0.001f));
        assertEquals(2, AparenciaDaNave.quadroDaChama(2f / 14 + 0.001f));
        assertEquals(0, AparenciaDaNave.quadroDaChama(3f / 14 + 0.001f));
    }
}
