package missao.aplicacao;

import java.time.Clock;
import java.util.Random;

import missao.dominio.GradeDoCurso;
import missao.dominio.Missao;
import missao.dominio.Semestre;

/**
 * A campanha da "Graduação em Marte" (fase 7): uma sequência de semestres,
 * cada um jogado como uma Partida.
 *
 * Guarda o modo, o semestre atual e o que se acumula entre os semestres
 * (pontos, disciplinas entregues, movimentos, tempo). Decide o que vem
 * depois de cada semestre: o próximo, a Formatura ou o fim do curso.
 * Não conhece telas: pode ser testada sem libGDX.
 */
public class Graduacao {

    /** Situação da campanha. */
    public enum Situacao { EM_CURSO, FORMADA, ENCERRADA }

    private final ModoDeJogo modo;
    private final String piloto;
    private final GeradorDeMissao gerador;
    private final Random random;
    private final Clock relogio;

    private int numeroDoSemestre = 1;
    private int semestresConcluidos;
    private int pontosTotais;
    private int disciplinasEntregues;
    private int movimentosTotais;
    private long tempoTotalSegundos;
    private int entreguesNoUltimoSemestre;
    private Situacao situacao = Situacao.EM_CURSO;
    private Partida partidaAtual;

    public Graduacao(ModoDeJogo modo, String piloto, GeradorDeMissao gerador, Random random, Clock relogio) {
        this.modo = modo;
        this.piloto = piloto;
        this.gerador = gerador;
        this.random = random;
        this.relogio = relogio;
    }

    /** Monta e devolve a partida do semestre atual. */
    public Partida iniciarSemestre() {
        if (situacao != Situacao.EM_CURSO) {
            throw new IllegalStateException("A graduação já terminou.");
        }
        Semestre semestre = getSemestre();
        Missao missao = gerador.gerar(semestre);
        partidaAtual = new Partida(missao, semestre.dificuldadeEquivalente(), piloto, random, relogio,
                Semestre.CREDITOS_INICIAIS, modo.combustivelDe(semestre));
        partidaAtual.ativarColetaAutomatica(); // livros e café são pegos ao passar por cima
        return partidaAtual;
    }

    /**
     * Registra o fim da partida do semestre atual. Vitória soma os pontos ao
     * total e avança (ou forma, no último semestre); qualquer outro fim
     * encerra o curso com o total acumulado até ali.
     */
    public void concluirSemestre(Partida partida) {
        if (partida != partidaAtual || !partida.getEstado().terminou()) {
            throw new IllegalArgumentException("Só a partida do semestre atual, já terminada, pode ser concluída.");
        }
        partidaAtual = null;
        movimentosTotais += partida.getMovimentos();
        tempoTotalSegundos += partida.getTempoDeJogoSegundos();
        disciplinasEntregues += partida.getPassageirosResgatados();
        entreguesNoUltimoSemestre = partida.getPassageirosResgatados();

        if (partida.getEstado() != EstadoPartida.VITORIA) {
            situacao = Situacao.ENCERRADA;
            return;
        }
        pontosTotais += partida.getPontos();
        semestresConcluidos++;
        if (numeroDoSemestre == GradeDoCurso.quantidadeDeSemestres()) {
            situacao = Situacao.FORMADA;
        } else {
            numeroDoSemestre++;
        }
    }

    /** Desistir entre semestres ("trancar o curso"): encerra com o total atual. */
    public void trancar() {
        if (situacao == Situacao.EM_CURSO && partidaAtual == null) {
            situacao = Situacao.ENCERRADA;
        }
    }

    public boolean terminou() {
        return situacao != Situacao.EM_CURSO;
    }

    public Situacao getSituacao() {
        return situacao;
    }

    /** O semestre atual (ou o último jogado, se a graduação terminou). */
    public Semestre getSemestre() {
        return GradeDoCurso.semestre(numeroDoSemestre);
    }

    public ModoDeJogo getModo() {
        return modo;
    }

    public String getPiloto() {
        return piloto;
    }

    public int getSemestresConcluidos() {
        return semestresConcluidos;
    }

    public int getPontosTotais() {
        return pontosTotais;
    }

    public int getDisciplinasEntregues() {
        return disciplinasEntregues;
    }

    public int getEntreguesNoUltimoSemestre() {
        return entreguesNoUltimoSemestre;
    }

    public int getMovimentosTotais() {
        return movimentosTotais;
    }

    public long getTempoTotalSegundos() {
        return tempoTotalSegundos;
    }
}
