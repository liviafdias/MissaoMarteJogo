package missao.aplicacao;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Random;

import missao.dominio.Asteroide;
import missao.dominio.Astronauta;
import missao.dominio.Cafe;
import missao.dominio.Dificuldade;
import missao.dominio.Direcao;
import missao.dominio.Disciplina;
import missao.dominio.Engenheiro;
import missao.dominio.GradeDoCurso;
import missao.dominio.Inimigo;
import missao.dominio.Mapa;
import missao.dominio.Missao;
import missao.dominio.Nave;
import missao.dominio.Passageiro;
import missao.dominio.Pendencia;
import missao.dominio.PrazoDeEntrega;
import missao.dominio.Procrastinacao;
import missao.dominio.Professor;
import missao.dominio.Semestre;

/**
 * Monta uma missão nova para um mapa e uma dificuldade.
 *
 * Além de sortear posições livres, garante que a missão seja vencível:
 * uma rota gulosa base -> passageiros -> base precisa caber nos pontos
 * disponíveis, com alguma folga.
 *
 * Fase 7: gerar(Semestre) monta um semestre da "Graduação em Marte" (mapa
 * toroidal, 6 disciplinas, pendências e inimigos) e só aceita o sorteio se
 * ele for possível: todos os livros alcançáveis e uma rota com a capacidade
 * da nave cabendo nos créditos e no combustível de um jogador "comum".
 */
public class GeradorDeMissao {

    private static final int MARGEM_DE_FOLGA = 5;
    private static final int MAX_TENTATIVAS_MISSAO = 200;
    private static final int MAX_TENTATIVAS_POSICAO = 500;

    /** Jogador "comum" usado na verificação do combustível: 2 movimentos por segundo... */
    static final double MOVIMENTOS_POR_SEGUNDO = 2.0;
    /** ...e 30% mais movimentos que a rota calculada (desvios e indecisão). */
    static final double FATOR_DE_DESVIO = 1.3;
    /** Inimigos começam a pelo menos esta distância do Campus. */
    private static final int DISTANCIA_MINIMA_INIMIGO = 3;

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

    /** Monta um semestre possível da "Graduação em Marte". */
    public Missao gerar(Semestre semestre) {
        Missao ultimaTentativa = null;
        for (int tentativa = 0; tentativa < MAX_TENTATIVAS_MISSAO; tentativa++) {
            Missao missao = montar(semestre);
            ultimaTentativa = missao;
            if (semestrePossivel(missao, semestre)) {
                return missao;
            }
        }
        return ultimaTentativa; // na prática não acontece (ver simulação na fase_07.1)
    }

    private Missao montar(Semestre semestre) {
        Mapa mapa = Mapa.toroidal(Semestre.TAMANHO_DO_MAPA);
        Missao missao = new Missao(mapa, new Nave("A-1", semestre.capacidade(), Semestre.FALTAS));
        for (String nome : GradeDoCurso.DISCIPLINAS) {
            int[] posicao = sortearPosicaoLivre(missao);
            missao.addPassageiro(new Disciplina(nome, semestre.valorDoLivro(), posicao[0], posicao[1]));
        }
        for (int i = 0; i < Semestre.PENDENCIAS; i++) {
            int[] posicao = sortearPosicaoLivre(missao);
            missao.addAsteroide(new Pendencia(posicao[0], posicao[1]));
        }
        for (int i = 0; i < semestre.cafes(); i++) {
            int[] posicao = sortearPosicaoLivre(missao);
            missao.addCafe(new Cafe(posicao[0], posicao[1]));
        }
        for (int i = 0; i < semestre.inimigos(); i++) {
            int[] posicao;
            do {
                posicao = sortearPosicaoLivre(missao);
            } while (mapa.distancia(posicao[0], posicao[1], Mapa.BASE_X, Mapa.BASE_Y) < DISTANCIA_MINIMA_INIMIGO);
            // os primeiros são "Prazo de entrega" (perseguem a nave); os demais, "Procrastinação" (vagueia)
            missao.addInimigo(i < semestre.perseguidores()
                    ? new PrazoDeEntrega(posicao[0], posicao[1])
                    : new Procrastinacao(posicao[0], posicao[1])); // anda 1 casa por turno: dá para desviar
        }
        missao.setMeteorosPorTurno(semestre.meteoros());
        return missao;
    }

    /**
     * Simula uma rota gulosa respeitando a capacidade: do Campus ao livro mais
     * próximo (contornando as pendências e usando as bordas), até encher a
     * nave, e de volta ao Campus. Os créditos não podem acabar no caminho e a
     * rota inteira precisa caber no combustível. Inimigos são ignorados aqui:
     * eles se movem, e a folga do combustível cobre os desvios.
     */
    boolean semestrePossivel(Missao missao, Semestre semestre) {
        List<Passageiro> restantes = new ArrayList<>(missao.getPassageiros());
        int[] posicao = { Mapa.BASE_X, Mapa.BASE_Y };
        int creditos = Semestre.CREDITOS_INICIAIS;
        int movimentosTotais = 0;
        while (!restantes.isEmpty()) {
            int viagem = 0;
            int valorDaViagem = 0;
            for (int i = 0; i < semestre.capacidade() && !restantes.isEmpty(); i++) {
                int[][] distancias = distanciasAPartirDe(missao, posicao[0], posicao[1]);
                Passageiro alvo = null;
                int menor = Integer.MAX_VALUE;
                for (Passageiro p : restantes) {
                    int d = distancias[indice(missao, p.getX())][indice(missao, p.getY())];
                    if (d < menor) {
                        menor = d;
                        alvo = p;
                    }
                }
                if (alvo == null || menor == Integer.MAX_VALUE) {
                    return false; // livro cercado por pendências
                }
                viagem += menor;
                valorDaViagem += alvo.getPontuacao();
                posicao = new int[] { alvo.getX(), alvo.getY() };
                restantes.remove(alvo);
            }
            int volta = distanciasAPartirDe(missao, posicao[0], posicao[1])
                    [indice(missao, Mapa.BASE_X)][indice(missao, Mapa.BASE_Y)];
            if (volta == Integer.MAX_VALUE) {
                return false;
            }
            viagem += volta;
            posicao = new int[] { Mapa.BASE_X, Mapa.BASE_Y };
            creditos -= viagem;
            if (creditos < MARGEM_DE_FOLGA) {
                return false; // os créditos acabariam antes de entregar
            }
            creditos += valorDaViagem;
            movimentosTotais += viagem;
        }
        double segundosDeUmJogadorComum = movimentosTotais * FATOR_DE_DESVIO / MOVIMENTOS_POR_SEGUNDO;
        return segundosDeUmJogadorComum <= semestre.combustivelSegundos();
    }

    private static int indice(Missao missao, int coordenada) {
        return coordenada - missao.getMapa().getMin();
    }

    /** Busca em largura: menor número de movimentos até cada casa, desviando das pendências. */
    private static int[][] distanciasAPartirDe(Missao missao, int x0, int y0) {
        Mapa mapa = missao.getMapa();
        int lado = mapa.getMax() - mapa.getMin() + 1;
        int[][] dist = new int[lado][lado];
        for (int[] linha : dist) {
            Arrays.fill(linha, Integer.MAX_VALUE);
        }
        Deque<int[]> fila = new ArrayDeque<>();
        dist[indice(missao, x0)][indice(missao, y0)] = 0;
        fila.add(new int[] { x0, y0 });
        while (!fila.isEmpty()) {
            int[] atual = fila.poll();
            int d = dist[indice(missao, atual[0])][indice(missao, atual[1])];
            for (Direcao direcao : Direcao.values()) {
                int x = atual[0] + direcao.getDeltaX();
                int y = atual[1] + direcao.getDeltaY();
                if (!mapa.contem(x, y)) {
                    if (!mapa.ehToroidal()) {
                        continue;
                    }
                    x = mapa.ajustar(x);
                    y = mapa.ajustar(y);
                }
                if (dist[indice(missao, x)][indice(missao, y)] != Integer.MAX_VALUE || temPendencia(missao, x, y)) {
                    continue;
                }
                dist[indice(missao, x)][indice(missao, y)] = d + 1;
                fila.add(new int[] { x, y });
            }
        }
        return dist;
    }

    private static boolean temPendencia(Missao missao, int x, int y) {
        for (Asteroide a : missao.getAsteroides()) {
            if (a.estaEm(x, y)) {
                return true;
            }
        }
        return false;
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
