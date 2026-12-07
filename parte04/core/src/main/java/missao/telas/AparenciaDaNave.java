package missao.telas;

/**
 * Fase 7.5: decide a aparência da nave a partir do estado do jogo. Só
 * apresentação (nenhuma regra muda) e sem libGDX, para poder ser testada.
 *  - dano: 0 = intacta, 1 = arranhada, 2 = muito danificada;
 *  - chama: qual dos 3 quadros da animação mostrar.
 */
final class AparenciaDaNave {

    /** Quadros da chama por segundo. */
    static final float QUADROS_POR_SEGUNDO = 14f;
    static final int QUADROS_DA_CHAMA = 3;

    private AparenciaDaNave() {
    }

    /**
     * Nível de dano pelas vidas (faltas) restantes: sem perder nenhuma, intacta;
     * com uma só (ou nenhuma), muito danificada; no meio, arranhada.
     */
    static int nivelDeDano(int vidas, int vidasIniciais) {
        if (vidas >= vidasIniciais) {
            return 0;
        }
        return vidas <= 1 ? 2 : 1;
    }

    /** Quadro da chama para o tempo de animação acumulado (em segundos). */
    static int quadroDaChama(float tempo) {
        return ((int) (tempo * QUADROS_POR_SEGUNDO)) % QUADROS_DA_CHAMA;
    }
}
