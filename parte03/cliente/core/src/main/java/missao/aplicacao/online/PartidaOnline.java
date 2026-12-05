package missao.aplicacao.online;

/** Uma partida do histórico do jogador, como o servidor devolve. */
public record PartidaOnline(int pontuacao, String dificuldade, int passageirosResgatados,
                            int movimentos, long tempoSegundos, boolean vitoria, String registradaEm) {
}
