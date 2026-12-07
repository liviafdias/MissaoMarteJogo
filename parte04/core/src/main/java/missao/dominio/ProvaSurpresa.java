package missao.dominio;

import java.util.Random;

/**
 * Inimigo dos semestres da "Graduação em Marte" (fase 7): anda UMA casa por
 * turno, numa direção sorteada (atravessando a borda no mapa toroidal).
 *
 * Diferente do Inimigo original, que salta para qualquer casa do mapa, a prova
 * surpresa se aproxima aos poucos: o jogador vê e pode desviar. Assim a
 * dificuldade dos semestres vem da habilidade, não da sorte. A Missao trata
 * os dois do mesmo jeito (polimorfismo): só o jeito de se mover muda.
 */
public class ProvaSurpresa extends Inimigo {

    public ProvaSurpresa(int x, int y) {
        super(x, y);
    }

    @Override
    public void mover(Random random, Mapa mapa) {
        Direcao[] direcoes = Direcao.values();
        Direcao direcao = direcoes[random.nextInt(direcoes.length)];
        int x = getX() + direcao.getDeltaX();
        int y = getY() + direcao.getDeltaY();
        if (!mapa.contem(x, y)) {
            if (!mapa.ehToroidal()) {
                return; // na borda de um mapa comum, fica parada neste turno
            }
            x = mapa.ajustar(x);
            y = mapa.ajustar(y);
        }
        setPosicao(x, y);
    }

    @Override
    public String getDescricao() {
        return "Prova surpresa";
    }
}
