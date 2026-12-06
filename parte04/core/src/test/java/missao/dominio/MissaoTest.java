package missao.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MissaoTest {

    private Missao novaMissao(int capacidade) {
        return new Missao(new Mapa(2), new Nave("T", capacidade, 3));
    }

    @Test
    @DisplayName("A base continua reservada mesmo depois que a nave sai dela")
    void baseSempreOcupada() {
        Missao missao = novaMissao(1);
        missao.getNave().mover(Direcao.DIREITA, missao.getMapa());
        assertTrue(missao.posicaoOcupada(0, 0));
        assertTrue(missao.posicaoOcupada(1, 0));
        assertFalse(missao.posicaoOcupada(-1, 0));
    }

    @Test
    @DisplayName("Detecta colisão com asteroide")
    void colisaoComAsteroide() {
        Missao missao = novaMissao(1);
        missao.addAsteroide(new Asteroide(1, 0));
        assertFalse(missao.verificaColisao());
        missao.getNave().mover(Direcao.DIREITA, missao.getMapa());
        assertTrue(missao.verificaColisao());
    }

    @Test
    @DisplayName("Detecta colisão com inimigo")
    void colisaoComInimigo() {
        Missao missao = novaMissao(1);
        missao.addInimigo(new Inimigo(0, 1));
        missao.getNave().mover(Direcao.BAIXO, missao.getMapa());
        assertTrue(missao.verificaColisao());
    }

    @Test
    @DisplayName("Embarcar tira o passageiro do mapa e o total continua o mesmo")
    void embarqueRemoveDoMapa() {
        Missao missao = novaMissao(2);
        Professor professor = new Professor("P", 1, 0);
        missao.addPassageiro(professor);
        missao.addPassageiro(new Engenheiro("E", 2, 0));
        missao.getNave().mover(Direcao.DIREITA, missao.getMapa());

        assertSame(professor, missao.embarcarPassageiroNaPosicao());
        assertEquals(1, missao.getPassageiros().size());
        assertEquals(1, missao.getNave().getQuantidadeEmbarcada());
        assertEquals(2, missao.getTotalDePassageiros());
    }

    @Test
    @DisplayName("Com a nave cheia, o passageiro continua no mapa")
    void naveCheiaMantemPassageiro() {
        Missao missao = novaMissao(1);
        missao.addPassageiro(new Professor("P1", 1, 0));
        missao.addPassageiro(new Professor("P2", 2, 0));
        missao.getNave().mover(Direcao.DIREITA, missao.getMapa());
        missao.embarcarPassageiroNaPosicao();
        missao.getNave().mover(Direcao.DIREITA, missao.getMapa());

        assertNull(missao.embarcarPassageiroNaPosicao());
        assertEquals(1, missao.getPassageiros().size());
    }

    @Test
    @DisplayName("Só conclui com todos embarcados e a nave na base")
    void concluidaExigeTodosENaBase() {
        Missao missao = novaMissao(1);
        missao.addPassageiro(new Astronauta("A", 1, 0));
        assertFalse(missao.concluida());

        missao.getNave().mover(Direcao.DIREITA, missao.getMapa());
        missao.embarcarPassageiroNaPosicao();
        assertFalse(missao.concluida());

        missao.getNave().mover(Direcao.ESQUERDA, missao.getMapa());
        assertTrue(missao.concluida());
    }

    @Test
    @DisplayName("Inimigos ficam no mapa e não param na base")
    void inimigosNaoParamNaBase() {
        Missao missao = new Missao(new Mapa(3), new Nave("T", 1, 3));
        missao.addInimigo(new Inimigo(2, 2));
        missao.addInimigo(new Inimigo(-2, -2));
        Random random = new Random(7);
        for (int turno = 0; turno < 200; turno++) {
            missao.moverInimigos(random);
            for (Inimigo inimigo : missao.getInimigos()) {
                assertTrue(missao.getMapa().contem(inimigo.getX(), inimigo.getY()));
                assertFalse(missao.getMapa().ehBase(inimigo.getX(), inimigo.getY()));
            }
        }
    }
}
