package missao.telas;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TelaConfiguracaoTest {

    @Test
    @DisplayName("O nome aceita letras com acento, números e espaço, mas não vírgula nem aspas")
    void caracteresDoNome() {
        assertTrue(TelaConfiguracao.nomeAceita('L'));
        assertTrue(TelaConfiguracao.nomeAceita('í'));
        assertTrue(TelaConfiguracao.nomeAceita('7'));
        assertTrue(TelaConfiguracao.nomeAceita(' '));
        assertFalse(TelaConfiguracao.nomeAceita(','));
        assertFalse(TelaConfiguracao.nomeAceita('"'));
        assertFalse(TelaConfiguracao.nomeAceita('\b'));
    }
}
