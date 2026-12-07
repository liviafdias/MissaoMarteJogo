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

/** Fase 7.6: Semana de provas (casas avisadas e atingidas no turno seguinte). */
class SemanaDeProvasTest {

    private static Missao missao(int meteoros) {
        Missao m = new Missao(Mapa.toroidal(5), new Nave("T", 2, 3));
        m.addPassageiro(new Disciplina("Longe", 10, -4, -4));
        m.setMeteorosPorTurno(meteoros);
        return m;
    }

    private static Partida partida(Missao m) {
        return new Partida(m, Dificuldade.FACIL, "T", new Random(9), new RelogioAjustavel(), 40, null);
    }

    @Test
    @DisplayName("Os avisos ficam perto da nave, nunca na casa dela, no Campus ou em livros")
    void avisosJustos() {
        Missao m = missao(3);
        Partida p = partida(m);
        p.executar(Comando.MOVER_DIREITA); // nave em (1,0)

        assertEquals(3, m.getAvisosDeMeteoro().size());
        for (int[] casa : m.getAvisosDeMeteoro()) {
            int distancia = m.getMapa().distancia(casa[0], casa[1], 1, 0);
            assertTrue(distancia >= 1 && distancia <= 3, "perto, mas não na casa da nave");
            assertFalse(m.posicaoOcupada(casa[0], casa[1]), "nem Campus nem livro");
        }
    }

    @Test
    @DisplayName("Entrar numa casa avisada é uma falta; a casa do livro e parar para pegar são seguros")
    void atingida() {
        Missao m = missao(200); // avisa todas as casas livres por perto
        m.addPassageiro(new Disciplina("Cálculo", 10, 2, -1));
        Partida p = partida(m);
        p.executar(Comando.MOVER_DIREITA); // (1,0): agora quase tudo ao redor está avisado

        ResultadoTurno r = p.executar(Comando.MOVER_DIREITA); // (2,0) estava avisada
        assertTrue(r.contem(Evento.COLISAO));
        assertTrue(r.contem(Evento.ATINGIDA_NA_SEMANA_DE_PROVAS));
        assertEquals(2, m.getNave().getVidas());

        ResultadoTurno noLivro = p.executar(Comando.MOVER_CIMA); // (2,-1): casa de livro nunca é avisada
        assertFalse(noLivro.contem(Evento.ATINGIDA_NA_SEMANA_DE_PROVAS));
        ResultadoTurno pegar = p.executar(Comando.EMBARCAR);     // a casa da nave nunca é avisada
        assertFalse(pegar.contem(Evento.ATINGIDA_NA_SEMANA_DE_PROVAS));
        assertEquals(2, m.getNave().getVidas());
    }

    @Test
    @DisplayName("Sem Semana de provas no semestre, não há avisos")
    void semMeteoros() {
        Missao m = missao(0);
        Partida p = partida(m);
        p.executar(Comando.MOVER_DIREITA);
        assertTrue(m.getAvisosDeMeteoro().isEmpty());
    }

    @Test
    @DisplayName("Bater e ser atingida no mesmo turno é uma falta só")
    void umaFaltaPorTurno() {
        Missao m = missao(200);
        m.addAsteroide(new missao.dominio.Asteroide(2, 0));
        Partida p = partida(m);
        p.executar(Comando.MOVER_DIREITA); // (1,0); (2,0) tem pendência, então não é avisada

        ResultadoTurno r = p.executar(Comando.MOVER_DIREITA); // bate na pendência
        assertTrue(r.contem(Evento.COLISAO));
        assertFalse(r.contem(Evento.ATINGIDA_NA_SEMANA_DE_PROVAS), "casa ocupada não é avisada");
        assertEquals(2, m.getNave().getVidas());
    }
}
