package missao.console;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missao.dominio.Asteroide;
import missao.dominio.Direcao;
import missao.dominio.Mapa;
import missao.dominio.Missao;
import missao.dominio.Nave;
import missao.dominio.Professor;

/** Captura o que a tela imprime para conferir o conteúdo. */
class TelaConsoleTest {

    private final ByteArrayOutputStream saida = new ByteArrayOutputStream();
    private final TelaConsole tela = new TelaConsole(new PrintStream(saida, true, StandardCharsets.UTF_8));

    private String textoExibido() {
        return saida.toString(StandardCharsets.UTF_8);
    }

    private Missao missaoPequena() {
        Missao missao = new Missao(new Mapa(2), new Nave("T", 1, 3));
        missao.addPassageiro(new Professor("P", 1, 0));
        missao.addAsteroide(new Asteroide(-1, 0));
        return missao;
    }

    @Test
    @DisplayName("A legenda é montada a partir dos elementos da missão")
    void legendaDosElementos() {
        tela.mostrarLegenda(missaoPequena());
        String texto = textoExibido();

        assertTrue(texto.contains("^ = Nave"));
        assertTrue(texto.contains("P = Professor (+10)"));
        assertTrue(texto.contains("o = Asteroide"));
        assertTrue(texto.contains("L = Plataforma de pouso"));
        assertFalse(texto.contains("Engenheiro"), "não há engenheiro nesta missão");
        assertFalse(texto.contains("Inimigo"), "não há inimigo nesta missão");
    }

    @Test
    @DisplayName("O mapa mostra a plataforma quando a nave sai dela")
    void mapaMostraPlataforma() {
        Missao missao = missaoPequena();
        missao.getNave().mover(Direcao.BAIXO, missao.getMapa());

        tela.desenharMapa(missao);
        String linhaDoZero = textoExibido().lines()
                .filter(linha -> linha.startsWith("  0|")).findFirst().orElse("");

        assertTrue(linhaDoZero.contains("o  L  P"), "linha y=0: " + linhaDoZero);
    }
}
