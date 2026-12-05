package missao.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missao.servidor.ranking.ClassificacaoDoRanking;
import missao.servidor.ranking.ClassificacaoDoRanking.MelhorPontuacao;
import missao.servidor.ranking.PosicaoRanking;

/** A regra de ordenação, testada sem banco e sem Spring. */
class ClassificacaoDoRankingTest {

    @Test
    @DisplayName("Ordena da maior para a menor pontuação e numera as posições")
    void ordena() {
        List<PosicaoRanking> r = ClassificacaoDoRanking.classificar(List.of(
                new MelhorPontuacao("A", 10), new MelhorPontuacao("B", 30), new MelhorPontuacao("C", 20)));
        assertEquals(List.of(new PosicaoRanking(1, "B", 30), new PosicaoRanking(2, "C", 20),
                new PosicaoRanking(3, "A", 10)), r);
    }

    @Test
    @DisplayName("Empate: ordem alfabética, sem diferenciar maiúsculas")
    void empate() {
        List<PosicaoRanking> r = ClassificacaoDoRanking.classificar(List.of(
                new MelhorPontuacao("carla", 20), new MelhorPontuacao("Bruno", 20)));
        assertEquals("Bruno", r.get(0).nome());
        assertEquals("carla", r.get(1).nome());
    }

    @Test
    @DisplayName("Corta em 10 posições; lista vazia dá ranking vazio")
    void limites() {
        List<MelhorPontuacao> muitos = new ArrayList<>();
        for (int i = 0; i < 15; i++) {
            muitos.add(new MelhorPontuacao("J" + i, i));
        }
        assertEquals(10, ClassificacaoDoRanking.classificar(muitos).size());
        assertEquals(List.of(), ClassificacaoDoRanking.classificar(List.of()));
    }
}
