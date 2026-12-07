package missao.aplicacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missao.dominio.ElementoEspacial;
import missao.dominio.GradeDoCurso;
import missao.dominio.Inimigo;
import missao.dominio.Mapa;
import missao.dominio.Missao;
import missao.dominio.Passageiro;
import missao.dominio.Semestre;

/** Fase 7 — CT-15: todo semestre gerado é possível. */
class GeradorDeSemestreTest {

    @Test
    @DisplayName("CT-15: 4 semestres x 60 sorteios: conteúdo certo, sem sobreposição e sempre possível")
    void semestresPossiveis() {
        GeradorDeMissao gerador = new GeradorDeMissao(new Random(2026));
        for (Semestre semestre : GradeDoCurso.todos()) {
            for (int sorteio = 0; sorteio < 60; sorteio++) {
                Missao m = gerador.gerar(semestre);
                String contexto = semestre.nome() + ", sorteio " + sorteio;

                assertTrue(m.getMapa().ehToroidal(), contexto);
                assertEquals(Semestre.TAMANHO_DO_MAPA, m.getMapa().getTamanho(), contexto);
                assertEquals(Semestre.DISCIPLINAS, m.getPassageiros().size(), contexto);
                assertEquals(Semestre.PENDENCIAS, m.getAsteroides().size(), contexto);
                assertEquals(semestre.inimigos(), m.getInimigos().size(), contexto);
                assertEquals(semestre.perseguidores(),
                        m.getInimigos().stream().filter(i -> i instanceof missao.dominio.PrazoDeEntrega).count(), contexto);
                assertEquals(semestre.meteoros(), m.getMeteorosPorTurno(), contexto);
                assertEquals(semestre.cafes(), m.getCafes().size(), contexto);
                assertTrue(m.getAsteroides().stream().allMatch(a -> a instanceof missao.dominio.Pendencia), contexto);
                assertEquals(semestre.inimigos() - semestre.perseguidores(), m.getInimigos().stream()
                        .filter(i -> i.getClass() == missao.dominio.Procrastinacao.class).count(), contexto);
                assertEquals(semestre.capacidade(), m.getNave().getCapacidade(), contexto);
                assertEquals(Semestre.FALTAS, m.getNave().getVidas(), contexto);
                for (Passageiro p : m.getPassageiros()) {
                    assertEquals(semestre.valorDoLivro(), p.getPontuacao(), contexto);
                }

                Set<String> casas = new HashSet<>();
                for (ElementoEspacial e : m.getElementos()) {
                    if (e != m.getNave()) {
                        assertFalse(m.getMapa().ehBase(e.getX(), e.getY()), "Campus livre: " + contexto);
                        assertTrue(casas.add(e.getX() + "," + e.getY()), "sem sobreposição: " + contexto);
                    }
                }
                for (Inimigo i : m.getInimigos()) {
                    assertTrue(m.getMapa().distancia(i.getX(), i.getY(), Mapa.BASE_X, Mapa.BASE_Y) >= 3,
                            "inimigo longe do Campus: " + contexto);
                }
                assertTrue(gerador.semestrePossivel(m, semestre), "possível: " + contexto);
            }
        }
    }

    @Test
    @DisplayName("CT-15: um livro cercado por pendências torna o semestre impossível")
    void livroCercado() {
        Missao m = new Missao(Mapa.toroidal(5), new missao.dominio.Nave("T", 2, 3));
        m.addPassageiro(new missao.dominio.Disciplina("Presa", 10, 3, 3));
        m.addAsteroide(new missao.dominio.Asteroide(2, 3));
        m.addAsteroide(new missao.dominio.Asteroide(4, 3));
        m.addAsteroide(new missao.dominio.Asteroide(3, 2));
        m.addAsteroide(new missao.dominio.Asteroide(3, 4));

        assertFalse(new GeradorDeMissao(new Random(1)).semestrePossivel(m, GradeDoCurso.semestre(1)));
    }
}
