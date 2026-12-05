package missao.servidor.jogador;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/** O Spring Data gera a implementação a partir dos nomes dos métodos. */
public interface JogadorRepositorio extends JpaRepository<Jogador, Long> {

    Optional<Jogador> findByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCase(String nome);
}
