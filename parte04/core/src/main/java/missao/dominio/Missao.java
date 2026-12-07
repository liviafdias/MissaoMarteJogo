package missao.dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Agrega o estado do cenário e concentra as regras que dependem de mais de
 * um elemento: ocupação de casas, colisão, embarque e condição de vitória.
 */
public class Missao {

    private static final int TENTATIVAS_MOVIMENTO_INIMIGO = 20;

    private final Mapa mapa;
    private final Nave nave;
    private final List<Passageiro> passageiros = new ArrayList<>();
    private final List<Asteroide> asteroides = new ArrayList<>();
    private final List<Inimigo> inimigos = new ArrayList<>();
    private int totalDePassageiros;
    private int entregues;

    public Missao(Mapa mapa, Nave nave) {
        this.mapa = mapa;
        this.nave = nave;
    }

    public Mapa getMapa() {
        return mapa;
    }

    public Nave getNave() {
        return nave;
    }

    /** Passageiros que ainda estão no mapa (somente leitura). */
    public List<Passageiro> getPassageiros() {
        return Collections.unmodifiableList(passageiros);
    }

    public List<Asteroide> getAsteroides() {
        return Collections.unmodifiableList(asteroides);
    }

    public List<Inimigo> getInimigos() {
        return Collections.unmodifiableList(inimigos);
    }

    public int getTotalDePassageiros() {
        return totalDePassageiros;
    }

    /** Passageiros já desembarcados na base (Campus). */
    public int getEntregues() {
        return entregues;
    }

    /**
     * Desembarca na base todos os passageiros a bordo (fase 7). Só acontece com
     * a nave na base; devolve quem desembarcou (lista vazia se ninguém).
     */
    public List<Passageiro> desembarcarNaBase() {
        if (!mapa.ehBase(nave.getX(), nave.getY())) {
            return List.of();
        }
        List<Passageiro> desembarcados = nave.desembarcarTodos();
        entregues += desembarcados.size();
        return desembarcados;
    }

    public void addPassageiro(Passageiro p) {
        passageiros.add(p);
        totalDePassageiros++;
    }

    public void addAsteroide(Asteroide a) {
        asteroides.add(a);
    }

    public void addInimigo(Inimigo i) {
        inimigos.add(i);
    }

    /** Todos os elementos, na ordem de prioridade do desenho. */
    public List<ElementoEspacial> getElementos() {
        List<ElementoEspacial> elementos = new ArrayList<>();
        elementos.add(nave);
        elementos.addAll(passageiros);
        elementos.addAll(asteroides);
        elementos.addAll(inimigos);
        return elementos;
    }

    /** Elemento visível em uma casa (ou null), respeitando a prioridade do desenho. */
    public ElementoEspacial elementoEm(int x, int y) {
        for (ElementoEspacial elemento : getElementos()) {
            if (elemento.estaEm(x, y)) {
                return elemento;
            }
        }
        return null;
    }

    /** Soma dos pontos que ainda podem ser ganhos com embarques. */
    public int pontuacaoDisponivel() {
        int total = 0;
        for (Passageiro p : passageiros) {
            total += p.getPontuacao();
        }
        return total;
    }

    /**
     * Uma casa está ocupada se for a base (reservada para a nave) ou se
     * houver algum elemento nela.
     */
    public boolean posicaoOcupada(int x, int y) {
        return mapa.ehBase(x, y) || elementoEm(x, y) != null;
    }

    public boolean verificaColisao() {
        for (Asteroide a : asteroides) {
            if (a.colideCom(nave)) {
                return true;
            }
        }
        for (Inimigo i : inimigos) {
            if (i.colideCom(nave)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Move todos os inimigos. O sorteio é refeito enquanto cair sobre a base,
     * um passageiro, um asteroide ou outro inimigo. Cair sobre a nave é
     * permitido: isso é uma colisão.
     */
    public void moverInimigos(Random random) {
        for (Inimigo inimigo : inimigos) {
            int origemX = inimigo.getX();
            int origemY = inimigo.getY();
            int tentativas = 0;
            do {
                // cada tentativa parte da casa original (importa para quem anda uma casa por vez)
                inimigo.setPosicao(origemX, origemY);
                inimigo.mover(random, mapa);
                tentativas++;
            } while (posicaoBloqueadaParaInimigo(inimigo) && tentativas < TENTATIVAS_MOVIMENTO_INIMIGO);
            if (posicaoBloqueadaParaInimigo(inimigo)) {
                inimigo.setPosicao(origemX, origemY); // sem casa livre: fica onde estava neste turno
            }
        }
    }

    private boolean posicaoBloqueadaParaInimigo(Inimigo inimigo) {
        int x = inimigo.getX();
        int y = inimigo.getY();
        if (mapa.ehBase(x, y)) {
            return true;
        }
        for (ElementoEspacial elemento : getElementos()) {
            if (elemento != inimigo && elemento != nave && elemento.estaEm(x, y)) {
                return true;
            }
        }
        return false;
    }

    public Passageiro passageiroNaPosicaoDaNave() {
        for (Passageiro p : passageiros) {
            if (p.estaEm(nave.getX(), nave.getY())) {
                return p;
            }
        }
        return null;
    }

    /**
     * Tenta embarcar o passageiro da casa atual.
     * Devolve o passageiro embarcado ou null quando não houve embarque.
     */
    public Passageiro embarcarPassageiroNaPosicao() {
        Iterator<Passageiro> it = passageiros.iterator();
        while (it.hasNext()) {
            Passageiro p = it.next();
            if (p.estaEm(nave.getX(), nave.getY())) {
                if (nave.embarcar(p)) {
                    it.remove();
                    return p;
                }
                return null;
            }
        }
        return null;
    }

    public boolean todosEmbarcados() {
        return passageiros.isEmpty();
    }

    /** Vitória: todos os passageiros a bordo e a nave de volta à plataforma. */
    public boolean concluida() {
        return todosEmbarcados() && mapa.ehBase(nave.getX(), nave.getY());
    }
}
