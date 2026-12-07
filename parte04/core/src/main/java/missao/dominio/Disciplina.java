package missao.dominio;

/**
 * Disciplina do curso (fase 7, "Graduação em Marte"): é o passageiro dos
 * semestres. Aparece no mapa como um livro com o valor desenhado por cima;
 * o valor entra nos pontos quando a disciplina é entregue no Campus.
 */
public class Disciplina extends Passageiro {

    private final int valor;

    public Disciplina(String nome, int valor, int x, int y) {
        super(nome, "Disciplina", x, y);
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor da disciplina deve ser positivo.");
        }
        this.valor = valor;
    }

    @Override
    public int getPontuacao() {
        return valor;
    }

    @Override
    public char getSimbolo() {
        return 'L';
    }

    @Override
    public String getDescricao() {
        return "Disciplina (vale o nº)";
    }
}
