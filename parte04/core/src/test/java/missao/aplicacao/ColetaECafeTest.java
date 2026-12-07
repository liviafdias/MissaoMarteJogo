package missao.aplicacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missao.apoio.RelogioAjustavel;
import missao.dominio.Cafe;
import missao.dominio.Dificuldade;
import missao.dominio.Disciplina;
import missao.dominio.Mapa;
import missao.dominio.Missao;
import missao.dominio.Nave;
import missao.dominio.Pendencia;
import missao.dominio.PrazoDeEntrega;
import missao.dominio.Procrastinacao;

/** Graduação em Marte: coleta automática de livros e café, e o vilão de cada colisão. */
class ColetaECafeTest {

    private static Missao missao(int capacidade) {
        Missao m = new Missao(Mapa.toroidal(5), new Nave("T", capacidade, 3));
        m.addPassageiro(new Disciplina("Longe", 10, -4, -4)); // a missão não termina sem querer
        return m;
    }

    private static Partida partida(Missao m) {
        Partida p = new Partida(m, Dificuldade.FACIL, "T", new Random(3), new RelogioAjustavel(), 40, null);
        p.ativarColetaAutomatica();
        return p;
    }

    @Test
    @DisplayName("Passar por cima de um livro o coloca na nave, sem o comando Pegar")
    void pegaLivroAoPassar() {
        Missao m = missao(2);
        Disciplina calculo = new Disciplina("Cálculo", 15, 1, 0);
        m.addPassageiro(calculo);
        Partida p = partida(m);

        ResultadoTurno r = p.executar(Comando.MOVER_DIREITA);

        assertTrue(r.contem(Evento.EMBARCOU));
        assertSame(calculo, r.embarcado());
        assertEquals(1, m.getNave().getQuantidadeEmbarcada());
        assertFalse(m.getPassageiros().contains(calculo));
    }

    @Test
    @DisplayName("Com a nave cheia, o livro fica no mapa e o jogo avisa")
    void naveCheia() {
        Missao m = missao(1);
        m.addPassageiro(new Disciplina("Física", 10, 1, 0));
        Disciplina logica = new Disciplina("Lógica", 10, 2, 0);
        m.addPassageiro(logica);
        Partida p = partida(m);
        p.executar(Comando.MOVER_DIREITA); // pega Física

        ResultadoTurno r = p.executar(Comando.MOVER_DIREITA);

        assertTrue(r.contem(Evento.NAVE_CHEIA));
        assertTrue(r.consumiuTurno(), "andar continua valendo como movimento");
        assertNull(r.embarcado());
        assertTrue(m.getPassageiros().contains(logica));
    }

    @Test
    @DisplayName("Sem coleta automática (modos antigos), passar por cima não embarca")
    void semColetaAutomatica() {
        Missao m = missao(2);
        m.addPassageiro(new Disciplina("Cálculo", 15, 1, 0));
        Partida p = new Partida(m, Dificuldade.FACIL, "T", new Random(3), new RelogioAjustavel(), 40, null);

        assertFalse(p.executar(Comando.MOVER_DIREITA).contem(Evento.EMBARCOU));
        assertTrue(p.executar(Comando.EMBARCAR).contem(Evento.EMBARCOU));
    }

    @Test
    @DisplayName("Café devolve uma falta, nunca passa do máximo, e some depois de tomado")
    void cafe() {
        Missao m = missao(2);
        m.addAsteroide(new Pendencia(1, 0));
        m.addCafe(new Cafe(0, 1));
        m.addCafe(new Cafe(0, 2));
        Partida p = partida(m);
        p.executar(Comando.MOVER_DIREITA); // bate na pendência: 2 faltas restantes
        assertEquals(2, m.getNave().getVidas());
        p.executar(Comando.MOVER_ESQUERDA); // volta ao Campus

        ResultadoTurno r = p.executar(Comando.MOVER_BAIXO); // (0,1): café
        assertTrue(r.contem(Evento.TOMOU_CAFE));
        assertEquals(3, m.getNave().getVidas());
        assertEquals(1, m.getCafes().size());

        ResultadoTurno cheio = p.executar(Comando.MOVER_BAIXO); // (0,2): faltas já no máximo
        assertTrue(cheio.contem(Evento.TOMOU_CAFE));
        assertEquals(3, m.getNave().getVidas(), "não passa do máximo");
        assertTrue(m.getCafes().isEmpty(), "o café some mesmo assim");
    }

    @Test
    @DisplayName("A colisão informa qual vilão foi: pendência, procrastinação ou prazo")
    void qualVilao() {
        Missao comPendencia = missao(2);
        comPendencia.addAsteroide(new Pendencia(1, 0));
        assertTrue(partida(comPendencia).executar(Comando.MOVER_DIREITA).contem(Evento.BATEU_NA_PENDENCIA));

        Missao comPrazo = missao(2);
        comPrazo.addInimigo(new PrazoDeEntrega(2, 0));
        Partida p = partida(comPrazo);
        ResultadoTurno r = p.executar(Comando.MOVER_DIREITA);
        r = r.contem(Evento.COLISAO) ? r : p.executar(Comando.MOVER_DIREITA);
        assertTrue(r.contem(Evento.ALCANCADA_PELO_PRAZO));
        assertFalse(r.contem(Evento.PEGA_PELA_PROCRASTINACAO), "o prazo não é contado como procrastinação");

        Missao comProcrastinacao = missao(2);
        comProcrastinacao.addInimigo(new Procrastinacao(2, 0));
        Partida q = partida(comProcrastinacao);
        ResultadoTurno s = q.executar(Comando.MOVER_DIREITA);
        for (int i = 0; i < 20 && !s.contem(Evento.COLISAO); i++) {
            s = q.executar(i % 2 == 0 ? Comando.MOVER_ESQUERDA : Comando.MOVER_DIREITA); // vai e volta até ser pega
        }
        assertTrue(s.contem(Evento.PEGA_PELA_PROCRASTINACAO));
    }
}
