package missao.dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Nave extends ElementoEspacial {

    private final String id;
    private final int capacidade;
    private final List<Passageiro> passageiros = new ArrayList<>();
    private int vidas;

    /** A nave sempre parte da plataforma de pouso. */
    public Nave(String id, int capacidade, int vidas) {
        super(Mapa.BASE_X, Mapa.BASE_Y);
        this.id = id;
        this.capacidade = capacidade;
        this.vidas = vidas;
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
     */
    public boolean mover(Direcao direcao, Mapa mapa) {
        int novoX = getX() + direcao.getDeltaX();
        int novoY = getY() + direcao.getDeltaY();
        if (!mapa.contem(novoX, novoY)) {
            return false;
        }
        setPosicao(novoX, novoY);
        return true;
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
