package missao.console;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missao.dominio.Dificuldade;

/** Simula o que o jogador digita com um Scanner sobre um texto. */
class EntradaConsoleTest {

    private final ByteArrayOutputStream saida = new ByteArrayOutputStream();

    private EntradaConsole entrada(String digitado) {
        return new EntradaConsole(new Scanner(digitado),
                new PrintStream(saida, true, StandardCharsets.UTF_8));
    }

    private String textoExibido() {
        return saida.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("Atalhos da dificuldade: F/M/D, 1/2/3, nome e Enter")
    void atalhosDaDificuldade() {
        assertEquals(Dificuldade.FACIL, EntradaConsole.dificuldadeDigitada("f"));
        assertEquals(Dificuldade.FACIL, EntradaConsole.dificuldadeDigitada("1"));
        assertEquals(Dificuldade.MEDIO, EntradaConsole.dificuldadeDigitada("M"));
        assertEquals(Dificuldade.MEDIO, EntradaConsole.dificuldadeDigitada(""));
        assertEquals(Dificuldade.DIFICIL, EntradaConsole.dificuldadeDigitada("3"));
        assertEquals(Dificuldade.DIFICIL, EntradaConsole.dificuldadeDigitada("Difícil"));
        assertThrows(IllegalArgumentException.class, () -> EntradaConsole.dificuldadeDigitada("xyz"));
    }

    @Test
    @DisplayName("Dificuldade inválida avisa e pergunta de novo")
    void dificuldadeInvalidaPerguntaDeNovo() {
        assertEquals(Dificuldade.DIFICIL, entrada("xyz\nD\n").lerDificuldade());
        assertTrue(textoExibido().contains("Dificuldade inválida"));
    }

    @Test
    @DisplayName("Número fora da faixa ou texto pergunta de novo")
    void inteiroInvalidoPerguntaDeNovo() {
        assertEquals(7, entrada("99\nabc\n7\n").lerInteiro("? ", 2, 15, 5));
        assertTrue(textoExibido().contains("Informe um número entre 2 e 15"));
        assertTrue(textoExibido().contains("Digite apenas números"));
    }

    @Test
    @DisplayName("Enter no número usa o valor padrão")
    void enterUsaPadrao() {
        assertEquals(5, entrada("\n").lerInteiro("? ", 2, 15, 5));
    }

    @Test
    @DisplayName("Nome sem vírgulas nem aspas; vazio vira o padrão")
    void lerNome() {
        assertEquals("Silva Ana", entrada("Silva, \"Ana\"\n").lerNome("? ", "Anônimo"));
        assertEquals("Anônimo", entrada("\n").lerNome("? ", "Anônimo"));
    }

    @Test
    @DisplayName("Confirmação só vale para s ou sim")
    void confirmacao() {
        assertTrue(entrada("s\n").lerConfirmacao("? "));
        assertTrue(entrada("SIM\n").lerConfirmacao("? "));
        assertFalse(entrada("n\n").lerConfirmacao("? "));
        assertFalse(entrada("talvez\n").lerConfirmacao("? "));
    }

    @Test
    @DisplayName("Fim da entrada não lança exceção")
    void fimDaEntrada() {
        EntradaConsole e = entrada("");
        assertEquals("", e.lerLinha());
        assertTrue(e.entradaEncerrada());
        assertFalse(e.lerConfirmacao("? "));
    }
}
