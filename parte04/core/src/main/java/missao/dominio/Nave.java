package missao.dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Nave extends ElementoEspacial {

    private final String id;
    private final int capacidade;
    private final List<Passageiro> passageiros = new ArrayList<>();
    private int vidas;
    /** As vidas do começo também são o máximo (o café não passa disso). */
    private final int vidasMaximas;

    /** A nave sempre parte da plataforma de pouso. */
    public Nave(String id, int capacidade, int vidas) {
        super(Mapa.BASE_X, Mapa.BASE_Y);
        this.id = id;
        this.capacidade = capacidade;
        this.vidas = vidas;
        this.vidasMaximas = vidas;
    }

    public String getId() {
        return id;
    }

    public int getCapacidade() {
        return capacidade;
    }

    public int getVidas() {
        return vidas;
    }

    /** Lista somente leitura: ninguém de fora embarca passageiros por conta própria. */
    public List<Passageiro> getPassageiros() {
        return Collections.unmodifiableList(passageiros);
    }

    public int getQuantidadeEmbarcada() {
        return passageiros.size();
    }

    public boolean estaCheia() {
        return passageiros.size() >= capacidade;
    }

    /**
     * Move a nave respeitando os limites do mapa.
     * Retorna false quando o movimento sairia da área jogável.
     * No mapa toroidal, sair por uma borda leva à borda oposta (e o movimento acontece).
     */
    public boolean mover(Direcao direcao, Mapa mapa) {
        int novoX = getX() + direcao.getDeltaX();
        int novoY = getY() + direcao.getDeltaY();
        if (!mapa.contem(novoX, novoY)) {
            if (!mapa.ehToroidal()) {
                return false;
            }
            novoX = mapa.ajustar(novoX);
            novoY = mapa.ajustar(novoY);
        }
        setPosicao(novoX, novoY);
        return true;
    }

    /** Esvazia a nave e devolve quem estava a bordo (desembarque no Campus). */
    public List<Passageiro> desembarcarTodos() {
        List<Passageiro> desembarcados = new ArrayList<>(passageiros);
        passageiros.clear();
        return desembarcados;
    }

    public boolean embarcar(Passageiro passageiro) {
        if (estaCheia()) {
            return false;
        }
        passageiros.add(passageiro);
        return true;
    }

    public void perderVida() {
        if (vidas > 0) {
            vidas--;
        }
    }

    /** Café: recupera uma vida (falta), sem passar do máximo. Devolve true se recuperou. */
    public boolean recuperarVida() {
        if (vidas >= vidasMaximas) {
            return false;
        }
        vidas++;
        return true;
    }

    public int getVidasMaximas() {
        return vidasMaximas;
    }

    public boolean semVidas() {
        return vidas <= 0;
    }

    @Override
    public char getSimbolo() {
        return '^';
    }

    @Override
    public String getDescricao() {
        return "Nave";
    }
}
