package missao.aplicacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missao.apoio.RandomRoteirizado;
import missao.apoio.RelogioAjustavel;
import missao.dominio.Asteroide;
import missao.dominio.Astronauta;
import missao.dominio.Dificuldade;
import missao.dominio.Inimigo;
import missao.dominio.Mapa;
import missao.dominio.Missao;
import missao.dominio.Nave;
import missao.dominio.Professor;

/**
 * Testa as regras do turno sem console e sem sorteio: os cenários são
 * montados à mão (mapa de -2 a 2) e o relógio é controlado pelo teste.
 */
class PartidaTest {

    private RelogioAjustavel relogio;

    @BeforeEach
    void prepararRelogio() {
        relogio = new RelogioAjustavel();
    }

    private Missao missao(int capacidade, int vidas) {
        return new Missao(new Mapa(2), new Nave("T", capacidade, vidas));
    }

    private Partida partida(Missao missao, Dificuldade dificuldade) {
        return new Partida(missao, dificuldade, "Teste", new Random(1), relogio);
    }

    @Test
    @DisplayName("Mover gasta 1 ponto e conta 1 movimento")
    void movimentoGastaPonto() {
        Missao m = missao(1, 3);
        m.addPassageiro(new Professor("P", 2, 2));
        Partida p = partida(m, Dificuldade.MEDIO);

        ResultadoTurno r = p.executar(Comando.MOVER_DIREITA);

        assertTrue(r.consumiuTurno());
        assertTrue(r.contem(Evento.MOVEU));
        assertEquals(29, p.getPontos());
        assertEquals(1, p.getMovimentos());
    }

    @Test
    @DisplayName("Bater na borda do mapa não gasta ponto nem turno")
    void bordaNaoConsomeTurno() {
        Missao m = missao(1, 3);
        m.addPassageiro(new Professor("P", 2, 2));
        Partida p = partida(m, Dificuldade.MEDIO);
        p.executar(Comando.MOVER_CIMA);
        p.executar(Comando.MOVER_CIMA);

        ResultadoTurno r = p.executar(Comando.MOVER_CIMA);

        assertFalse(r.consumiuTurno());
        assertTrue(r.contem(Evento.LIMITE_DO_MAPA));
        assertEquals(28, p.getPontos());
        assertEquals(2, p.getMovimentos());
    }

    @Test
    @DisplayName("Embarcar sem passageiro na casa não consome turno")
    void embarcarSemPassageiro() {
        Missao m = missao(1, 3);
        m.addPassageiro(new Professor("P", 2, 2));
        Partida p = partida(m, Dificuldade.MEDIO);

        ResultadoTurno r = p.executar(Comando.EMBARCAR);

        assertFalse(r.consumiuTurno());
        assertTrue(r.contem(Evento.SEM_PASSAGEIRO));
        assertEquals(30, p.getPontos());
    }

    // Alterado na fase 7 (arquitetura.md, 16.6): os pontos entram no DESEMBARQUE na base, não mais no embarque.
    @Test
    @DisplayName("Embarcar não soma pontos; o valor entra ao desembarcar na base")
    void embarcarSomaPontosNoDesembarque() {
        Missao m = missao(2, 3);
        Astronauta astronauta = new Astronauta("A", 1, 0);
        m.addPassageiro(astronauta);
        m.addPassageiro(new Professor("P", 2, 2));
        Partida p = partida(m, Dificuldade.MEDIO);
        p.executar(Comando.MOVER_DIREITA);

        ResultadoTurno r = p.executar(Comando.EMBARCAR);

        assertTrue(r.contem(Evento.EMBARCOU));
        assertSame(astronauta, r.embarcado());
        assertEquals(29, p.getPontos(), "embarcar não soma pontos");

        ResultadoTurno volta = p.executar(Comando.MOVER_ESQUERDA);
        assertTrue(volta.contem(Evento.DESEMBARCOU));
        assertEquals(28 + 20, p.getPontos(), "o valor do astronauta entra no desembarque");
    }

    @Test
    @DisplayName("Com a nave cheia, o embarque é recusado sem consumir turno")
    void naveCheia() {
        Missao m = missao(1, 3);
        m.addPassageiro(new Professor("P1", 1, 0));
        m.addPassageiro(new Professor("P2", 2, 0));
        Partida p = partida(m, Dificuldade.MEDIO);
        p.executar(Comando.MOVER_DIREITA);
        p.executar(Comando.EMBARCAR);
        p.executar(Comando.MOVER_DIREITA);

        ResultadoTurno r = p.executar(Comando.EMBARCAR);

        assertFalse(r.consumiuTurno());
        assertTrue(r.contem(Evento.NAVE_CHEIA));
    }

    @Test
    @DisplayName("Colidir com asteroide tira 1 vida")
    void colisaoTiraVida() {
        Missao m = missao(1, 3);
        m.addPassageiro(new Professor("P", 2, 2));
        m.addAsteroide(new Asteroide(1, 0));
        Partida p = partida(m, Dificuldade.MEDIO);

        ResultadoTurno r = p.executar(Comando.MOVER_DIREITA);

        assertTrue(r.contem(Evento.COLISAO));
        assertFalse(r.contem(Evento.SEM_VIDAS));
        assertEquals(2, m.getNave().getVidas());
        assertEquals(EstadoPartida.EM_ANDAMENTO, p.getEstado());
    }

    @Test
    @DisplayName("Colidir com inimigo tira 1 vida")
    void colisaoComInimigo() {
        Missao m = missao(1, 3);
        m.addPassageiro(new Professor("P", 2, 2));
        m.addInimigo(new Inimigo(-2, -2));
        // O inimigo será sorteado para (1,0): nextInt(5) devolve 3 e 2 (-2+3 = 1, -2+2 = 0)
        Partida p = new Partida(m, Dificuldade.MEDIO, "Teste", new RandomRoteirizado(3, 2), relogio);

        ResultadoTurno r = p.executar(Comando.MOVER_DIREITA);

        assertTrue(r.contem(Evento.COLISAO));
        assertEquals(2, m.getNave().getVidas());
    }

    @Test
    @DisplayName("Perder a última vida encerra com derrota")
    void semVidasEncerra() {
        Missao m = missao(1, 1);
        m.addPassageiro(new Professor("P", 2, 2));
        m.addAsteroide(new Asteroide(1, 0));
        Partida p = partida(m, Dificuldade.MEDIO);

        ResultadoTurno r = p.executar(Comando.MOVER_DIREITA);

        assertTrue(r.contem(Evento.SEM_VIDAS));
        assertEquals(EstadoPartida.DERROTA_SEM_VIDAS, p.getEstado());
    }

    @Test
    @DisplayName("Chegar a zero pontos encerra com derrota")
    void pontuacaoZeradaEncerra() {
        Missao m = missao(1, 3);
        m.addPassageiro(new Professor("P", 2, 2));
        Partida p = partida(m, Dificuldade.DIFICIL); // começa com 20 pontos

        for (int i = 0; i < 19; i++) {
            p.executar(i % 2 == 0 ? Comando.MOVER_ESQUERDA : Comando.MOVER_DIREITA);
        }
        assertEquals(EstadoPartida.EM_ANDAMENTO, p.getEstado());

        ResultadoTurno r = p.executar(Comando.MOVER_ESQUERDA);

        assertTrue(r.contem(Evento.SEM_PONTOS));
        assertEquals(0, p.getPontos());
        assertEquals(EstadoPartida.DERROTA_SEM_PONTOS, p.getEstado());
    }

    @Test
    @DisplayName("Vence ao voltar para a base com todos os passageiros")
    void vitoria() {
        Missao m = missao(1, 3);
        m.addPassageiro(new Professor("P", 1, 0));
        Partida p = partida(m, Dificuldade.MEDIO);
        p.executar(Comando.MOVER_DIREITA);
        p.executar(Comando.EMBARCAR);

        ResultadoTurno r = p.executar(Comando.MOVER_ESQUERDA);

        assertTrue(r.contem(Evento.VITORIA));
        assertEquals(EstadoPartida.VITORIA, p.getEstado());
        assertEquals(30 - 2 + 10, p.getPontos());
        assertEquals(1, p.getPassageirosResgatados());
    }

    @Test
    @DisplayName("Todos embarcados mas fora da base ainda não é vitória")
    void todosEmbarcadosForaDaBase() {
        Missao m = missao(1, 3);
        m.addPassageiro(new Professor("P", 1, 0));
        Partida p = partida(m, Dificuldade.MEDIO);
        p.executar(Comando.MOVER_DIREITA);

        ResultadoTurno r = p.executar(Comando.EMBARCAR);

        assertFalse(r.contem(Evento.VITORIA));
        assertEquals(EstadoPartida.EM_ANDAMENTO, p.getEstado());
    }

    @Test
    @DisplayName("Abandonar encerra a partida sem consumir turno")
    void abandonar() {
        Missao m = missao(1, 3);
        m.addPassageiro(new Professor("P", 2, 2));
        Partida p = partida(m, Dificuldade.MEDIO);

        ResultadoTurno r = p.executar(Comando.ABANDONAR);

        assertFalse(r.consumiuTurno());
        assertEquals(EstadoPartida.ABANDONADA, p.getEstado());
        assertEquals(30, p.getPontos());
    }

    @Test
    @DisplayName("Depois do fim, nenhum comando é aceito")
    void naoAceitaComandoDepoisDoFim() {
        Missao m = missao(1, 3);
        m.addPassageiro(new Professor("P", 2, 2));
        Partida p = partida(m, Dificuldade.MEDIO);
        p.executar(Comando.ABANDONAR);

        assertThrows(IllegalStateException.class, () -> p.executar(Comando.MOVER_CIMA));
    }

    @Test
    @DisplayName("O tempo de jogo vem do relógio e para no fim da partida")
    void tempoDeJogo() {
        Missao m = missao(1, 3);
        m.addPassageiro(new Professor("P", 1, 0));
        Partida p = partida(m, Dificuldade.MEDIO);

        relogio.avancarSegundos(12);
        assertEquals(12, p.getTempoDeJogoSegundos());

        p.executar(Comando.MOVER_DIREITA);
        p.executar(Comando.EMBARCAR);
        relogio.avancarSegundos(3);
        p.executar(Comando.MOVER_ESQUERDA); // vitória
        relogio.avancarSegundos(100);

        assertEquals(15, p.getTempoDeJogoSegundos());
    }

    @Test
    @DisplayName("Indicadores fecham: a bordo + restantes = total de passageiros")
    void indicadoresFecham() {
        Missao m = missao(3, 3);
        m.addPassageiro(new Professor("P", 1, 0));
        m.addPassageiro(new Astronauta("A", 2, 0));
        m.addPassageiro(new Professor("P2", 2, 2));
        Partida p = partida(m, Dificuldade.MEDIO);
        Comando[] roteiro = {
            Comando.MOVER_DIREITA, Comando.EMBARCAR, Comando.MOVER_DIREITA, Comando.EMBARCAR,
            Comando.MOVER_BAIXO, Comando.MOVER_BAIXO, Comando.EMBARCAR
        };
        for (Comando comando : roteiro) {
            p.executar(comando);
            int aBordo = m.getNave().getQuantidadeEmbarcada();
            int restantes = m.getPassageiros().size();
            assertEquals(m.getTotalDePassageiros(), aBordo + restantes);
        }
        assertEquals(3, m.getNave().getQuantidadeEmbarcada());
    }
}
