package missao.aplicacao;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import missao.dominio.Dificuldade;
import missao.dominio.Missao;
import missao.dominio.Nave;
import missao.dominio.Passageiro;
import missao.dominio.Pontuacao;

/**
 * Coordena uma partida: recebe um Comando por vez, aplica as regras do turno
 * e devolve o que aconteceu. Não lê teclado nem imprime nada, por isso pode
 * ser usada pelo console, pelo libGDX ou pelos testes.
 *
 * Ordem do turno: comando -> movimento/embarque -> inimigos -> pontuação ->
 * colisão -> vitória. Comandos recusados não consomem turno.
 */
public class Partida {

    private final Missao missao;
    private final Dificuldade dificuldade;
    private final String piloto;
    private final Pontuacao pontuacao;
    private final Random random;
    private final Clock relogio;
    private final Instant inicio;

    private Instant fim;
    /** Quando a partida foi pausada (app em segundo plano), ou null se está rodando. */
    private Instant pausadaEm;
    /** Soma das pausas já encerradas: não conta como tempo de jogo. */
    private Duration tempoPausado = Duration.ZERO;
    private int movimentos;
    private EstadoPartida estado = EstadoPartida.EM_ANDAMENTO;

    public Partida(Missao missao, Dificuldade dificuldade, String piloto, Random random, Clock relogio) {
        this.missao = missao;
        this.dificuldade = dificuldade;
        this.piloto = piloto;
        this.pontuacao = new Pontuacao(dificuldade.getPontosIniciais());
        this.random = random;
        this.relogio = relogio;
        this.inicio = relogio.instant();
    }

    public ResultadoTurno executar(Comando comando) {
        if (estado.terminou()) {
            throw new IllegalStateException("A partida já terminou.");
        }
        if (estaPausada()) {
            retomar(); // um comando só chega com o jogador de volta: a pausa acabou
        }
        List<Evento> eventos = new ArrayList<>();

        if (comando == Comando.ABANDONAR) {
            eventos.add(Evento.ABANDONOU);
            encerrar(EstadoPartida.ABANDONADA);
            return new ResultadoTurno(false, eventos, null);
        }

        Passageiro embarcado = null;
        if (comando.ehMovimento()) {
            if (!missao.getNave().mover(comando.getDirecao(), missao.getMapa())) {
                eventos.add(Evento.LIMITE_DO_MAPA);
                return new ResultadoTurno(false, eventos, null);
            }
            pontuacao.gastarMovimento();
            movimentos++;
            eventos.add(Evento.MOVEU);
        } else {
            if (missao.passageiroNaPosicaoDaNave() == null) {
                eventos.add(Evento.SEM_PASSAGEIRO);
                return new ResultadoTurno(false, eventos, null);
            }
            embarcado = missao.embarcarPassageiroNaPosicao();
            if (embarcado == null) {
                eventos.add(Evento.NAVE_CHEIA);
                return new ResultadoTurno(false, eventos, null);
            }
            pontuacao.adicionar(embarcado.getPontuacao());
            eventos.add(Evento.EMBARCOU);
        }

        missao.moverInimigos(random);

        if (pontuacao.zerada()) {
            eventos.add(Evento.SEM_PONTOS);
            encerrar(EstadoPartida.DERROTA_SEM_PONTOS);
            return new ResultadoTurno(true, eventos, embarcado);
        }

        Nave nave = missao.getNave();
        if (missao.verificaColisao()) {
            nave.perderVida();
            eventos.add(Evento.COLISAO);
            if (nave.semVidas()) {
                eventos.add(Evento.SEM_VIDAS);
                encerrar(EstadoPartida.DERROTA_SEM_VIDAS);
                return new ResultadoTurno(true, eventos, embarcado);
            }
        }

        if (missao.concluida()) {
            eventos.add(Evento.VITORIA);
            encerrar(EstadoPartida.VITORIA);
        }
        return new ResultadoTurno(true, eventos, embarcado);
    }

    private void encerrar(EstadoPartida estadoFinal) {
        estado = estadoFinal;
        fim = relogio.instant();
    }

    /**
     * Congela o tempo de jogo (ex.: o celular foi para a tela inicial ou
     * recebeu uma ligação). Sem efeito se já estiver pausada ou terminada.
     */
    public void pausar() {
        if (pausadaEm == null && !estado.terminou()) {
            pausadaEm = relogio.instant();
        }
    }

    /** Volta a contar o tempo. Sem efeito se não estiver pausada. */
    public void retomar() {
        if (pausadaEm != null) {
            tempoPausado = tempoPausado.plus(Duration.between(pausadaEm, relogio.instant()));
            pausadaEm = null;
        }
    }

    public boolean estaPausada() {
        return pausadaEm != null;
    }

    public Missao getMissao() {
        return missao;
    }

    public Dificuldade getDificuldade() {
        return dificuldade;
    }

    public String getPiloto() {
        return piloto;
    }

    public int getPontos() {
        return pontuacao.getValor();
    }

    public int getMovimentos() {
        return movimentos;
    }

    public EstadoPartida getEstado() {
        return estado;
    }

    public int getPassageirosResgatados() {
        return missao.getNave().getQuantidadeEmbarcada();
    }

    /** Duração em segundos, até agora ou até o fim da partida, descontando as pausas. */
    public long getTempoDeJogoSegundos() {
        Instant ate = fim != null ? fim : (pausadaEm != null ? pausadaEm : relogio.instant());
        return Duration.between(inicio, ate).minus(tempoPausado).getSeconds();
    }
}
