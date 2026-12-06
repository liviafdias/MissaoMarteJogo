package missao.aplicacao;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import missao.dominio.Asteroide;
import missao.dominio.Astronauta;
import missao.dominio.Dificuldade;
import missao.dominio.Engenheiro;
import missao.dominio.Inimigo;
import missao.dominio.Mapa;
import missao.dominio.Missao;
import missao.dominio.Nave;
import missao.dominio.Passageiro;
import missao.dominio.Professor;

/**
 * Monta uma missão nova para um mapa e uma dificuldade.
 *
 * Além de sortear posições livres, garante que a missão seja vencível:
 * uma rota gulosa base -> passageiros -> base precisa caber nos pontos
 * disponíveis, com alguma folga.
 */
public class GeradorDeMissao {

    private static final int MARGEM_DE_FOLGA = 5;
    private static final int MAX_TENTATIVAS_MISSAO = 200;
    private static final int MAX_TENTATIVAS_POSICAO = 500;

    private final Random random;

    public GeradorDeMissao(Random random) {
        this.random = random;
    }

    public Missao gerar(Mapa mapa, Dificuldade dificuldade) {
        if (dificuldade.casasNecessarias() > mapa.totalDeCasas()) {
            throw new IllegalArgumentException(
                    "Mapa pequeno demais para a dificuldade " + dificuldade + ". Aumente o tamanho do mapa.");
        }

        Missao ultimaTentativa = null;
        for (int tentativa = 0; tentativa < MAX_TENTATIVAS_MISSAO; tentativa++) {
            Missao missao = montar(mapa, dificuldade);
            ultimaTentativa = missao;
            if (ehVencivel(missao, dificuldade)) {
                return missao;
            }
        }
        // Mapas muito grandes podem não gerar rota curta o bastante:
        // devolve a última montagem em vez de travar o jogo.
        return ultimaTentativa;
    }

    private Missao montar(Mapa mapa, Dificuldade dificuldade) {
        Nave nave = new Nave("A-1", dificuldade.getQuantidadePassageiros(), dificuldade.getVidas());
        Missao missao = new Missao(mapa, nave);

        for (int i = 0; i < dificuldade.getQuantidadePassageiros(); i++) {
            int[] posicao = sortearPosicaoLivre(missao);
            missao.addPassageiro(criarPassageiro(i, posicao[0], posicao[1]));
        }
        for (int i = 0; i < dificuldade.getQuantidadeAsteroides(); i++) {
            int[] posicao = sortearPosicaoLivre(missao);
            missao.addAsteroide(new Asteroide(posicao[0], posicao[1]));
        }
        for (int i = 0; i < dificuldade.getQuantidadeInimigos(); i++) {
            int[] posicao = sortearPosicaoLivre(missao);
            missao.addInimigo(new Inimigo(posicao[0], posicao[1]));
        }
        return missao;
    }

    /** Alterna Professor, Engenheiro e Astronauta. */
    private Passageiro criarPassageiro(int indice, int x, int y) {
        int numero = indice + 1;
        switch (indice % 3) {
            case 0:
                return new Professor("Professor " + numero, x, y);
            case 1:
                return new Engenheiro("Engenheiro " + numero, x, y);
            default:
                return new Astronauta("Astronauta " + numero, x, y);
        }
    }

    private int[] sortearPosicaoLivre(Missao missao) {
        Mapa mapa = missao.getMapa();
        for (int tentativa = 0; tentativa < MAX_TENTATIVAS_POSICAO; tentativa++) {
            int x = mapa.coordenadaAleatoria(random);
            int y = mapa.coordenadaAleatoria(random);
            if (!missao.posicaoOcupada(x, y)) {
                return new int[] { x, y };
            }
        }
        throw new IllegalStateException("Não foi possível posicionar todos os elementos no mapa.");
    }

    /** Orçamento = pontos iniciais + pontos ganhos nos embarques. */
    private boolean ehVencivel(Missao missao, Dificuldade dificuldade) {
        int orcamento = dificuldade.getPontosIniciais() + missao.pontuacaoDisponivel();
        return custoDaRotaGulosa(missao) + MARGEM_DE_FOLGA <= orcamento;
    }

    /** Rota do vizinho mais próximo: base -> passageiros -> base. */
    private int custoDaRotaGulosa(Missao missao) {
        List<Passageiro> restantes = new ArrayList<>(missao.getPassageiros());
        int x = Mapa.BASE_X;
        int y = Mapa.BASE_Y;
        int custo = 0;

        while (!restantes.isEmpty()) {
            Passageiro maisProximo = null;
            int menorDistancia = Integer.MAX_VALUE;
            for (Passageiro p : restantes) {
                int distancia = p.distanciaAte(x, y);
                if (distancia < menorDistancia) {
                    menorDistancia = distancia;
                    maisProximo = p;
                }
            }
            custo += menorDistancia;
            x = maisProximo.getX();
            y = maisProximo.getY();
            restantes.remove(maisProximo);
        }
        return custo + Math.abs(x - Mapa.BASE_X) + Math.abs(y - Mapa.BASE_Y);
    }
}
