package missao.dominio;

/** Obstáculo fixo. */
public class Asteroide extends ElementoEspacial {

    public Asteroide(int x, int y) {
        super(x, y);
    }

    @Override
    public char getSimbolo() {
        return 'o';
    }

    @Override
    public String getDescricao() {
        return "Asteroide";
    }
}
