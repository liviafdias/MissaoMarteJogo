package missao.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Café e os elementos da Graduação em Marte no domínio. */
class CafeTest {

    @Test
    @DisplayName("Inimigos não entram na casa do café, e ela conta como ocupada (meteoros e sorteios evitam)")
    void cafeProtegido() {
        Missao m = new Missao(Mapa.toroidal(5), new Nave("T", 2, 3));
        m.addCafe(new Cafe(3, 3));
        PrazoDeEntrega prazo = new PrazoDeEntrega(3, 2);
        m.addInimigo(prazo);
        m.getNave().setPosicao(3, 4); // o café está no caminho direto
        Random random = new Random(5);
        for (int i = 0; i < 30; i++) {
            m.moverInimigos(random);
            assertFalse(prazo.estaEm(3, 3), "não pisa no café");
        }
        assertTrue(m.posicaoOcupada(3, 3));
    }

    @Test
    @DisplayName("A nave recupera faltas até o máximo do começo")
    void recuperarVida() {
        Nave nave = new Nave("T", 1, 3);
        assertFalse(nave.recuperarVida(), "já está no máximo");
        nave.perderVida();
        assertTrue(nave.recuperarVida());
        assertEquals(3, nave.getVidas());
        assertEquals(3, nave.getVidasMaximas());
    }

    @Test
    @DisplayName("elementoQueColidiu: inimigo tem prioridade sobre pendência; símbolos próprios")
    void colisaoESimbolos() {
        Missao m = new Missao(Mapa.toroidal(5), new Nave("T", 2, 3));
        Procrastinacao z = new Procrastinacao(1, 0);
        m.addInimigo(z);
        m.getNave().setPosicao(1, 0);
        assertSame(z, m.elementoQueColidiu());
        assertEquals('C', new Cafe(0, 1).getSimbolo());
        assertEquals('F', new Pendencia(0, 1).getSimbolo());
        assertEquals("Pendência", new Pendencia(0, 1).getDescricao());
    }
}
