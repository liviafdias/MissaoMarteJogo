package missao.aplicacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missao.apoio.RelogioAjustavel;
import missao.dominio.Disciplina;
import missao.dominio.Mapa;
import missao.dominio.Missao;
import missao.dominio.Nave;
import missao.dominio.Semestre;

/** Fase 7 — CT-12 e CT-13: a campanha de semestres, sem libGDX. */
class GraduacaoTest {

    /**
     * Gerador de teste: cada semestre tem uma só disciplina, ao lado do Campus,
     * para o teste vencer com 2 comandos (direita pega o livro, esquerda entrega).
     */
    private static final class GeradorDeTeste extends GeradorDeMissao {
        GeradorDeTeste() {
            super(new Random(1));
        }

        @Override
        public Missao gerar(Semestre semestre) {
            Missao m = new Missao(Mapa.toroidal(Semestre.TAMANHO_DO_MAPA), new Nave("T", semestre.capacidade(), 3));
            m.addPassageiro(new Disciplina("Algoritmos", semestre.valorDoLivro(), 1, 0));
            return m;
        }
    }

    private final RelogioAjustavel relogio = new RelogioAjustavel();

    private Graduacao graduacao(ModoDeJogo modo) {
        return new Graduacao(modo, "Lívia", new GeradorDeTeste(), new Random(1), relogio);
    }

    /** Joga e vence o semestre atual: 2 movimentos (-2 créditos) e uma entrega. */
    private static Partida vencer(Graduacao g) {
        Partida p = g.iniciarSemestre();
        assertTrue(p.temColetaAutomatica(), "na Graduação a coleta é automática");
        assertTrue(p.executar(Comando.MOVER_DIREITA).contem(Evento.EMBARCOU)); // passou por cima: pegou
        p.executar(Comando.MOVER_ESQUERDA);
        assertEquals(EstadoPartida.VITORIA, p.getEstado());
        return p;
    }

    @Test
    @DisplayName("CT-12: vencer soma os pontos ao total e avança de semestre")
    void venceEAvanca() {
        Graduacao g = graduacao(ModoDeJogo.CLASSICO);
        Partida primeiro = vencer(g);

        g.concluirSemestre(primeiro);

        int esperado = Semestre.CREDITOS_INICIAIS - 2 + 10; // 1º semestre: livro vale 10
        assertEquals(esperado, g.getPontosTotais());
        assertEquals(2, g.getSemestre().numero());
        assertEquals(1, g.getSemestresConcluidos());
        assertFalse(g.terminou());
    }

    @Test
    @DisplayName("CT-12: vencer o 4º semestre é a Formatura, com a soma de todos")
    void formatura() {
        Graduacao g = graduacao(ModoDeJogo.CLASSICO);
        int totalEsperado = 0;
        for (int numero = 1; numero <= 4; numero++) {
            Partida p = vencer(g);
            totalEsperado += p.getPontos();
            g.concluirSemestre(p);
        }
        assertEquals(Graduacao.Situacao.FORMADA, g.getSituacao());
        assertTrue(g.terminou());
        assertEquals(4, g.getSemestresConcluidos());
        assertEquals(totalEsperado, g.getPontosTotais());
        assertEquals(4, g.getDisciplinasEntregues());
        assertThrows(IllegalStateException.class, g::iniciarSemestre);
    }

    @Test
    @DisplayName("CT-13: perder encerra o curso com o total acumulado até ali")
    void perderEncerra() {
        Graduacao g = graduacao(ModoDeJogo.CLASSICO);
        g.concluirSemestre(vencer(g));
        int totalAntes = g.getPontosTotais();

        Partida segundo = g.iniciarSemestre();
        segundo.executar(Comando.ABANDONAR);
        g.concluirSemestre(segundo);

        assertEquals(Graduacao.Situacao.ENCERRADA, g.getSituacao());
        assertEquals(totalAntes, g.getPontosTotais(), "o semestre perdido não soma");
        assertEquals(1, g.getSemestresConcluidos());
    }

    @Test
    @DisplayName("Contra o tempo: cada semestre recebe o combustível da grade")
    void combustivelDoModo() {
        Graduacao tempo = graduacao(ModoDeJogo.CONTRA_O_TEMPO);
        Partida p = tempo.iniciarSemestre();
        assertTrue(p.temCombustivel());
        assertEquals(85, p.getCombustivelRestanteSegundos());

        Graduacao classico = graduacao(ModoDeJogo.CLASSICO);
        assertFalse(classico.iniciarSemestre().temCombustivel());
        assertNull(ModoDeJogo.CLASSICO.combustivelDe(classico.getSemestre()));
    }

    @Test
    @DisplayName("Trancar só entre semestres; partida em andamento não pode ser concluída")
    void trancarERegras() {
        Graduacao g = graduacao(ModoDeJogo.CLASSICO);
        Partida emAndamento = g.iniciarSemestre();
        assertThrows(IllegalArgumentException.class, () -> g.concluirSemestre(emAndamento));
        g.trancar();
        assertFalse(g.terminou(), "com partida em andamento, trancar não faz nada");

        Graduacao outra = graduacao(ModoDeJogo.CLASSICO);
        outra.trancar();
        assertEquals(Graduacao.Situacao.ENCERRADA, outra.getSituacao());
        assertEquals(0, outra.getPontosTotais());
    }
}
