package missao.telas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missao.aplicacao.Comando;
import missao.aplicacao.Partida;
import missao.apoio.RelogioAjustavel;
import missao.dominio.Asteroide;
import missao.dominio.Astronauta;
import missao.dominio.Dificuldade;
import missao.dominio.Mapa;
import missao.dominio.Missao;
import missao.dominio.Nave;

/** As mensagens da tela vêm dos eventos que a Partida informa. */
class MensagensDoTurnoTest {

    private Partida partida(Missao missao) {
        return new Partida(missao, Dificuldade.MEDIO, "Teste", new Random(1), new RelogioAjustavel());
    }

    // Alterado na fase 7: os pontos entram no desembarque, então o embarque mostra a ocupação da nave.
    @Test
    @DisplayName("Embarque mostra o nome e a ocupação da nave")
    void embarque() {
        Missao m = new Missao(new Mapa(2), new Nave("T", 2, 3));
        m.addPassageiro(new Astronauta("Astronauta 1", 1, 0));
        m.addPassageiro(new Astronauta("Astronauta 2", 2, 2));
        Partida p = partida(m);
        p.executar(Comando.MOVER_DIREITA);

        List<String> mensagens = MensagensDoTurno.de(p.executar(Comando.EMBARCAR), m.getNave());

        assertEquals(List.of("Astronauta 1 na nave (1/2)."), mensagens);
    }

    // Texto alterado na fase 7: no tema da graduação, as vidas são faltas.
    @Test
    @DisplayName("Colisão mostra as faltas restantes")
    void colisao() {
        Missao m = new Missao(new Mapa(2), new Nave("T", 1, 3));
        m.addAsteroide(new Asteroide(1, 0));
        m.addPassageiro(new Astronauta("Longe", -2, 2));
        Partida p = partida(m);

        List<String> mensagens = MensagensDoTurno.de(p.executar(Comando.MOVER_DIREITA), m.getNave());

        assertEquals(List.of("Colisão! Faltas restantes: 2"), mensagens);
    }

    @Test
    @DisplayName("Borda do mapa avisa o jogador; movimento comum não gera mensagem")
    void bordaEMovimento() {
        Missao m = new Missao(new Mapa(2), new Nave("T", 1, 3));
        m.addPassageiro(new Astronauta("Longe", -2, 2));
        Partida p = partida(m);

        assertTrue(MensagensDoTurno.de(p.executar(Comando.MOVER_CIMA), m.getNave()).isEmpty());
        p.executar(Comando.MOVER_CIMA);
        List<String> mensagens = MensagensDoTurno.de(p.executar(Comando.MOVER_CIMA), m.getNave());

        assertEquals(List.of("Limite do mapa! A nave não pode sair da área da missão."), mensagens);
    }
}
