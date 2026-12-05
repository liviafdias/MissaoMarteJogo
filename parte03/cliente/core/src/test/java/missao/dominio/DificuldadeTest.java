package missao.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DificuldadeTest {

    @Test
    @DisplayName("Converte o nome com ou sem acento, em qualquer caixa")
    void porNomeComESemAcento() {
        assertEquals(Dificuldade.FACIL, Dificuldade.porNome("FÁCIL"));
        assertEquals(Dificuldade.FACIL, Dificuldade.porNome("facil"));
        assertEquals(Dificuldade.MEDIO, Dificuldade.porNome("Médio"));
        assertEquals(Dificuldade.DIFICIL, Dificuldade.porNome("DIFICIL"));
    }

    @Test
    @DisplayName("Atalhos de teclado e textos inválidos não são aceitos no domínio")
    void recusaAtalhosETextoInvalido() {
        assertThrows(IllegalArgumentException.class, () -> Dificuldade.porNome("F"));
        assertThrows(IllegalArgumentException.class, () -> Dificuldade.porNome("1"));
        assertThrows(IllegalArgumentException.class, () -> Dificuldade.porNome("xyz"));
        assertThrows(IllegalArgumentException.class, () -> Dificuldade.porNome(""));
    }

    @Test
    @DisplayName("Quanto mais difícil, menos pontos e vidas e mais asteroides")
    void progressaoCoerente() {
        Dificuldade f = Dificuldade.FACIL;
        Dificuldade m = Dificuldade.MEDIO;
        Dificuldade d = Dificuldade.DIFICIL;
        assertTrue(f.getPontosIniciais() > m.getPontosIniciais() && m.getPontosIniciais() > d.getPontosIniciais());
        assertTrue(f.getVidas() > m.getVidas() && m.getVidas() > d.getVidas());
        assertTrue(f.getQuantidadeAsteroides() < m.getQuantidadeAsteroides()
                && m.getQuantidadeAsteroides() < d.getQuantidadeAsteroides());
    }
}
