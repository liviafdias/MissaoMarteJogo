package missao.telas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missao.dominio.Direcao;

/** Fase 7.3: ritmo do "segurar para andar", com tempos simulados (sem relógio real). */
class RepeticaoDeMovimentoTest {

    private static final float QUADRO = 1f / 60;

    /** Simula `segundos` segurando a direção e conta os passos pedidos. */
    private static int segurar(RepeticaoDeMovimento r, Direcao direcao, float segundos) {
        int passos = 0;
        for (float t = 0; t < segundos; t += QUADRO) {
            if (r.atualizar(direcao, QUADRO) != null) {
                passos++;
            }
        }
        return passos;
    }

    @Test
    @DisplayName("Começar a segurar dá um passo imediato; um toque rápido é um passo só")
    void primeiroPassoImediato() {
        RepeticaoDeMovimento r = new RepeticaoDeMovimento();
        assertEquals(Direcao.DIREITA, r.atualizar(Direcao.DIREITA, QUADRO));
        assertEquals(0, segurar(r, Direcao.DIREITA, 0.2f), "ainda no atraso inicial");
        assertNull(r.atualizar(null, QUADRO));
    }

    @Test
    @DisplayName("Segurando, sai um passo a cada intervalo depois do atraso inicial")
    void repete() {
        RepeticaoDeMovimento r = new RepeticaoDeMovimento();
        int passos = segurar(r, Direcao.CIMA, 1.0f);
        // 1 imediato + passos em 0,25 / 0,38 / 0,51 / 0,64 / 0,77 / 0,90 s
        assertEquals(7, passos);
    }

    @Test
    @DisplayName("Mudar de direção dá um passo imediato na direção nova")
    void mudaDirecao() {
        RepeticaoDeMovimento r = new RepeticaoDeMovimento();
        r.atualizar(Direcao.CIMA, QUADRO);
        assertEquals(Direcao.ESQUERDA, r.atualizar(Direcao.ESQUERDA, QUADRO));
    }

    @Test
    @DisplayName("Travada (bateu ou chegou num livro), só anda de novo depois de soltar ou mudar de direção")
    void travar() {
        RepeticaoDeMovimento r = new RepeticaoDeMovimento();
        r.atualizar(Direcao.BAIXO, QUADRO);
        r.travar();
        assertTrue(r.estaTravada());
        assertEquals(0, segurar(r, Direcao.BAIXO, 2f), "segurando a mesma direção, fica parada");

        assertEquals(Direcao.DIREITA, r.atualizar(Direcao.DIREITA, QUADRO), "mudar de direção destrava");

        r.travar();
        r.atualizar(null, QUADRO); // soltou
        assertEquals(Direcao.DIREITA, r.atualizar(Direcao.DIREITA, QUADRO), "soltar e tocar de novo destrava");
    }
}
