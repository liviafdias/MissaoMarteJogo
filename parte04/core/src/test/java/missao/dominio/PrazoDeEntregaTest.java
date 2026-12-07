package missao.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** "Prazo de entrega": o relógio que persegue a nave. */
class PrazoDeEntregaTest {

    private final Random random = new Random(4);

    private static Missao missao() {
        return new Missao(Mapa.toroidal(5), new Nave("T", 2, 3));
    }

    @Test
    @DisplayName("Anda um passo a cada 3 turnos, pelo caminho mais curto até a nave")
    void persegueACada3Turnos() {
        Missao m = missao();
        m.getNave().setPosicao(3, 3);
        PrazoDeEntrega p = new PrazoDeEntrega(0, 3);
        m.addInimigo(p);

        m.moverInimigos(random);
        m.moverInimigos(random);
        assertEquals(0, p.getX(), "descansa nos 2 primeiros turnos");
        m.moverInimigos(random);
        assertEquals(1, p.getX());
        assertEquals(3, p.getY());
        for (int i = 0; i < 3; i++) {
            m.moverInimigos(random);
        }
        assertEquals(2, p.getX());
        for (int i = 0; i < 3; i++) {
            m.moverInimigos(random);
        }
        assertTrue(p.colideCom(m.getNave()), "chega à nave");
    }

    @Test
    @DisplayName("Usa o atalho pela borda e contorna pendências")
    void bordaEObstaculos() {
        Missao m = missao();
        m.getNave().setPosicao(-5, 2);
        PrazoDeEntrega p = new PrazoDeEntrega(5, 2); // vizinhos pela borda
        m.addInimigo(p);
        for (int i = 0; i < 3; i++) {
            m.moverInimigos(random);
        }
        assertTrue(p.colideCom(m.getNave()), "atravessou a borda");

        Missao outra = missao();
        outra.getNave().setPosicao(3, 3);
        PrazoDeEntrega q = new PrazoDeEntrega(1, 3);
        outra.addInimigo(q);
        outra.addAsteroide(new Asteroide(2, 3)); // bloqueia o caminho direto
        for (int i = 0; i < 3; i++) {
            outra.moverInimigos(random);
        }
        assertFalse(q.estaEm(2, 3), "não entra na pendência");
        assertEquals(1, outra.getMapa().distancia(q.getX(), q.getY(), 1, 3), "deu um passo para contornar");
    }

    @Test
    @DisplayName("No Campus a nave está segura: o prazo não entra lá")
    void campusSeguro() {
        Missao m = missao(); // nave no Campus (0,0)
        PrazoDeEntrega p = new PrazoDeEntrega(1, 0);
        m.addInimigo(p);
        for (int i = 0; i < 30; i++) {
            m.moverInimigos(random);
            assertFalse(m.getMapa().ehBase(p.getX(), p.getY()));
        }
    }

    @Test
    @DisplayName("Depois de pegar a nave, recua para pelo menos 4 casas de distância")
    void recuaDepoisDeColidir() {
        Missao m = missao();
        m.getNave().setPosicao(3, 3);
        PrazoDeEntrega p = new PrazoDeEntrega(3, 3);
        m.addInimigo(p);

        m.aposColisao(random);

        assertTrue(m.getMapa().distancia(p.getX(), p.getY(), 3, 3) >= 4);
        assertEquals('R', p.getSimbolo());
        assertEquals("Prazo de entrega (persegue)", p.getDescricao());
    }
}
