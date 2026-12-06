package missao.telas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missao.aplicacao.Comando;

/** MM-11: alvos de toque, sem libGDX (só as áreas, em coordenadas virtuais). */
class BotoesDeToqueTest {

    @Test
    @DisplayName("Devolve o botão que contém o ponto, inclusive na borda")
    void acertaBotao() {
        BotoesDeToque botoes = new BotoesDeToque();
        botoes.adicionar("a", "A", 100, 100, 80, 80);
        botoes.adicionar("b", "B", 200, 100, 80, 80);
        assertEquals("a", botoes.tocado(140, 140));
        assertEquals("a", botoes.tocado(100, 180));
        assertEquals("b", botoes.tocado(279, 101));
    }

    @Test
    @DisplayName("Toque fora de qualquer botão (inclusive no espaço entre dois) não aciona nada")
    void foraDosBotoes() {
        BotoesDeToque botoes = new BotoesDeToque();
        botoes.adicionar("a", "A", 100, 100, 80, 80);
        botoes.adicionar("b", "B", 200, 100, 80, 80);
        assertNull(botoes.tocado(190, 140));
        assertNull(botoes.tocado(10, 10));
    }

    @Test
    @DisplayName("Botões sobrepostos são recusados (toque ambíguo)")
    void sobrepostos() {
        BotoesDeToque botoes = new BotoesDeToque();
        botoes.adicionar("a", "A", 100, 100, 80, 80);
        assertThrows(IllegalArgumentException.class, () -> botoes.adicionar("b", "B", 150, 150, 80, 80));
    }

    @Test
    @DisplayName("Limpar remove todos os botões")
    void limpar() {
        BotoesDeToque botoes = new BotoesDeToque();
        botoes.adicionar("a", "A", 0, 0, 10, 10);
        botoes.limpar();
        assertNull(botoes.tocado(5, 5));
        assertEquals(0, botoes.todos().size());
    }

    @Test
    @DisplayName("A cruz da partida usa nomes de Comando como id: o toque vira o mesmo Comando do teclado")
    void idsDaCruzSaoComandos() {
        for (String id : new String[] {"MOVER_CIMA", "MOVER_BAIXO", "MOVER_ESQUERDA", "MOVER_DIREITA", "EMBARCAR"}) {
            assertEquals(id, Comando.valueOf(id).name());
        }
    }
}
