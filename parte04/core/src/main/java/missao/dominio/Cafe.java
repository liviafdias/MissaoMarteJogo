package missao.dominio;

/**
 * Item bom da Graduação em Marte: ao passar por cima, a nave toma o café e
 * recupera uma falta (sem passar do máximo). Não ocupa lugar na nave e os
 * inimigos não entram na casa dele.
 */
public class Cafe extends ElementoEspacial {

    public Cafe(int x, int y) {
        super(x, y);
    }

    @Override
    public char getSimbolo() {
        return 'C';
    }

    @Override
    public String getDescricao() {
        return "Café (devolve 1 falta)";
    }
}
