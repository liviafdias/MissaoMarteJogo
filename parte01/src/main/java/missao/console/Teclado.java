package missao.console;

import missao.aplicacao.Comando;

/** Traduz as teclas do console para comandos do jogo. */
public final class Teclado {

    private Teclado() {
    }

    /** Devolve o comando da tecla, ou null se a tecla não for um comando. */
    public static Comando paraComando(char tecla) {
        switch (Character.toLowerCase(tecla)) {
            case 'w':
                return Comando.MOVER_CIMA;
            case 's':
                return Comando.MOVER_BAIXO;
            case 'a':
                return Comando.MOVER_ESQUERDA;
            case 'd':
                return Comando.MOVER_DIREITA;
            case 'c':
                return Comando.EMBARCAR;
            case 'q':
                return Comando.ABANDONAR;
            default:
                return null;
        }
    }
}
