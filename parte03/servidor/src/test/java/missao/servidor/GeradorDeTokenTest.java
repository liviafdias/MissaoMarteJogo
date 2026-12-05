package missao.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missao.servidor.autenticacao.GeradorDeToken;

class GeradorDeTokenTest {

    private final GeradorDeToken gerador = new GeradorDeToken();

    @Test
    @DisplayName("Tokens são diferentes a cada login")
    void tokensDiferentes() {
        assertNotEquals(gerador.novoToken(), gerador.novoToken());
    }

    @Test
    @DisplayName("O hash é sempre o mesmo para o mesmo token e tem 64 caracteres (SHA-256)")
    void hashEstavel() {
        String token = gerador.novoToken();
        assertEquals(gerador.hash(token), gerador.hash(token));
        assertEquals(64, gerador.hash(token).length());
        assertNotEquals(token, gerador.hash(token));
    }
}
