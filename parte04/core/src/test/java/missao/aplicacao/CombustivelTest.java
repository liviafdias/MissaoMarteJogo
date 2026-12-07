package missao.aplicacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missao.apoio.RelogioAjustavel;
import missao.dominio.Dificuldade;
import missao.dominio.Disciplina;
import missao.dominio.Mapa;
import missao.dominio.Missao;
import missao.dominio.Nave;

/** Fase 7 — CT-09 a CT-11: combustível do modo Contra o tempo, com o relógio controlado pelo teste. */
class CombustivelTest {

    private final RelogioAjustavel relogio = new RelogioAjustavel();

    private Partida partida(Duration combustivel) {
        Missao m = new Missao(Mapa.toroidal(2), new Nave("T", 2, 3));
        m.addPassageiro(new Disciplina("Longe", 10, -2, 2));
        return new Partida(m, Dificuldade.FACIL, "Teste", new Random(1), relogio, 40, combustivel);
    }

    @Test
    @DisplayName("CT-09: combustível esgotado encerra a partida, mesmo sem comandos")
    void esgota() {
        Partida p = partida(Duration.ofSeconds(65));
        relogio.avancarSegundos(64);
        assertFalse(p.verificarCombustivel());

        relogio.avancarSegundos(1);

        assertTrue(p.verificarCombustivel());
        assertEquals(EstadoPartida.DERROTA_SEM_COMBUSTIVEL, p.getEstado());
        assertEquals(0, p.getCombustivelRestanteSegundos());
    }

    @Test
    @DisplayName("CT-09: um comando depois do fim do combustível não é executado")
    void comandoSemCombustivel() {
        Partida p = partida(Duration.ofSeconds(50));
        relogio.avancarSegundos(70);

        ResultadoTurno r = p.executar(Comando.MOVER_DIREITA);

        assertTrue(r.contem(Evento.SEM_COMBUSTIVEL));
        assertFalse(r.consumiuTurno());
        assertEquals(0, p.getMovimentos());
        assertEquals(EstadoPartida.DERROTA_SEM_COMBUSTIVEL, p.getEstado());
    }

    @Test
    @DisplayName("CT-10: o restante é exato e o tempo pausado não gasta combustível")
    void restanteEPausa() {
        Partida p = partida(Duration.ofSeconds(65));
        relogio.avancarSegundos(20);
        assertEquals(45, p.getCombustivelRestanteSegundos());

        p.pausar();
        relogio.avancarSegundos(300); // app em segundo plano
        assertEquals(45, p.getCombustivelRestanteSegundos());
        assertFalse(p.verificarCombustivel());
        p.retomar();

        relogio.avancarSegundos(5);
        assertEquals(40, p.getCombustivelRestanteSegundos());
    }

    @Test
    @DisplayName("CT-11: sem combustível definido (Clássico), a partida nunca termina por tempo")
    void classicoSemLimite() {
        Partida p = partida(null);
        relogio.avancarSegundos(100_000);

        assertFalse(p.temCombustivel());
        assertFalse(p.verificarCombustivel());
        assertEquals(-1, p.getCombustivelRestanteSegundos());
        assertEquals(EstadoPartida.EM_ANDAMENTO, p.getEstado());
    }
}
