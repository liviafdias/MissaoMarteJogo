package missao.aplicacao;

import missao.dominio.Direcao;

/**
 * Ações que o jogador pode pedir em um turno. A interface (console, libGDX,
 * toque no Android) converte a entrada do usuário para um Comando antes de
 * chamar a regra do jogo.
 */
public enum Comando {

    MOVER_CIMA(Direcao.CIMA),
    MOVER_BAIXO(Direcao.BAIXO),
    MOVER_ESQUERDA(Direcao.ESQUERDA),
    MOVER_DIREITA(Direcao.DIREITA),
    EMBARCAR(null),
    ABANDONAR(null);

    private final Direcao direcao;

    Comando(Direcao direcao) {
        this.direcao = direcao;
    }

    public boolean ehMovimento() {
        return direcao != null;
    }

    /** Direção do movimento, ou null para comandos que não movem a nave. */
    public Direcao getDirecao() {
        return direcao;
    }
}
