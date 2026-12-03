package missao.apoio;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

/** Relógio controlado pelo teste: o tempo só anda quando o teste manda. */
public class RelogioAjustavel extends Clock {

    private Instant agora = Instant.parse("2026-12-02T20:00:00Z");

    public void avancarSegundos(long segundos) {
        agora = agora.plusSeconds(segundos);
    }

    @Override
    public ZoneId getZone() {
        return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zona) {
        return this;
    }

    @Override
    public Instant instant() {
        return agora;
    }
}
