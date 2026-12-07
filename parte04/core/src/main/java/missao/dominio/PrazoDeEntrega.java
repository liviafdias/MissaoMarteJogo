package missao.dominio;

import java.util.Random;

/**
 * "Prazo de entrega" (Graduação em Marte): o relógio que persegue a nave.
 * É lento, mas nunca desiste; depois de alcançar a nave, recua, como um
 * prazo que foi prorrogado.
 *
 * A cada 3 turnos dá um passo pelo caminho mais curto até a nave, contornando
 * pendências, livros, café, o Campus e outros inimigos, e usando as bordas no mapa
 * toroidal. Sem caminho, vagueia como a procrastinação. Depois de pegar a
 * nave, é "repelido" para longe, para não tirar faltas em sequência.
 *
 * Só o jeito de agir muda (polimorfismo): a Missao chama moverNa e aposColidir
 * em qualquer Inimigo, sem perguntar o tipo.
 */
public class PrazoDeEntrega extends Procrastinacao {

    /** Anda um passo a cada 3 turnos: a nave é 3 vezes mais rápida e consegue fugir. */
    static final int TURNOS_POR_PASSO = 3;
    /** Distância mínima da nave para onde é repelido depois de pegá-la. */
    static final int DISTANCIA_AO_SER_REPELIDO = 4;

    private int turno;

    public PrazoDeEntrega(int x, int y) {
        super(x, y);
    }

    @Override
    public void moverNa(Missao missao, Random random) {
        turno++;
        if (turno % TURNOS_POR_PASSO != 0) {
            return; // descansa neste turno
        }
        if (!missao.aproximarDaNave(this)) {
            super.moverNa(missao, random);
        }
    }

    @Override
    public void aposColidir(Missao missao, Random random) {
        missao.realocarLongeDaNave(this, random, DISTANCIA_AO_SER_REPELIDO);
        turno = 0;
    }

    @Override
    public char getSimbolo() {
        return 'R';
    }

    @Override
    public String getDescricao() {
        return "Prazo de entrega (persegue)";
    }
}
