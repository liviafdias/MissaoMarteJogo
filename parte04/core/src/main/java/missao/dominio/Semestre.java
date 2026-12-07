package missao.dominio;

/**
 * Dados de um nível da "Graduação em Marte" (fase 7). Só dados: as regras
 * continuam na Missao e na Partida. Os números vêm da tabela de progressão
 * planejada na fase_07.1 (ver GradeDoCurso).
 *
 * @param numero             1 a 8
 * @param valorDoLivro       pontos de cada disciplina entregue
 * @param capacidade         quantas disciplinas a nave leva por vez
 * @param inimigos           quantidade de inimigos (inclui os perseguidores)
 * @param combustivelSegundos combustível do modo Contra o tempo
 * @param perseguidores      fase 7.6: quantos dos inimigos são "Época de avaliação"
 * @param meteoros           fase 7.6: casas avisadas por turno na "Semana de provas" (0 = sem)
 */
public record Semestre(int numero, int valorDoLivro, int capacidade, int inimigos, int combustivelSegundos,
                       int perseguidores, int meteoros) {

    /** Iguais em todos os semestres. */
    public static final int DISCIPLINAS = 6;
    public static final int PENDENCIAS = 6;
    public static final int FALTAS = 3;
    public static final int CREDITOS_INICIAIS = 40;
    public static final int TAMANHO_DO_MAPA = 5;

    public Semestre {
        if (numero < 1 || capacidade < 1 || inimigos < 0 || valorDoLivro < 1 || combustivelSegundos < 1
                || perseguidores < 0 || perseguidores > inimigos || meteoros < 0) {
            throw new IllegalArgumentException("Semestre inválido: " + numero);
        }
    }

    /** Semestre sem os desafios da fase 7.6 (sem perseguidores nem meteoros). */
    public Semestre(int numero, int valorDoLivro, int capacidade, int inimigos, int combustivelSegundos) {
        this(numero, valorDoLivro, capacidade, inimigos, combustivelSegundos, 0, 0);
    }

    /** "1º semestre", "8º semestre"... */
    public String nome() {
        return numero + "º semestre";
    }

    /**
     * Dificuldade equivalente, usada no ranking e no servidor (que só conhecem
     * três níveis): 1º a 3º Fácil, 4º a 6º Médio, 7º e 8º Difícil.
     */
    public Dificuldade dificuldadeEquivalente() {
        if (numero <= 3) {
            return Dificuldade.FACIL;
        }
        return numero <= 6 ? Dificuldade.MEDIO : Dificuldade.DIFICIL;
    }
}
