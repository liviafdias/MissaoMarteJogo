package missao.telas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.badlogic.gdx.Input;

import missao.aplicacao.Comando;

/** Não abre janela: só confere a tradução tecla -> comando. */
class TecladoGraficoTest {

    @Test
    @DisplayName("WASD e setas viram os mesmos comandos de movimento")
    void wasdESetas() {
        assertEquals(Comando.MOVER_CIMA, TecladoGrafico.paraComando(Input.Keys.W));
        assertEquals(Comando.MOVER_CIMA, TecladoGrafico.paraComando(Input.Keys.UP));
        assertEquals(Comando.MOVER_BAIXO, TecladoGrafico.paraComando(Input.Keys.DOWN));
        assertEquals(Comando.MOVER_ESQUERDA, TecladoGrafico.paraComando(Input.Keys.A));
        assertEquals(Comando.MOVER_DIREITA, TecladoGrafico.paraComando(Input.Keys.RIGHT));
    }

    @Test
    @DisplayName("C ou espaço embarcam; Q ou ESC abandonam")
    void embarcarEAbandonar() {
        assertEquals(Comando.EMBARCAR, TecladoGrafico.paraComando(Input.Keys.C));
        assertEquals(Comando.EMBARCAR, TecladoGrafico.paraComando(Input.Keys.SPACE));
        assertEquals(Comando.ABANDONAR, TecladoGrafico.paraComando(Input.Keys.Q));
        assertEquals(Comando.ABANDONAR, TecladoGrafico.paraComando(Input.Keys.ESCAPE));
    }

    @Test
    @DisplayName("Outras teclas não viram comando")
    void teclaDesconhecida() {
        assertNull(TecladoGrafico.paraComando(Input.Keys.Z));
    }

    @Test
    @DisplayName("Toda tecla verificada pela tela da partida tem um comando")
    void teclasDaPartidaTemComando() {
        for (int tecla : TecladoGrafico.TECLAS_DA_PARTIDA) {
            assertNotNull(TecladoGrafico.paraComando(tecla), "tecla sem comando: " + tecla);
        }
    }

    @Test
    @org.junit.jupiter.api.DisplayName("Fase 7.3: teclas de direção viram direções; teclas de ação não")
    void direcaoDaTecla() {
        assertEquals(missao.dominio.Direcao.CIMA, TecladoGrafico.direcaoDaTecla(com.badlogic.gdx.Input.Keys.W));
        assertEquals(missao.dominio.Direcao.DIREITA, TecladoGrafico.direcaoDaTecla(com.badlogic.gdx.Input.Keys.RIGHT));
        assertEquals(null, TecladoGrafico.direcaoDaTecla(com.badlogic.gdx.Input.Keys.C));
        assertEquals(null, TecladoGrafico.direcaoDaTecla(com.badlogic.gdx.Input.Keys.X));
        assertEquals(8, TecladoGrafico.TECLAS_DE_MOVIMENTO.length);
        assertEquals(4, TecladoGrafico.TECLAS_DE_ACAO.length);
    }
}
