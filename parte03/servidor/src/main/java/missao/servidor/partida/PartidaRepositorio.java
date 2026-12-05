package missao.servidor.partida;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import missao.servidor.jogador.Jogador;

public interface PartidaRepositorio extends JpaRepository<PartidaRegistrada, Long> {

    /** Histórico: as 50 partidas mais recentes de UM jogador. */
    List<PartidaRegistrada> findTop50ByJogadorOrderByRegistradaEmDescIdDesc(Jogador jogador);

    /** Maior pontuação de cada jogador, considerando só vitórias com pontuação positiva. */
    @Query("select p.jogador.nome, max(p.pontuacao) from PartidaRegistrada p "
            + "where p.vitoria = true and p.pontuacao > 0 group by p.jogador.id, p.jogador.nome")
    List<Object[]> melhorPontuacaoPorJogador();
}
