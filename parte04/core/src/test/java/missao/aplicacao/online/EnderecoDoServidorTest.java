package missao.aplicacao.online;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class EnderecoDoServidorTest {

    @Test
    @DisplayName("Acrescenta http:// e tira barras e espaços do fim")
    void padroniza() {
        assertEquals("http://localhost:8080", EnderecoDoServidor.normalizar("localhost:8080"));
        assertEquals("http://10.0.2.2:8080", EnderecoDoServidor.normalizar("  http://10.0.2.2:8080/ "));
        assertEquals("https://missao.exemplo.com", EnderecoDoServidor.normalizar("https://missao.exemplo.com//"));
    }

    @Test
    @DisplayName("Vazio ou com espaço no meio é recusado")
    void invalido() {
        assertThrows(IllegalArgumentException.class, () -> EnderecoDoServidor.normalizar(""));
        assertThrows(IllegalArgumentException.class, () -> EnderecoDoServidor.normalizar(null));
        assertThrows(IllegalArgumentException.class, () -> EnderecoDoServidor.normalizar("http://"));
        assertThrows(IllegalArgumentException.class, () -> EnderecoDoServidor.normalizar("local host"));
    }
}
