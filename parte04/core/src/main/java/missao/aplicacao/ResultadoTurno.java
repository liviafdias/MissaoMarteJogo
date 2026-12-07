package missao.aplicacao;

import java.util.List;

import missao.dominio.Passageiro;

/**
 * Resultado de um turno.
 *
 * @param consumiuTurno false quando o comando foi recusado (borda do mapa,
 *                      nenhum passageiro, nave cheia) e nada mais aconteceu
 * @param eventos       fatos do turno, na ordem em que ocorreram
 * @param embarcado     passageiro embarcado neste turno, ou null
 * @param desembarcados passageiros desembarcados na base neste turno (fase 7)
 */
public record ResultadoTurno(boolean consumiuTurno, List<Evento> eventos, Passageiro embarcado,
                             List<Passageiro> desembarcados) {

    public ResultadoTurno {
        eventos = List.copyOf(eventos);
        desembarcados = List.copyOf(desembarcados);
    }

    /** Turno sem desembarque (a forma usada antes da fase 7). */
    public ResultadoTurno(boolean consumiuTurno, List<Evento> eventos, Passageiro embarcado) {
        this(consumiuTurno, eventos, embarcado, List.of());
    }

    /** Soma dos pontos dos passageiros desembarcados neste turno. */
    public int pontosDesembarcados() {
        int soma = 0;
        for (Passageiro p : desembarcados) {
            soma += p.getPontuacao();
        }
        return soma;
    }

    public boolean contem(Evento evento) {
        return eventos.contains(evento);
    }
}
