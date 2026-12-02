package missao.aplicacao.ranking;

import java.util.List;

/**
 * Onde o ranking é guardado. A regra do Top 5 não sabe se é um arquivo,
 * a memória (nos testes) ou um servidor (Sprint 3).
 */
public interface RepositorioRanking {

    List<EntradaRanking> carregar();

    void salvar(List<EntradaRanking> entradas);

    void apagar();
}
