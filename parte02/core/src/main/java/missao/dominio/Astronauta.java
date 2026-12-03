package missao.dominio;

public class Astronauta extends Passageiro {

    public static final int PONTUACAO = 20;

    public Astronauta(String nome, int x, int y) {
        super(nome, "Astronauta", x, y);
    }

    @Override
    public int getPontuacao() {
        return PONTUACAO;
    }

    @Override
    public char getSimbolo() {
        return 'A';
    }
}
