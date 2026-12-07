package missao.aplicacao.online;

import missao.aplicacao.EstadoPartida;
import missao.aplicacao.Partida;

/** Dados de uma partida terminada, no formato que o servidor recebe. */
public record ResultadoOnline(int pontuacao, String dificuldade, int passageirosResgatados,
                              int movimentos, long tempoSegundos, boolean vitoria) {

    /**
     * Fase 7: resultado da graduação inteira, no formato que o servidor (Sprint 3) já aceita.
     *  - pontuação: total dos semestres concluídos;
     *  - dificuldade: a equivalente ao último semestre jogado;
     *  - passageiros: disciplinas entregues no último semestre (0 a 6), porque o
     *    servidor aceita no máximo 10 por partida;
     *  - vitória: concluiu pelo menos um semestre (o total só soma semestres vencidos).
     */
    public static ResultadoOnline daGraduacao(missao.aplicacao.Graduacao graduacao) {
        return new ResultadoOnline(
                graduacao.getPontosTotais(),
                graduacao.getSemestre().dificuldadeEquivalente().name(),
                graduacao.getEntreguesNoUltimoSemestre(),
                graduacao.getMovimentosTotais(),
                graduacao.getTempoTotalSegundos(),
                graduacao.getSemestresConcluidos() > 0);
    }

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
