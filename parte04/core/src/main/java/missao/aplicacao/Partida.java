package missao.aplicacao;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import missao.dominio.Dificuldade;
import missao.dominio.ElementoEspacial;
import missao.dominio.Missao;
import missao.dominio.Nave;
import missao.dominio.Passageiro;
import missao.dominio.Pendencia;
import missao.dominio.Pontuacao;
import missao.dominio.PrazoDeEntrega;
import missao.dominio.Procrastinacao;

/**
 * Coordena uma partida: recebe um Comando por vez, aplica as regras do turno
 * e devolve o que aconteceu. Não lê teclado nem imprime nada, por isso pode
 * ser usada pelo console, pelo libGDX ou pelos testes.
 *
 * Ordem do turno: comando -> movimento/embarque -> desembarque na base ->
 * inimigos -> pontuação -> meteoros avisados -> colisão -> novos avisos ->
 * vitória. Comandos recusados não
 * consomem turno.
 *
 * Fase 7 ("Graduação em Marte"):
 *  - os pontos do passageiro entram no DESEMBARQUE na base, não no embarque;
 *  - passar pela base com passageiros a bordo desembarca todos;
 *  - no mapa toroidal, o passo que atravessa a borda não custa ponto;
 *  - combustível opcional (modo Contra o tempo): um limite de tempo de jogo,
 *    medido pelo relógio injetado e descontando as pausas;
 *  - coleta automática (ativada pela Graduacao): ao passar por cima, a nave
 *    pega o livro (se couber) e o café, sem precisar do comando EMBARCAR.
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
    /** Limite de tempo de jogo (modo Contra o tempo), ou null quando não há. */
    private final Duration combustivel;
    /** Pegar livro e café só de passar por cima (Graduação em Marte). */
    private boolean coletaAutomatica;

    public Partida(Missao missao, Dificuldade dificuldade, String piloto, Random random, Clock relogio) {
        this(missao, dificuldade, piloto, random, relogio, dificuldade.getPontosIniciais(), null);
    }

    /**
     * Partida com pontos iniciais e combustível definidos de fora (um semestre).
     *
     * @param combustivel limite de tempo de jogo, ou null para jogar sem limite
     */
    public Partida(Missao missao, Dificuldade dificuldade, String piloto, Random random, Clock relogio,
                   int pontosIniciais, Duration combustivel) {
        this.missao = missao;
        this.dificuldade = dificuldade;
        this.piloto = piloto;
        this.pontuacao = new Pontuacao(pontosIniciais);
        this.random = random;
        this.relogio = relogio;
        this.inicio = relogio.instant();
        this.combustivel = combustivel;
    }

    /** Liga a coleta automática: livros (se couberem) e café são pegos ao passar por cima. */
    public void ativarColetaAutomatica() {
        this.coletaAutomatica = true;
    }

    public boolean temColetaAutomatica() {
        return coletaAutomatica;
    }

    public ResultadoTurno executar(Comando comando) {
        if (estado.terminou()) {
            throw new IllegalStateException("A partida já terminou.");
        }
        if (estaPausada()) {
            retomar(); // um comando só chega com o jogador de volta: a pausa acabou
        }
        if (verificarCombustivel()) {
            return new ResultadoTurno(false, List.of(Evento.SEM_COMBUSTIVEL), null);
        }
        List<Evento> eventos = new ArrayList<>();

        if (comando == Comando.ABANDONAR) {
            eventos.add(Evento.ABANDONOU);
            encerrar(EstadoPartida.ABANDONADA);
            return new ResultadoTurno(false, eventos, null);
        }

        Passageiro embarcado = null;
        List<Passageiro> desembarcados = List.of();
        if (comando.ehMovimento()) {
            Nave nave = missao.getNave();
            boolean atravessa = !missao.getMapa().contem(
                    nave.getX() + comando.getDirecao().getDeltaX(), nave.getY() + comando.getDirecao().getDeltaY());
            if (!nave.mover(comando.getDirecao(), missao.getMapa())) {
                eventos.add(Evento.LIMITE_DO_MAPA);
                return new ResultadoTurno(false, eventos, null);
            }
            movimentos++;
            eventos.add(Evento.MOVEU);
            if (atravessa) {
                eventos.add(Evento.ATRAVESSOU_BORDA); // atravessar a borda não custa ponto
            } else {
                pontuacao.gastarMovimento();
            }
            desembarcados = missao.desembarcarNaBase();
            if (!desembarcados.isEmpty()) {
                for (Passageiro p : desembarcados) {
                    pontuacao.adicionar(p.getPontuacao());
                }
                eventos.add(Evento.DESEMBARCOU);
            }
            if (coletaAutomatica) {
                embarcado = coletarNaCasa(eventos);
            }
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
            eventos.add(Evento.EMBARCOU); // os pontos entram no desembarque, na base
        }

        missao.moverInimigos(random);

        if (pontuacao.zerada()) {
            eventos.add(Evento.SEM_PONTOS);
            encerrar(EstadoPartida.DERROTA_SEM_PONTOS);
            return new ResultadoTurno(true, eventos, embarcado, desembarcados);
        }

        Nave nave = missao.getNave();
        // Fase 7.6: as casas avisadas no turno anterior são atingidas agora
        boolean atingida = missao.resolverMeteoros();
        if (missao.verificaColisao() || atingida) {
            nave.perderVida(); // uma falta por turno, mesmo que bata e seja atingida juntos
            eventos.add(Evento.COLISAO);
            if (atingida) {
                eventos.add(Evento.ATINGIDA_NA_SEMANA_DE_PROVAS);
            }
            Evento comQue = tipoDeColisao(missao.elementoQueColidiu());
            if (comQue != null) {
                eventos.add(comQue);
            }
            if (nave.semVidas()) {
                eventos.add(Evento.SEM_VIDAS);
                encerrar(EstadoPartida.DERROTA_SEM_VIDAS);
                return new ResultadoTurno(true, eventos, embarcado, desembarcados);
            }
            missao.aposColisao(random); // ex.: o Prazo de entrega que pegou a nave recua
        }
        missao.anunciarMeteoros(random); // avisos para o próximo turno (sem efeito se não houver meteoros)

        if (missao.concluida()) {
            eventos.add(Evento.VITORIA);
            encerrar(EstadoPartida.VITORIA);
        }
        return new ResultadoTurno(true, eventos, embarcado, desembarcados);
    }

    /** Coleta automática: o café da casa e o livro da casa (se couber na nave). */
    private Passageiro coletarNaCasa(List<Evento> eventos) {
        if (missao.tomarCafeNaPosicao()) {
            eventos.add(Evento.TOMOU_CAFE);
        }
        if (missao.passageiroNaPosicaoDaNave() == null) {
            return null;
        }
        Passageiro embarcado = missao.embarcarPassageiroNaPosicao();
        eventos.add(embarcado != null ? Evento.EMBARCOU : Evento.NAVE_CHEIA);
        return embarcado;
    }

    /** Qual vilão causou a colisão (para a mensagem e o som). Null para os elementos dos modos antigos. */
    private static Evento tipoDeColisao(ElementoEspacial elemento) {
        if (elemento instanceof PrazoDeEntrega) {
            return Evento.ALCANCADA_PELO_PRAZO; // antes da Procrastinação: o Prazo é uma subclasse dela
        }
        if (elemento instanceof Procrastinacao) {
            return Evento.PEGA_PELA_PROCRASTINACAO;
        }
        if (elemento instanceof Pendencia) {
            return Evento.BATEU_NA_PENDENCIA;
        }
        return null;
    }

    /**
     * Modo Contra o tempo: encerra a partida se o combustível acabou.
     * A tela chama a cada quadro (o tempo passa mesmo sem comandos).
     * Devolve true no momento em que o combustível acaba.
     */
    public boolean verificarCombustivel() {
        if (combustivel == null || estado.terminou() || tempoDeJogo().compareTo(combustivel) < 0) {
            return false;
        }
        encerrar(EstadoPartida.DERROTA_SEM_COMBUSTIVEL);
        return true;
    }

    public boolean temCombustivel() {
        return combustivel != null;
    }

    /** Segundos de combustível restantes (arredondados para cima), ou -1 sem limite de tempo. */
    public long getCombustivelRestanteSegundos() {
        if (combustivel == null) {
            return -1;
        }
        long restanteMs = combustivel.minus(tempoDeJogo()).toMillis();
        return restanteMs <= 0 ? 0 : (restanteMs + 999) / 1000;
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

    /** Passageiros entregues na base (fase 7: resgatar é desembarcar no Campus). */
    public int getPassageirosResgatados() {
        return missao.getEntregues();
    }

    /** Duração em segundos, até agora ou até o fim da partida, descontando as pausas. */
    public long getTempoDeJogoSegundos() {
        return tempoDeJogo().getSeconds();
    }

    private Duration tempoDeJogo() {
        Instant ate = fim != null ? fim : (pausadaEm != null ? pausadaEm : relogio.instant());
        return Duration.between(inicio, ate).minus(tempoPausado);
    }
}
