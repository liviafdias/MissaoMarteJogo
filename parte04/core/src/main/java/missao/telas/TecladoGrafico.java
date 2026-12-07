package missao.telas;

import com.badlogic.gdx.Input;

import missao.aplicacao.Comando;
import missao.dominio.Direcao;

/**
 * Traduz as teclas da versão gráfica em comandos do jogo.
 * Aceita W/A/S/D (como no console) e também as setas do teclado.
 * Nenhuma regra aqui: só a tradução.
 */
public final class TecladoGrafico {

    private TecladoGrafico() {
    }

    /** Comando da tecla, ou null se a tecla não for um comando da partida. */
    public static Comando paraComando(int tecla) {
        switch (tecla) {
            case Input.Keys.W:
            case Input.Keys.UP:
                return Comando.MOVER_CIMA;
            case Input.Keys.S:
            case Input.Keys.DOWN:
                return Comando.MOVER_BAIXO;
            case Input.Keys.A:
            case Input.Keys.LEFT:
                return Comando.MOVER_ESQUERDA;
            case Input.Keys.D:
            case Input.Keys.RIGHT:
                return Comando.MOVER_DIREITA;
            case Input.Keys.C:
            case Input.Keys.SPACE:
                return Comando.EMBARCAR;
            case Input.Keys.Q:
            case Input.Keys.ESCAPE:
                return Comando.ABANDONAR;
            default:
                return null;
        }
    }

    /**
     * Fase 7.3: direção de uma tecla de movimento (W/A/S/D ou setas), ou null.
     * A tela usa para o "segurar para andar" (RepeticaoDeMovimento).
     */
    public static Direcao direcaoDaTecla(int tecla) {
        Comando comando = paraComando(tecla);
        return comando != null && comando.ehMovimento() ? comando.getDirecao() : null;
    }

    /** Teclas de direção, verificadas enquanto estão pressionadas (segurar para andar). */
    static final int[] TECLAS_DE_MOVIMENTO = {
        Input.Keys.W, Input.Keys.UP, Input.Keys.S, Input.Keys.DOWN,
        Input.Keys.A, Input.Keys.LEFT, Input.Keys.D, Input.Keys.RIGHT
    };

    /** Teclas de ação (embarcar, abandonar), verificadas só no momento em que são apertadas. */
    static final int[] TECLAS_DE_ACAO = {
        Input.Keys.C, Input.Keys.SPACE, Input.Keys.Q, Input.Keys.ESCAPE
    };

    /** Teclas verificadas a cada quadro pela tela da partida. */
    static final int[] TECLAS_DA_PARTIDA = {
        Input.Keys.W, Input.Keys.UP, Input.Keys.S, Input.Keys.DOWN,
        Input.Keys.A, Input.Keys.LEFT, Input.Keys.D, Input.Keys.RIGHT,
        Input.Keys.C, Input.Keys.SPACE, Input.Keys.Q, Input.Keys.ESCAPE
    };
}
