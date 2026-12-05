package missao.telas;

import com.badlogic.gdx.Input;

import missao.aplicacao.Comando;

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

    /** Teclas verificadas a cada quadro pela tela da partida. */
    static final int[] TECLAS_DA_PARTIDA = {
        Input.Keys.W, Input.Keys.UP, Input.Keys.S, Input.Keys.DOWN,
        Input.Keys.A, Input.Keys.LEFT, Input.Keys.D, Input.Keys.RIGHT,
        Input.Keys.C, Input.Keys.SPACE, Input.Keys.Q, Input.Keys.ESCAPE
    };
}
