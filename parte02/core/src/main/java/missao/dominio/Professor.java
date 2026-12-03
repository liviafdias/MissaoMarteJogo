package missao.dominio;

public class Professor extends Passageiro {

    public static final int PONTUACAO = 10;

    public Professor(String nome, int x, int y) {
        super(nome, "Professor", x, y);
    }

    @Override
    public int getPontuacao() {
        return PONTUACAO;
    }

    @Override
    public char getSimbolo() {
        return 'P';
    }
}
