package missao.servidor.autenticacao;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import missao.servidor.jogador.Jogador;

/**
 * Sessão aberta por um login. Guarda o HASH do token, não o token:
 * quem tiver acesso ao banco não consegue usar os tokens.
 */
@Entity
@Table(name = "sessao")
public class Sessao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String hashDoToken;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "jogador_id")
    private Jogador jogador;

    @Column(nullable = false)
    private Instant expiraEm;

    protected Sessao() {
        // exigido pelo JPA
    }

    public Sessao(String hashDoToken, Jogador jogador, Instant expiraEm) {
        this.hashDoToken = hashDoToken;
        this.jogador = jogador;
        this.expiraEm = expiraEm;
    }

    public Long getId() {
        return id;
    }

    public String getHashDoToken() {
        return hashDoToken;
    }

    public Jogador getJogador() {
        return jogador;
    }

    public Instant getExpiraEm() {
        return expiraEm;
    }

    public void setExpiraEm(Instant expiraEm) {
        this.expiraEm = expiraEm;
    }

    public boolean expirou(Instant agora) {
        return !agora.isBefore(expiraEm);
    }
}
