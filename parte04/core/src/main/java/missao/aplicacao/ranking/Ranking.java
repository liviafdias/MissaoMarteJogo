package missao.aplicacao.ranking;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Regra do ranking: guarda as maiores pontuações, ordenadas, até o limite do Top. */
public class Ranking {

    public static final int TAMANHO = 5;

    private static final Comparator<EntradaRanking> POR_PONTUACAO_DESC =
            Comparator.comparingInt(EntradaRanking::pontuacao).reversed();

    private final RepositorioRanking repositorio;
    private final List<EntradaRanking> entradas;

    public Ranking(RepositorioRanking repositorio) {
        this.repositorio = repositorio;
        this.entradas = new ArrayList<>(repositorio.carregar());
        ordenarELimitar();
    }

    public boolean vazio() {
        return entradas.isEmpty();
    }

    public List<EntradaRanking> getEntradas() {
        return Collections.unmodifiableList(entradas);
    }

    /** Melhor entrada atual (o recorde a ser batido). */
    public Optional<EntradaRanking> melhor() {
        return entradas.isEmpty() ? Optional.empty() : Optional.of(entradas.get(0));
    }

    public boolean entraNoTop(int pontuacao) {
        if (pontuacao <= 0) {
            return false;
        }
        if (entradas.size() < TAMANHO) {
            return true;
        }
        return pontuacao > entradas.get(entradas.size() - 1).pontuacao();
    }

    /** Registra e persiste. Retorna true se a partida entrou no Top. */
    public boolean registrar(EntradaRanking entrada) {
        if (!entraNoTop(entrada.pontuacao())) {
            return false;
        }
        entradas.add(entrada);
        ordenarELimitar();
        repositorio.salvar(entradas);
        return true;
    }

    public void apagar() {
        repositorio.apagar();
        entradas.clear();
    }

    private void ordenarELimitar() {
        entradas.sort(POR_PONTUACAO_DESC);
        while (entradas.size() > TAMANHO) {
            entradas.remove(entradas.size() - 1);
        }
    }
}
