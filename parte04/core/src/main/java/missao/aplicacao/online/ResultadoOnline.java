package missao.aplicacao.online;

import missao.aplicacao.EstadoPartida;
import missao.aplicacao.Partida;

/** Dados de uma partida terminada, no formato que o servidor recebe. */
public record ResultadoOnline(int pontuacao, String dificuldade, int passageirosResgatados,
                              int movimentos, long tempoSegundos, boolean vitoria) {

    /** Monta o resultado a partir da partida (vitória, derrota ou abandono). */
    public static ResultadoOnline daPartida(Partida partida) {
        return new ResultadoOnline(
                partida.getPontos(),
                partida.getDificuldade().name(),
                partida.getPassageirosResgatados(),
                partida.getMovimentos(),
                partida.getTempoDeJogoSegundos(),
                partida.getEstado() == EstadoPartida.VITORIA);
    }
}
