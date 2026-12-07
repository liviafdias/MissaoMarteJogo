package missao.dominio;

/**
 * Obstáculo fixo da Graduação em Marte: uma pilha de formulários carimbados.
 * A burocracia não se mexe, mas atrapalha o caminho: bater é ganhar uma falta.
 * É um Asteroide com outro nome e outra imagem (mesmas regras).
 */
public class Pendencia extends Asteroide {

    public Pendencia(int x, int y) {
        super(x, y);
    }

    @Override
    public char getSimbolo() {
        return 'F';
    }

    @Override
    public String getDescricao() {
        return "Pendência";
    }
}
