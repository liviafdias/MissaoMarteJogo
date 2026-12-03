package missao.apoio;

import java.util.Random;

/**
 * Random previsível: devolve os valores informados, em ordem e em ciclo.
 * Permite decidir no teste para onde um inimigo vai se mover.
 */
public class RandomRoteirizado extends Random {

    private static final long serialVersionUID = 1L;

    private final int[] valores;
    private int indice;

    public RandomRoteirizado(int... valores) {
        this.valores = valores;
    }

    @Override
    public int nextInt(int limite) {
        int valor = valores[indice % valores.length];
        indice++;
        return Math.floorMod(valor, limite);
    }
}
