package missao.aplicacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missao.dominio.Dificuldade;
import missao.dominio.ElementoEspacial;
import missao.dominio.Mapa;
import missao.dominio.Missao;

class GeradorDeMissaoTest {

    @Test
    @DisplayName("Cria a quantidade de cada elemento definida pela dificuldade")
    void quantidadesPorDificuldade() {
        for (Dificuldade d : Dificuldade.values()) {
            Missao m = new GeradorDeMissao(new Random(3)).gerar(new Mapa(5), d);
            assertEquals(d.getQuantidadePassageiros(), m.getPassageiros().size(), d + ": passageiros");
            assertEquals(d.getQuantidadeAsteroides(), m.getAsteroides().size(), d + ": asteroides");
            assertEquals(d.getQuantidadeInimigos(), m.getInimigos().size(), d + ": inimigos");
            assertEquals(d.getVidas(), m.getNave().getVidas(), d + ": vidas");
        }
    }

    @Test
    @DisplayName("A capacidade da nave é igual ao número de passageiros")
    void capacidadeIgualAosPassageiros() {
        for (Dificuldade d : Dificuldade.values()) {
            Missao m = new GeradorDeMissao(new Random(5)).gerar(new Mapa(4), d);
            assertEquals(d.getQuantidadePassageiros(), m.getNave().getCapacidade());
        }
    }

    @Test
    @DisplayName("Nenhum elemento começa sobre outro nem na base, inclusive no menor mapa")
    void semSobreposicao() {
        for (int semente = 0; semente < 300; semente++) {
            Dificuldade d = Dificuldade.values()[semente % 3];
            Mapa mapa = new Mapa(2 + semente % 6);
            Missao m = new GeradorDeMissao(new Random(semente)).gerar(mapa, d);

            Set<String> ocupadas = new HashSet<>();
            for (ElementoEspacial e : m.getElementos()) {
                assertTrue(ocupadas.add(e.getX() + "," + e.getY()), "sobreposição na semente " + semente);
                assertTrue(mapa.contem(e.getX(), e.getY()));
                if (e != m.getNave()) {
                    assertFalse(mapa.ehBase(e.getX(), e.getY()), "elemento na base na semente " + semente);
                }
            }
        }
    }

    @Test
    @DisplayName("A mesma semente gera a mesma missão (testes reproduzíveis)")
    void mesmaSementeMesmaMissao() {
        Missao a = new GeradorDeMissao(new Random(99)).gerar(new Mapa(5), Dificuldade.DIFICIL);
        Missao b = new GeradorDeMissao(new Random(99)).gerar(new Mapa(5), Dificuldade.DIFICIL);
        assertEquals(posicoes(a), posicoes(b));
    }

    private List<String> posicoes(Missao m) {
        List<String> lista = new ArrayList<>();
        for (ElementoEspacial e : m.getElementos()) {
            lista.add(e.getSimbolo() + "@" + e.getX() + "," + e.getY());
        }
        return lista;
    }
}
