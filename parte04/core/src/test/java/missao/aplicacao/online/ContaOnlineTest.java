package missao.aplicacao.online;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ContaOnlineTest {

    private final ContaOnline conta = new ContaOnline();

    @Test
    @DisplayName("Começa em modo convidado, sem nome nem token")
    void comecaConvidado() {
        assertFalse(conta.conectado());
        assertNull(conta.getNome());
        assertThrows(IllegalStateException.class, conta::getToken);
    }

    @Test
    @DisplayName("Guarda a sessão ao entrar e esquece ao encerrar")
    void entrarESair() {
        conta.iniciar(new SessaoOnline("tok", "Lívia"));
        assertTrue(conta.conectado());
        assertEquals("Lívia", conta.getNome());
        assertEquals("tok", conta.getToken());

        conta.encerrar();
        assertFalse(conta.conectado());
    }

    @Test
    @DisplayName("Token recusado pelo servidor encerra a sessão e pede novo login")
    void sessaoExpirada() {
        conta.iniciar(new SessaoOnline("tok", "Lívia"));
        String mensagem = conta.mensagemPara(new FalhaOnline(FalhaOnline.Tipo.NAO_AUTORIZADO, "Token expirado."));
        assertFalse(conta.conectado());
        assertEquals("Sessão expirada. Entre na conta novamente.", mensagem);
    }

    @Test
    @DisplayName("Outras falhas não derrubam a sessão")
    void outraFalha() {
        conta.iniciar(new SessaoOnline("tok", "Lívia"));
        String mensagem = conta.mensagemPara(new FalhaOnline(FalhaOnline.Tipo.SEM_CONEXAO, "Sem conexão."));
        assertTrue(conta.conectado());
        assertEquals("Sem conexão.", mensagem);
    }
}
