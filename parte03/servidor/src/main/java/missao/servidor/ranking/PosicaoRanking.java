package missao.servidor.ranking;

/** Uma linha do ranking global (DTO de saída). */
public record PosicaoRanking(int posicao, String nome, int melhorPontuacao) {
}
