package missao.servidor.autenticacao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SessaoRepositorio extends JpaRepository<Sessao, Long> {

    Optional<Sessao> findByHashDoToken(String hashDoToken);
}
