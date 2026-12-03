package missao.console;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missao.aplicacao.Comando;

class TecladoTest {

    @Test
    @DisplayName("Teclas viram comandos, com maiúscula ou minúscula")
    void teclasViramComandos() {
        assertEquals(Comando.MOVER_CIMA, Teclado.paraComando('w'));
        assertEquals(Comando.MOVER_BAIXO, Teclado.paraComando('S'));
        assertEquals(Comando.MOVER_ESQUERDA, Teclado.paraComando('a'));
        assertEquals(Comando.MOVER_DIREITA, Teclado.paraComando('d'));
        assertEquals(Comando.EMBARCAR, Teclado.paraComando('c'));
        assertEquals(Comando.ABANDONAR, Teclado.paraComando('Q'));
    }

    @Test
    @DisplayName("Tecla desconhecida não vira comando")
    void teclaDesconhecida() {
        assertNull(Teclado.paraComando('z'));
        assertNull(Teclado.paraComando('\0'));
    }
}
