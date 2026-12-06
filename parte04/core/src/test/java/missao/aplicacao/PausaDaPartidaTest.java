package missao.aplicacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missao.apoio.RelogioAjustavel;
import missao.dominio.Dificuldade;
import missao.dominio.Mapa;
import missao.dominio.Missao;
import missao.dominio.Nave;
import missao.dominio.Professor;

/**
 * Sprint 4 (MM-11): no celular, o app pode ir para segundo plano no meio da
 * partida. O tempo em pausa não conta como tempo de jogo. Relógio controlado
 * pelo teste: nada depende do relógio real.
 */
class PausaDaPartidaTest {

    private final RelogioAjustavel relogio = new RelogioAjustavel();

    private Partida novaPartida() {
        Missao m = new Missao(new Mapa(2), new Nave("T", 1, 3));
        m.addPassageiro(new Professor("P", 1, 0));
        return new Partida(m, Dificuldade.MEDIO, "Teste", new Random(1), relogio);
    }

    @Test
    @DisplayName("O tempo em pausa não entra no tempo de jogo")
    void pausaNaoConta() {
        Partida p = novaPartida();
        relogio.avancarSegundos(10);
        p.pausar();
        relogio.avancarSegundos(300); // app em segundo plano por 5 minutos
        assertEquals(10, p.getTempoDeJogoSegundos(), "durante a pausa o tempo fica congelado");
        p.retomar();
        relogio.avancarSegundos(5);
        assertEquals(15, p.getTempoDeJogoSegundos());
    }

    @Test
    @DisplayName("Várias pausas são somadas")
    void variasPausas() {
        Partida p = novaPartida();
        relogio.avancarSegundos(4);
        p.pausar();
        relogio.avancarSegundos(20);
        p.retomar();
        relogio.avancarSegundos(6);
        p.pausar();
        relogio.avancarSegundos(30);
        p.retomar();
        assertEquals(10, p.getTempoDeJogoSegundos());
    }

    @Test
    @DisplayName("Pausar duas vezes ou retomar sem pausa não muda nada")
    void chamadasRepetidas() {
        Partida p = novaPartida();
        p.retomar();
        assertFalse(p.estaPausada());
        relogio.avancarSegundos(3);
        p.pausar();
        relogio.avancarSegundos(7);
        p.pausar(); // não reinicia a pausa
        relogio.avancarSegundos(7);
        p.retomar();
        assertEquals(3, p.getTempoDeJogoSegundos());
    }

    @Test
    @DisplayName("Um comando durante a pausa retoma a partida e conta como movimento")
    void comandoRetoma() {
        Partida p = novaPartida();
        p.pausar();
        relogio.avancarSegundos(50);
        p.executar(Comando.MOVER_DIREITA);
        assertFalse(p.estaPausada());
        assertEquals(1, p.getMovimentos());
        assertEquals(0, p.getTempoDeJogoSegundos());
    }

    @Test
    @DisplayName("Partida terminada não pausa; regras e pontos não mudam com a pausa")
    void terminadaNaoPausa() {
        Partida p = novaPartida();
        p.pausar();
        p.retomar();
        p.executar(Comando.MOVER_DIREITA);
        p.executar(Comando.EMBARCAR);
        p.executar(Comando.MOVER_ESQUERDA);
        assertTrue(p.getEstado().terminou());
        assertEquals(38, p.getPontos(), "mesma pontuação de uma partida sem pausa (30 - 2 + 10)");
        p.pausar();
        assertFalse(p.estaPausada());
    }
}
