package missao.aplicacao.ranking;

import java.time.LocalDateTime;

import missao.aplicacao.Partida;
import missao.dominio.Dificuldade;

/** Registro imutável de uma partida vencida. */
public record EntradaRanking(
        String nome,
        int pontuacao,
        LocalDateTime dataHora,
        int passageirosResgatados,
        Dificuldade dificuldade,
        long tempoJogoSegundos) {

    public static EntradaRanking daPartida(Partida partida, LocalDateTime dataHora) {
        return new EntradaRanking(partida.getPiloto(), partida.getPontos(), dataHora,
                partida.getPassageirosResgatados(), partida.getDificuldade(),
                partida.getTempoDeJogoSegundos());
    }
}
