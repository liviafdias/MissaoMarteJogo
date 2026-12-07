package missao.telas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missao.aplicacao.Comando;
import missao.aplicacao.Evento;
import missao.aplicacao.Partida;
import missao.aplicacao.ResultadoTurno;
import missao.apoio.RelogioAjustavel;
import missao.dominio.Dificuldade;
import missao.dominio.Disciplina;
import missao.dominio.Mapa;
import missao.dominio.Missao;
import missao.dominio.Nave;

/** Fase 7 — CT-17: textos e sons dos eventos novos. */
class MensagensDaGraduacaoTest {

    @Test
    @DisplayName("CT-17: desembarque mostra quantas disciplinas foram entregues e os pontos")
    void desembarque() {
        Missao m = new Missao(Mapa.toroidal(2), new Nave("T", 2, 3));
        m.addPassageiro(new Disciplina("Cálculo", 15, 1, 0));
        m.addPassageiro(new Disciplina("Longe", 15, -2, 2));
        Partida p = new Partida(m, Dificuldade.MEDIO, "T", new Random(1), new RelogioAjustavel());
        p.executar(Comando.MOVER_DIREITA);
        assertEquals(List.of("Cálculo na nave (1/2)."), MensagensDoTurno.de(p.executar(Comando.EMBARCAR), m.getNave()));

        ResultadoTurno r = p.executar(Comando.MOVER_ESQUERDA);

        assertEquals(List.of("1 entregue no Campus! +15"), MensagensDoTurno.de(r, m.getNave()));
        assertEquals(List.of(Som.MOVER, Som.EMBARCAR), SonsDoTurno.de(r));
    }

    @Test
    @DisplayName("CT-17: combustível esgotado tem mensagem e som de derrota; travessia não gera texto")
    void combustivelETravessia() {
        ResultadoTurno semCombustivel = new ResultadoTurno(false, List.of(Evento.SEM_COMBUSTIVEL), null);
        Nave nave = new Nave("T", 1, 3);
        assertEquals(List.of("Combustível esgotado!"), MensagensDoTurno.de(semCombustivel, nave));
        assertEquals(List.of(Som.DERROTA), SonsDoTurno.de(semCombustivel));

        ResultadoTurno travessia = new ResultadoTurno(true, List.of(Evento.MOVEU, Evento.ATRAVESSOU_BORDA), null);
        assertTrue(MensagensDoTurno.de(travessia, nave).isEmpty());
        assertEquals(List.of(Som.MOVER), SonsDoTurno.de(travessia));
    }

    @Test
    @DisplayName("CT-17: derrotas no tema: faltas e créditos")
    void derrotas() {
        Nave nave = new Nave("T", 1, 3);
        assertEquals(List.of("Colisão! Reprovado por faltas!"),
                MensagensDoTurno.de(new ResultadoTurno(true, List.of(Evento.SEM_VIDAS), null), nave));
        assertEquals(List.of("Sem créditos para continuar!"),
                MensagensDoTurno.de(new ResultadoTurno(true, List.of(Evento.SEM_PONTOS), null), nave));
    }

    @Test
    @DisplayName("Fase 7.6: atingida na Semana de provas tem mensagem própria (sem repetir a de colisão)")
    void semanaDeProvas() {
        Nave nave = new Nave("T", 1, 2);
        ResultadoTurno r = new ResultadoTurno(true,
                List.of(Evento.MOVEU, Evento.COLISAO, Evento.ATINGIDA_NA_SEMANA_DE_PROVAS), null);
        assertEquals(List.of("Semana de provas! Faltas restantes: 2"), MensagensDoTurno.de(r, nave));
    }

    @Test
    @DisplayName("Cada vilão tem a sua mensagem de colisão; o café avisa as faltas")
    void mensagensDosViloes() {
        Nave nave = new Nave("T", 1, 3);
        nave.perderVida();
        assertEquals(List.of("O prazo te alcançou! Faltas restantes: 2"), MensagensDoTurno.de(
                new ResultadoTurno(true, List.of(Evento.MOVEU, Evento.COLISAO, Evento.ALCANCADA_PELO_PRAZO), null), nave));
        assertEquals(List.of("A procrastinação te pegou! Faltas restantes: 2"), MensagensDoTurno.de(
                new ResultadoTurno(true, List.of(Evento.MOVEU, Evento.COLISAO, Evento.PEGA_PELA_PROCRASTINACAO), null), nave));
        assertEquals(List.of("Bateu numa pendência! Faltas restantes: 2"), MensagensDoTurno.de(
                new ResultadoTurno(true, List.of(Evento.MOVEU, Evento.COLISAO, Evento.BATEU_NA_PENDENCIA), null), nave));
        assertEquals(List.of("Café! Faltas restantes: 2"), MensagensDoTurno.de(
                new ResultadoTurno(true, List.of(Evento.MOVEU, Evento.TOMOU_CAFE), null), nave));
    }

    @Test
    @DisplayName("Reprovar mostra quem deu a última falta")
    void reprovadoPeloPrazo() {
        Nave nave = new Nave("T", 1, 1);
        nave.perderVida();
        assertEquals(List.of("O prazo te alcançou! Reprovado por faltas!"), MensagensDoTurno.de(new ResultadoTurno(true,
                List.of(Evento.MOVEU, Evento.COLISAO, Evento.ALCANCADA_PELO_PRAZO, Evento.SEM_VIDAS), null), nave));
    }
}
