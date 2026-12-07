package missao.telas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Fase 7.4: opções de sons, música e vibração. */
class OpcoesDoJogoTest {

    @Test
    @DisplayName("Padrão: tudo ligado")
    void padrao() {
        OpcoesDoJogo opcoes = OpcoesDoJogo.padrao();
        assertTrue(opcoes.sons());
        assertTrue(opcoes.musica());
        assertTrue(opcoes.vibracao());
    }

    @Test
    @DisplayName("Cada opção liga e desliga sozinha, sem mexer nas outras")
    void alternar() {
        OpcoesDoJogo opcoes = OpcoesDoJogo.padrao();
        opcoes.alternarMusica();
        assertFalse(opcoes.musica());
        assertTrue(opcoes.sons());
        assertTrue(opcoes.vibracao());

        opcoes.alternarSons();
        opcoes.alternarVibracao();
        opcoes.alternarMusica();
        assertFalse(opcoes.sons());
        assertFalse(opcoes.vibracao());
        assertTrue(opcoes.musica());
    }

    @Test
    @DisplayName("Rótulo mostrado nos botões")
    void rotulo() {
        assertEquals("Ligado", OpcoesDoJogo.rotulo(true));
        assertEquals("Desligado", OpcoesDoJogo.rotulo(false));
    }
}
