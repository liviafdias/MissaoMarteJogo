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
    private final List<Cafe> cafes = new ArrayList<>();
    private int totalDePassageiros;
    private int entregues;
    /** Fase 7.6: Semana de provas. */
    private static final int ALCANCE_DOS_METEOROS = 3;
    private int meteorosPorTurno;
    private final List<int[]> avisosDeMeteoro = new ArrayList<>();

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

    public List<Cafe> getCafes() {
        return Collections.unmodifiableList(cafes);
    }

    public void addCafe(Cafe cafe) {
        cafes.add(cafe);
    }

    /**
     * Café na casa da nave: a nave toma (o café some) e recupera uma falta,
     * se tiver perdido alguma. Devolve true se havia café na casa.
     */
    public boolean tomarCafeNaPosicao() {
        Iterator<Cafe> it = cafes.iterator();
        while (it.hasNext()) {
            if (it.next().estaEm(nave.getX(), nave.getY())) {
                it.remove();
                nave.recuperarVida();
                return true;
            }
        }
        return false;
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
        elementos.addAll(cafes);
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
        return elementoQueColidiu() != null;
    }

    /** Com o que a nave colidiu neste turno (pendência ou inimigo), ou null. Inimigos têm prioridade. */
    public ElementoEspacial elementoQueColidiu() {
        for (Inimigo i : inimigos) {
            if (i.colideCom(nave)) {
                return i;
            }
        }
        for (Asteroide a : asteroides) {
            if (a.colideCom(nave)) {
                return a;
            }
        }
        return null;
    }

    /**
     * Move todos os inimigos. Cada um decide como agir (moverNa): o comum
     * sorteia uma casa (moverAoAcaso); o PrazoDeEntrega se aproxima da nave.
     * Cair sobre a nave é permitido: isso é uma colisão.
     */
    public void moverInimigos(Random random) {
        for (Inimigo inimigo : inimigos) {
            inimigo.moverNa(this, random);
        }
    }

    /**
     * Movimento sorteado. O sorteio é refeito enquanto cair sobre a base, um
     * passageiro, um asteroide ou outro inimigo; cada tentativa parte da casa
     * original. Sem casa livre, o inimigo fica onde estava.
     */
    void moverAoAcaso(Inimigo inimigo, Random random) {
        int origemX = inimigo.getX();
        int origemY = inimigo.getY();
        int tentativas = 0;
        do {
            inimigo.setPosicao(origemX, origemY);
            inimigo.mover(random, mapa);
            tentativas++;
        } while (posicaoBloqueadaParaInimigo(inimigo) && tentativas < TENTATIVAS_MOVIMENTO_INIMIGO);
        if (posicaoBloqueadaParaInimigo(inimigo)) {
            inimigo.setPosicao(origemX, origemY);
        }
    }

    /**
     * Fase 7.6: dá um passo pelo caminho mais curto (busca em largura) até a
     * nave, sem atravessar casas bloqueadas para inimigos. Devolve false se
     * não houver caminho (o inimigo não se move).
     */
    boolean aproximarDaNave(Inimigo inimigo) {
        int lado = mapa.getMax() - mapa.getMin() + 1;
        int deslocamento = -mapa.getMin();
        int[][] anterior = new int[lado * lado][];
        boolean[] visitado = new boolean[lado * lado];
        java.util.ArrayDeque<int[]> fila = new java.util.ArrayDeque<>();
        int inicioX = inimigo.getX();
        int inicioY = inimigo.getY();
        visitado[(inicioX + deslocamento) * lado + inicioY + deslocamento] = true;
        fila.add(new int[] { inicioX, inicioY });
        int[] destino = null;
        while (!fila.isEmpty() && destino == null) {
            int[] atual = fila.poll();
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
                int indice = (x + deslocamento) * lado + y + deslocamento;
                if (visitado[indice]) {
                    continue;
                }
                boolean ehANave = nave.estaEm(x, y) && !mapa.ehBase(x, y); // no Campus a nave está segura
                if (!ehANave && casaBloqueadaParaInimigo(x, y, inimigo)) {
                    continue;
                }
                visitado[indice] = true;
                anterior[indice] = atual;
                if (ehANave) {
                    destino = new int[] { x, y };
                    break;
                }
                fila.add(new int[] { x, y });
            }
        }
        if (destino == null) {
            return false;
        }
        int[] passo = destino;
        int[] antes = anterior[(passo[0] + deslocamento) * lado + passo[1] + deslocamento];
        while (antes[0] != inicioX || antes[1] != inicioY) {
            passo = antes;
            antes = anterior[(passo[0] + deslocamento) * lado + passo[1] + deslocamento];
        }
        inimigo.setPosicao(passo[0], passo[1]);
        return true;
    }

    /** Fase 7.6: leva o inimigo para uma casa livre a pelo menos `distancia` da nave. */
    void realocarLongeDaNave(Inimigo inimigo, Random random, int distancia) {
        for (int tentativa = 0; tentativa < 200; tentativa++) {
            int x = mapa.getMin() + random.nextInt(mapa.getMax() - mapa.getMin() + 1);
            int y = mapa.getMin() + random.nextInt(mapa.getMax() - mapa.getMin() + 1);
            if (mapa.distancia(x, y, nave.getX(), nave.getY()) >= distancia
                    && !casaBloqueadaParaInimigo(x, y, inimigo) && !nave.estaEm(x, y)) {
                inimigo.setPosicao(x, y);
                return;
            }
        }
    }

    /** Fase 7.6: depois de uma colisão, cada inimigo que pegou a nave reage (ex.: o Prazo de entrega recua). */
    public void aposColisao(Random random) {
        for (Inimigo inimigo : inimigos) {
            if (inimigo.colideCom(nave)) {
                inimigo.aposColidir(this, random);
            }
        }
    }

    private boolean casaBloqueadaParaInimigo(int x, int y, Inimigo quem) {
        if (mapa.ehBase(x, y)) {
            return true;
        }
        for (ElementoEspacial elemento : getElementos()) {
            if (elemento != quem && elemento != nave && elemento.estaEm(x, y)) {
                return true;
            }
        }
        return false;
    }

    // ---- Fase 7.6: Semana de provas (chuva de meteoros) ----

    /** Casas avisadas neste turno: serão atingidas ao fim do próximo turno. */
    public List<int[]> getAvisosDeMeteoro() {
        return java.util.Collections.unmodifiableList(avisosDeMeteoro);
    }

    public void setMeteorosPorTurno(int quantidade) {
        this.meteorosPorTurno = quantidade;
    }

    public int getMeteorosPorTurno() {
        return meteorosPorTurno;
    }

    /**
     * Atinge as casas avisadas no turno anterior e apaga os avisos.
     * Devolve true se a nave estava numa delas.
     */
    public boolean resolverMeteoros() {
        boolean atingiu = false;
        for (int[] casa : avisosDeMeteoro) {
            if (nave.estaEm(casa[0], casa[1])) {
                atingiu = true;
            }
        }
        avisosDeMeteoro.clear();
        return atingiu;
    }

    /**
     * Sorteia as casas que serão atingidas no próximo turno: perto da nave
     * (até 3 casas), livres, nunca a casa onde a nave está nem o Campus.
     * Assim, parar para pegar um livro é sempre seguro.
     */
    public void anunciarMeteoros(Random random) {
        avisosDeMeteoro.clear();
        List<int[]> candidatas = new ArrayList<>();
        for (int x = mapa.getMin(); x <= mapa.getMax(); x++) {
            for (int y = mapa.getMin(); y <= mapa.getMax(); y++) {
                int distancia = mapa.distancia(x, y, nave.getX(), nave.getY());
                if (distancia >= 1 && distancia <= ALCANCE_DOS_METEOROS && !posicaoOcupada(x, y)) {
                    candidatas.add(new int[] { x, y });
                }
            }
        }
        for (int i = 0; i < meteorosPorTurno && !candidatas.isEmpty(); i++) {
            avisosDeMeteoro.add(candidatas.remove(random.nextInt(candidatas.size())));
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
