package missao.dominio;

/**
 * Dados de um nível da "Graduação em Marte" (fase 7). Só dados: as regras
 * continuam na Missao e na Partida. Os números vêm da tabela de progressão
 * planejada na fase_07.1 (ver GradeDoCurso).
 *
 * @param numero             1 a 8
 * @param valorDoLivro       pontos de cada disciplina entregue
 * @param capacidade         quantas disciplinas a nave leva por vez
 * @param inimigos           quantidade de inimigos
 * @param combustivelSegundos combustível do modo Contra o tempo
 */
public record Semestre(int numero, int valorDoLivro, int capacidade, int inimigos, int combustivelSegundos) {

    /** Iguais em todos os semestres. */
    public static final int DISCIPLINAS = 6;
    public static final int PENDENCIAS = 6;
    public static final int FALTAS = 3;
    public static final int CREDITOS_INICIAIS = 40;
    public static final int TAMANHO_DO_MAPA = 5;

    public Semestre {
        if (numero < 1 || capacidade < 1 || inimigos < 0 || valorDoLivro < 1 || combustivelSegundos < 1) {
            throw new IllegalArgumentException("Semestre inválido: " + numero);
        }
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
