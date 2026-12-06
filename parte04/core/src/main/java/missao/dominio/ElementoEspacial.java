package missao.dominio;

/**
 * Base de todo elemento que ocupa uma posição no mapa.
 * Concentra coordenadas, colisão e distância, e obriga cada subclasse a
 * informar o próprio símbolo e a própria descrição (usados no desenho e na
 * legenda), eliminando o uso de instanceof na interface.
 */
public abstract class ElementoEspacial {

    private int x;
    private int y;

    protected ElementoEspacial(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    /** Só as subclasses podem reposicionar o elemento (encapsulamento). */
    protected void setPosicao(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public boolean estaEm(int x, int y) {
        return this.x == x && this.y == y;
    }

    public boolean colideCom(ElementoEspacial outro) {
        return outro != null && outro.estaEm(this.x, this.y);
    }

    /** Distância de Manhattan: número de movimentos w/a/s/d entre dois pontos. */
    public int distanciaAte(int x, int y) {
        return Math.abs(this.x - x) + Math.abs(this.y - y);
    }

    /** Símbolo usado no desenho do mapa. */
    public abstract char getSimbolo();

    /** Texto usado na legenda do mapa. */
    public abstract String getDescricao();
}
