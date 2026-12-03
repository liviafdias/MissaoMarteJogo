package missao.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PassageiroTest {

    @Test
    @DisplayName("Cada tipo de passageiro tem sua pontuação (polimorfismo)")
    void pontuacaoPorTipo() {
        assertEquals(10, new Professor("P", 0, 1).getPontuacao());
        assertEquals(15, new Engenheiro("E", 0, 1).getPontuacao());
        assertEquals(20, new Astronauta("A", 0, 1).getPontuacao());
    }

    @Test
    @DisplayName("Cada tipo informa o próprio símbolo e a descrição da legenda")
    void simboloEDescricao() {
        List<Passageiro> passageiros = List.of(
                new Professor("P", 0, 1), new Engenheiro("E", 0, 1), new Astronauta("A", 0, 1));
        assertEquals('P', passageiros.get(0).getSimbolo());
        assertEquals('E', passageiros.get(1).getSimbolo());
        assertEquals('A', passageiros.get(2).getSimbolo());
        assertEquals("Professor (+10)", passageiros.get(0).getDescricao());
        assertEquals("Astronauta (+20)", passageiros.get(2).getDescricao());
    }
}
