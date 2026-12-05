package missao.servidor.ranking;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Regra de ordenação do ranking global, sem banco e sem Spring (testável isoladamente):
 * maior pontuação primeiro; empate desempata pelo nome (ordem alfabética);
 * no máximo TAMANHO posições.
 */
public final class ClassificacaoDoRanking {

    public static final int TAMANHO = 10;

    /** Melhor pontuação de um jogador, vinda do banco. */
    public record MelhorPontuacao(String nome, int pontuacao) {
    }

    private static final Comparator<MelhorPontuacao> ORDEM =
            Comparator.comparingInt(MelhorPontuacao::pontuacao).reversed()
                    .thenComparing(MelhorPontuacao::nome, String.CASE_INSENSITIVE_ORDER);

    private ClassificacaoDoRanking() {
    }

    public static List<PosicaoRanking> classificar(List<MelhorPontuacao> melhores) {
        List<MelhorPontuacao> ordenadas = new ArrayList<>(melhores);
        ordenadas.sort(ORDEM);
        List<PosicaoRanking> ranking = new ArrayList<>();
        for (int i = 0; i < ordenadas.size() && i < TAMANHO; i++) {
            MelhorPontuacao m = ordenadas.get(i);
            ranking.add(new PosicaoRanking(i + 1, m.nome(), m.pontuacao()));
        }
        return ranking;
    }
}
