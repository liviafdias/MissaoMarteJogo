package missao.aplicacao.online;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missao.aplicacao.Comando;
import missao.aplicacao.Partida;
import missao.apoio.RelogioAjustavel;
import missao.dominio.Dificuldade;
import missao.dominio.Mapa;
import missao.dominio.Missao;
import missao.dominio.Nave;
import missao.dominio.Professor;

class ResultadoOnlineTest {

    private final RelogioAjustavel relogio = new RelogioAjustavel();

    private Partida partidaComUmPassageiro() {
        Missao m = new Missao(new Mapa(2), new Nave("T", 1, 3));
        m.addPassageiro(new Professor("P", 1, 0));
        return new Partida(m, Dificuldade.MEDIO, "Teste", new Random(1), relogio);
    }

    @Test
    @DisplayName("Vitória: copia pontos, dificuldade, resgatados, movimentos e tempo")
    void vitoria() {
        Partida p = partidaComUmPassageiro();
        p.executar(Comando.MOVER_DIREITA);
        p.executar(Comando.EMBARCAR);
        relogio.avancarSegundos(12);
        p.executar(Comando.MOVER_ESQUERDA);

        assertEquals(new ResultadoOnline(38, "MEDIO", 1, 2, p.getTempoDeJogoSegundos(), true),
                ResultadoOnline.daPartida(p));
    }

    @Test
    @DisplayName("Partida abandonada é enviada como derrota")
    void abandono() {
        Partida p = partidaComUmPassageiro();
        p.executar(Comando.ABANDONAR);
        assertEquals(false, ResultadoOnline.daPartida(p).vitoria());
    }
}
