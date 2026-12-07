package missao.aplicacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missao.apoio.RelogioAjustavel;
import missao.dominio.Dificuldade;
import missao.dominio.Disciplina;
import missao.dominio.Mapa;
import missao.dominio.Missao;
import missao.dominio.Nave;

/** Fase 7 — CT-03 a CT-08: travessia, capacidade, desembarque e vitória. Mapa toroidal de -2 a 2. */
class DesembarqueTest {

    private static Missao missao(int capacidade) {
        return new Missao(Mapa.toroidal(2), new Nave("T", capacidade, 3));
    }

    /** Começa com 30 pontos (Dificuldade.MEDIO), sem inimigos. */
    private static Partida partida(Missao m) {
        return new Partida(m, Dificuldade.MEDIO, "Teste", new Random(1), new RelogioAjustavel());
    }

    @Test
    @DisplayName("CT-03: atravessar a borda não gasta ponto, mas conta movimento")
    void travessiaGratis() {
        Missao m = missao(1);
        m.addPassageiro(new Disciplina("Longe", 10, 0, 2));
        Partida p = partida(m);
        p.executar(Comando.MOVER_DIREITA);
        p.executar(Comando.MOVER_DIREITA); // (2,0): 2 pontos gastos

        ResultadoTurno r = p.executar(Comando.MOVER_DIREITA); // atravessa para (-2,0)

        assertTrue(r.contem(Evento.ATRAVESSOU_BORDA));
        assertTrue(r.contem(Evento.MOVEU));
        assertEquals(-2, m.getNave().getX());
        assertEquals(28, p.getPontos(), "a travessia é grátis");
        assertEquals(3, p.getMovimentos(), "mas conta como movimento");
    }

    @Test
    @DisplayName("CT-04: a nave não embarca além da capacidade")
    void naveCheia() {
        Missao m = missao(1);
        m.addPassageiro(new Disciplina("A", 10, 1, 0));
        m.addPassageiro(new Disciplina("B", 10, 2, 0));
        Partida p = partida(m);
        p.executar(Comando.MOVER_DIREITA);
        p.executar(Comando.EMBARCAR);
        p.executar(Comando.MOVER_DIREITA);

        ResultadoTurno r = p.executar(Comando.EMBARCAR);

        assertTrue(r.contem(Evento.NAVE_CHEIA));
        assertFalse(r.consumiuTurno());
        assertEquals(1, m.getNave().getQuantidadeEmbarcada());
    }

    @Test
    @DisplayName("CT-05: chegar ao Campus desembarca todos, soma o valor e esvazia a nave")
    void desembarcaNoCampus() {
        Missao m = missao(2);
        m.addPassageiro(new Disciplina("Cálculo", 15, 1, 0));
        m.addPassageiro(new Disciplina("Física", 15, 2, 0));
        m.addPassageiro(new Disciplina("Longe", 15, -2, 2));
        Partida p = partida(m);
        p.executar(Comando.MOVER_DIREITA);
        p.executar(Comando.EMBARCAR);
        p.executar(Comando.MOVER_DIREITA);
        p.executar(Comando.EMBARCAR);
        p.executar(Comando.MOVER_ESQUERDA);

        ResultadoTurno r = p.executar(Comando.MOVER_ESQUERDA); // chega a (0,0)

        assertTrue(r.contem(Evento.DESEMBARCOU));
        assertEquals(2, r.desembarcados().size());
        assertEquals(30, r.pontosDesembarcados());
        assertEquals(30 - 4 + 30, p.getPontos());
        assertEquals(0, m.getNave().getQuantidadeEmbarcada());
        assertEquals(2, m.getEntregues());
        assertEquals(2, p.getPassageirosResgatados());
        assertFalse(r.contem(Evento.VITORIA), "ainda falta uma disciplina no mapa");
    }

    @Test
    @DisplayName("CT-06: voltar ao Campus sem livros não gera desembarque nem pontos")
    void semLivrosNaoDesembarca() {
        Missao m = missao(2);
        m.addPassageiro(new Disciplina("Longe", 10, -2, 2));
        Partida p = partida(m);
        p.executar(Comando.MOVER_DIREITA);

        ResultadoTurno r = p.executar(Comando.MOVER_ESQUERDA);

        assertFalse(r.contem(Evento.DESEMBARCOU));
        assertTrue(r.desembarcados().isEmpty());
        assertEquals(28, p.getPontos());
        assertEquals(0, m.getEntregues());
    }

    @Test
    @DisplayName("CT-07: passar pelo Campus no caminho também desembarca, só uma vez")
    void passarPeloCampus() {
        Missao m = missao(2);
        m.addPassageiro(new Disciplina("Lógica", 10, 1, 0));
        m.addPassageiro(new Disciplina("Longe", 10, -2, 2));
        Partida p = partida(m);
        p.executar(Comando.MOVER_DIREITA);
        p.executar(Comando.EMBARCAR);

        ResultadoTurno passando = p.executar(Comando.MOVER_ESQUERDA);   // (0,0)
        ResultadoTurno seguindo = p.executar(Comando.MOVER_ESQUERDA);   // (-1,0)

        assertTrue(passando.contem(Evento.DESEMBARCOU));
        assertFalse(seguindo.contem(Evento.DESEMBARCOU));
        assertEquals(1, m.getEntregues());
    }

    @Test
    @DisplayName("CT-08: vitória só com todas entregues e a nave no Campus")
    void vitoriaSoComTodasEntregues() {
        Missao m = missao(1);
        m.addPassageiro(new Disciplina("A", 10, 1, 0));
        m.addPassageiro(new Disciplina("B", 10, -1, 0));
        Partida p = partida(m);
        p.executar(Comando.MOVER_DIREITA);
        p.executar(Comando.EMBARCAR);
        p.executar(Comando.MOVER_ESQUERDA);        // entrega A
        p.executar(Comando.MOVER_ESQUERDA);

        ResultadoTurno comB = p.executar(Comando.EMBARCAR); // B a bordo, fora do Campus
        assertFalse(comB.contem(Evento.VITORIA));
        assertEquals(EstadoPartida.EM_ANDAMENTO, p.getEstado());

        ResultadoTurno chegada = p.executar(Comando.MOVER_DIREITA); // entrega B
        assertTrue(chegada.contem(Evento.DESEMBARCOU));
        assertTrue(chegada.contem(Evento.VITORIA));
        assertEquals(2, m.getEntregues());
        assertEquals(30 - 4 + 20, p.getPontos());
    }
}
