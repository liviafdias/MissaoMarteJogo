package missao.dominio;

/**
 * Passageiro é abstrato: não existe "passageiro genérico" no jogo, e cada
 * subclasse é obrigada a definir sua pontuação e seu símbolo.
 */
public abstract class Passageiro extends ElementoEspacial {

    private final String nome;
    private final String tipo;

    protected Passageiro(String nome, String tipo, int x, int y) {
        super(x, y);
        this.nome = nome;
        this.tipo = tipo;
    }

    public String getNome() {
        return nome;
    }

    public String getTipo() {
        return tipo;
    }

    /** Pontuação polimórfica: cada tipo vale um valor diferente. */
    public abstract int getPontuacao();

    @Override
    public String getDescricao() {
        return tipo + " (+" + getPontuacao() + ")";
    }

    @Override
    public String toString() {
        return nome + " (" + tipo + ")";
    }
}
