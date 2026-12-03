package missao.dominio;

/** Encapsula a pontuação da partida. */
public class Pontuacao {

    public static final int CUSTO_MOVIMENTO = 1;

    private int valor;

    public Pontuacao(int valorInicial) {
        this.valor = valorInicial;
    }

    public int getValor() {
        return valor;
    }

    public void gastarMovimento() {
        valor -= CUSTO_MOVIMENTO;
    }

    public void adicionar(int pontos) {
        valor += pontos;
    }

    public boolean zerada() {
        return valor <= 0;
    }
}
