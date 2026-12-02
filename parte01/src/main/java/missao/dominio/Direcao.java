package missao.dominio;

/**
 * Direções de movimento da nave. O domínio não conhece teclas: a tradução
 * de 'w', 'a', 's', 'd' para uma direção fica na camada de console.
 */
public enum Direcao {

    CIMA(0, -1),
    BAIXO(0, 1),
    ESQUERDA(-1, 0),
    DIREITA(1, 0);

    private final int deltaX;
    private final int deltaY;

    Direcao(int deltaX, int deltaY) {
        this.deltaX = deltaX;
        this.deltaY = deltaY;
    }

    public int getDeltaX() {
        return deltaX;
    }

    public int getDeltaY() {
        return deltaY;
    }
}
