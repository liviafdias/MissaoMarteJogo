package missao.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Fase 7 — CT-14 e CT-16: a tabela de progressão e a dificuldade equivalente. */
class GradeDoCursoTest {

    @Test
    @DisplayName("CT-14: 4 semestres numerados, 6 disciplinas diferentes")
    void estrutura() {
        assertEquals(4, GradeDoCurso.quantidadeDeSemestres());
        for (int n = 1; n <= 4; n++) {
            assertEquals(n, GradeDoCurso.semestre(n).numero());
        }
        assertEquals(Semestre.DISCIPLINAS, GradeDoCurso.DISCIPLINAS.size());
        assertEquals(Semestre.DISCIPLINAS, new HashSet<>(GradeDoCurso.DISCIPLINAS).size());
        assertThrows(IllegalArgumentException.class, () -> GradeDoCurso.semestre(0));
        assertThrows(IllegalArgumentException.class, () -> GradeDoCurso.semestre(5));
    }

    @Test
    @DisplayName("CT-14: a dificuldade nunca diminui de um semestre para o seguinte")
    void progressao() {
        List<Semestre> todos = GradeDoCurso.todos();
        for (int i = 1; i < todos.size(); i++) {
            Semestre antes = todos.get(i - 1);
            Semestre depois = todos.get(i);
            assertTrue(depois.capacidade() <= antes.capacidade(), "capacidade não aumenta");
            assertTrue(depois.inimigos() >= antes.inimigos(), "inimigos não diminuem");
            assertTrue(depois.combustivelSegundos() <= antes.combustivelSegundos(), "combustível não aumenta");
            assertTrue(depois.valorDoLivro() >= antes.valorDoLivro(), "livros não valem menos");
            assertTrue(depois.perseguidores() >= antes.perseguidores(), "perseguidores não diminuem");
            assertTrue(depois.meteoros() >= antes.meteoros(), "meteoros não diminuem");
            assertTrue(depois.inimigos() > antes.inimigos(), "cada semestre traz mais vilões");
        }
        for (Semestre s : todos) {
            assertTrue(s.perseguidores() <= s.inimigos(), "perseguidores fazem parte dos inimigos");
            assertEquals(s.numero() >= 2, s.inimigos() - s.perseguidores() > 0, "Procrastinação a partir do 2º");
            assertEquals(s.numero() >= 3, s.perseguidores() > 0, "Prazo de entrega a partir do 3º");
            assertEquals(s.numero() >= 4, s.meteoros() > 0, "Semana de provas no 4º");
            assertEquals(s.numero() >= 2 ? 1 : 0, s.cafes(), "um café do 2º em diante");
        }
        assertTrue(todos.get(todos.size() - 1).capacidade() >= 2, "capacidade mínima 2 (nível não vira maratona)");
    }

    @Test
    @DisplayName("CT-16: dificuldade equivalente: 1º Fácil, 2º-3º Médio, 4º Difícil")
    void dificuldadeEquivalente() {
        Dificuldade[] esperado = { Dificuldade.FACIL, Dificuldade.MEDIO, Dificuldade.MEDIO, Dificuldade.DIFICIL };
        for (int n = 1; n <= 4; n++) {
            assertEquals(esperado[n - 1], GradeDoCurso.semestre(n).dificuldadeEquivalente(), "semestre " + n);
        }
        assertEquals("3º semestre", GradeDoCurso.semestre(3).nome());
    }

    @Test
    @DisplayName("Disciplina: valor positivo, símbolo do livro")
    void disciplina() {
        Disciplina d = new Disciplina("Física", 15, 1, 2);
        assertEquals(15, d.getPontuacao());
        assertEquals('L', d.getSimbolo());
        assertThrows(IllegalArgumentException.class, () -> new Disciplina("X", 0, 0, 1));
    }
}
