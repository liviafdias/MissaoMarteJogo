package missao.servidor.partida;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import missao.servidor.jogador.Jogador;

/** Resultado de uma partida enviado pelo cliente e associado ao jogador autenticado. */
@Entity
@Table(name = "partida")
public class PartidaRegistrada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "jogador_id")
    private Jogador jogador;

    @Column(nullable = false)
    private int pontuacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Dificuldade dificuldade;

    @Column(nullable = false)
    private int passageirosResgatados;

    @Column(nullable = false)
    private int movimentos;

    @Column(nullable = false)
    private long tempoSegundos;

    @Column(nullable = false)
    private boolean vitoria;

    @Column(nullable = false)
    private Instant registradaEm;

    protected PartidaRegistrada() {
        // exigido pelo JPA
    }

    public PartidaRegistrada(Jogador jogador, int pontuacao, Dificuldade dificuldade, int passageirosResgatados,
                             int movimentos, long tempoSegundos, boolean vitoria, Instant registradaEm) {
        this.jogador = jogador;
        this.pontuacao = pontuacao;
        this.dificuldade = dificuldade;
        this.passageirosResgatados = passageirosResgatados;
        this.movimentos = movimentos;
        this.tempoSegundos = tempoSegundos;
        this.vitoria = vitoria;
        this.registradaEm = registradaEm;
    }

    public Long getId() {
        return id;
    }

    public Jogador getJogador() {
        return jogador;
    }

    public int getPontuacao() {
        return pontuacao;
    }

    public Dificuldade getDificuldade() {
        return dificuldade;
    }

    public int getPassageirosResgatados() {
        return passageirosResgatados;
    }

    public int getMovimentos() {
        return movimentos;
    }

    public long getTempoSegundos() {
        return tempoSegundos;
    }

    public boolean isVitoria() {
        return vitoria;
    }

    public Instant getRegistradaEm() {
        return registradaEm;
    }
}
