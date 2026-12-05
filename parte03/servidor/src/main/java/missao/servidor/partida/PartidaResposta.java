package missao.servidor.partida;

import java.time.Instant;

/** Partida devolvida pela API (DTO de saída): não expõe a entidade nem dados do jogador. */
public record PartidaResposta(Long id, int pontuacao, Dificuldade dificuldade, int passageirosResgatados,
                              int movimentos, long tempoSegundos, boolean vitoria, Instant registradaEm) {

    public static PartidaResposta de(PartidaRegistrada p) {
        return new PartidaResposta(p.getId(), p.getPontuacao(), p.getDificuldade(), p.getPassageirosResgatados(),
                p.getMovimentos(), p.getTempoSegundos(), p.isVitoria(), p.getRegistradaEm());
    }
}
