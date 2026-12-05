package missao.telas;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TelaHistoricoTest {

    @Test
    @DisplayName("Data do servidor (UTC) aparece no fuso do computador; data ruim vira traços")
    void formatarData() {
        String esperado = DateTimeFormatter.ofPattern("dd/MM HH:mm")
                .format(Instant.parse("2026-12-05T17:30:00Z").atZone(ZoneId.systemDefault()));
        assertEquals(esperado, TelaHistorico.formatarData("2026-12-05T17:30:00Z"));
        assertEquals(esperado, TelaHistorico.formatarData("2026-12-05T17:30:00.123456Z"));
        assertEquals("--/-- --:--", TelaHistorico.formatarData("ontem"));
        assertEquals("--/-- --:--", TelaHistorico.formatarData(null));
    }
}
