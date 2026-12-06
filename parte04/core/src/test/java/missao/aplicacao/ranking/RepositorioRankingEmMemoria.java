package missao.aplicacao.ranking;

import java.util.ArrayList;
import java.util.List;

/** Implementação de teste: guarda o ranking em uma lista, sem tocar no disco. */
public class RepositorioRankingEmMemoria implements RepositorioRanking {

    private List<EntradaRanking> salvas = new ArrayList<>();
    private int vezesQueSalvou;

    public RepositorioRankingEmMemoria(EntradaRanking... iniciais) {
        salvas.addAll(List.of(iniciais));
    }

    @Override
    public List<EntradaRanking> carregar() {
        return new ArrayList<>(salvas);
    }

    @Override
    public void salvar(List<EntradaRanking> entradas) {
        salvas = new ArrayList<>(entradas);
        vezesQueSalvou++;
    }

    @Override
    public void apagar() {
        salvas.clear();
    }

    public List<EntradaRanking> getSalvas() {
        return salvas;
    }

    public int getVezesQueSalvou() {
        return vezesQueSalvou;
    }
}
