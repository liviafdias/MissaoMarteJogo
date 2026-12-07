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

    /**
     * Fase 7: o resultado da graduação inteira (pontos de todos os semestres
     * concluídos). A dificuldade é a equivalente ao último semestre jogado,
     * para o arquivo do ranking continuar com o mesmo formato.
     */
    public static EntradaRanking daGraduacao(missao.aplicacao.Graduacao graduacao, LocalDateTime dataHora) {
        return new EntradaRanking(graduacao.getPiloto(), graduacao.getPontosTotais(), dataHora,
                graduacao.getDisciplinasEntregues(), graduacao.getSemestre().dificuldadeEquivalente(),
                graduacao.getTempoTotalSegundos());
    }

    public static EntradaRanking daPartida(Partida partida, LocalDateTime dataHora) {
        return new EntradaRanking(partida.getPiloto(), partida.getPontos(), dataHora,
                partida.getPassageirosResgatados(), partida.getDificuldade(),
                partida.getTempoDeJogoSegundos());
    }
}
