package missao.dominio;

public class Engenheiro extends Passageiro {

    public static final int PONTUACAO = 15;

    public Engenheiro(String nome, int x, int y) {
        super(nome, "Engenheiro", x, y);
    }

    @Override
    public int getPontuacao() {
        return PONTUACAO;
    }

    @Override
    public char getSimbolo() {
        return 'E';
    }
}
