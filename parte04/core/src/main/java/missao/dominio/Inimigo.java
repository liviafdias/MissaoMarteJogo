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

    /**
     * Fase 7.6: como este inimigo age no turno. O padrão é o movimento sorteado
     * (mover), com a Missao refazendo o sorteio se cair numa casa bloqueada.
     * Subclasses podem agir de outro jeito (ex.: PrazoDeEntrega).
     */
    public void moverNa(Missao missao, Random random) {
        missao.moverAoAcaso(this, random);
    }

    /** Fase 7.6: o que acontece depois de colidir com a nave. Por padrão, nada. */
    public void aposColidir(Missao missao, Random random) {
        // nada: o inimigo comum segue seu caminho no próximo turno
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
