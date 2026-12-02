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
 */
public record ResultadoTurno(boolean consumiuTurno, List<Evento> eventos, Passageiro embarcado) {

    public ResultadoTurno {
        eventos = List.copyOf(eventos);
    }

    public boolean contem(Evento evento) {
        return eventos.contains(evento);
    }
}
