package missao.aplicacao.ranking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missao.dominio.Dificuldade;

class RankingTest {

    private EntradaRanking entrada(String nome, int pontos) {
        return new EntradaRanking(nome, pontos, LocalDateTime.of(2026, 12, 2, 20, 0), 3, Dificuldade.MEDIO, 30);
    }

    @Test
    @DisplayName("Começa vazio quando o repositório está vazio")
    void comecaVazio() {
        Ranking ranking = new Ranking(new RepositorioRankingEmMemoria());
        assertTrue(ranking.vazio());
        assertTrue(ranking.melhor().isEmpty());
    }

    @Test
    @DisplayName("Ordena do maior para o menor ao carregar")
    void ordenaAoCarregar() {
        Ranking ranking = new Ranking(new RepositorioRankingEmMemoria(
                entrada("B", 20), entrada("A", 50), entrada("C", 35)));
        assertEquals("A", ranking.getEntradas().get(0).nome());
        assertEquals("C", ranking.getEntradas().get(1).nome());
        assertEquals("B", ranking.getEntradas().get(2).nome());
        assertEquals(50, ranking.melhor().get().pontuacao());
    }

    @Test
    @DisplayName("Guarda no máximo 5 entradas, descartando a menor")
    void guardaNoMaximoCinco() {
        Ranking ranking = new Ranking(new RepositorioRankingEmMemoria());
        for (int i = 1; i <= 6; i++) {
            ranking.registrar(entrada("P" + i, i * 10));
        }
        assertEquals(Ranking.TAMANHO, ranking.getEntradas().size());
        assertEquals("P6", ranking.getEntradas().get(0).nome());
        assertEquals("P2", ranking.getEntradas().get(4).nome());
    }

    @Test
    @DisplayName("Pontuação zero ou negativa não entra no ranking")
    void pontuacaoNaoPositivaNaoEntra() {
        Ranking ranking = new Ranking(new RepositorioRankingEmMemoria());
        assertFalse(ranking.registrar(entrada("Zero", 0)));
        assertFalse(ranking.registrar(entrada("Negativo", -5)));
        assertTrue(ranking.vazio());
    }

    @Test
    @DisplayName("Com o ranking cheio, só entra quem supera o 5º lugar")
    void soEntraQuemSuperaOQuinto() {
        RepositorioRankingEmMemoria repositorio = new RepositorioRankingEmMemoria(
                entrada("A", 50), entrada("B", 40), entrada("C", 30), entrada("D", 20), entrada("E", 10));
        Ranking ranking = new Ranking(repositorio);

        assertFalse(ranking.registrar(entrada("Empate", 10)));
        assertTrue(ranking.registrar(entrada("Novo", 11)));
        assertEquals("Novo", ranking.getEntradas().get(4).nome());
    }

    @Test
    @DisplayName("Registrar uma entrada salva no repositório")
    void registrarSalva() {
        RepositorioRankingEmMemoria repositorio = new RepositorioRankingEmMemoria();
        Ranking ranking = new Ranking(repositorio);

        ranking.registrar(entrada("Lívia", 42));

        assertEquals(1, repositorio.getVezesQueSalvou());
        assertEquals("Lívia", repositorio.getSalvas().get(0).nome());
    }

    @Test
    @DisplayName("Apagar limpa o ranking e o repositório")
    void apagar() {
        RepositorioRankingEmMemoria repositorio = new RepositorioRankingEmMemoria(entrada("A", 50));
        Ranking ranking = new Ranking(repositorio);

        ranking.apagar();

        assertTrue(ranking.vazio());
        assertTrue(repositorio.getSalvas().isEmpty());
    }
}
