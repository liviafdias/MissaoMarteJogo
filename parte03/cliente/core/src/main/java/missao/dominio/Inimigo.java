package missao.dominio;

import java.util.Random;

/**
 * Inimigo com movimentação aleatória: a cada turno é reposicionado em uma
 * casa sorteada dentro do mapa. O Random é recebido de fora, o que permite
 * partidas reproduzíveis nos testes.
 */
public class Inimigo extends ElementoEspacial {

    public Inimigo(int x, int y) {
        super(x, y);
    }

    public void mover(Random random, Mapa mapa) {
        setPosicao(mapa.coordenadaAleatoria(random), mapa.coordenadaAleatoria(random));
    }

    @Override
    public char getSimbolo() {
        return '+';
    }

    @Override
    public String getDescricao() {
        return "Inimigo";
    }
}
