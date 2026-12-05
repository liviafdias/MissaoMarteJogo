package missao.servidor.jogador;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Entidade persistida. Nunca é devolvida diretamente pela API (ver JogadorResposta). */
@Entity
@Table(name = "jogador")
public class Jogador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String nome;

    /** Hash BCrypt da senha (a senha em si nunca é guardada). */
    @Column(nullable = false, length = 100)
    private String hashDaSenha;

    @Column(nullable = false)
    private Instant criadoEm;

    protected Jogador() {
        // exigido pelo JPA
    }

    public Jogador(String nome, String hashDaSenha, Instant criadoEm) {
        this.nome = nome;
        this.hashDaSenha = hashDaSenha;
        this.criadoEm = criadoEm;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getHashDaSenha() {
        return hashDaSenha;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
