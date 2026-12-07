package missao.dominio;

/**
 * Dados de um nível da "Graduação em Marte" (fase 7). Só dados: as regras
 * continuam na Missao e na Partida. Os números vêm da tabela de progressão
 * planejada na fase_07.1 (ver GradeDoCurso).
 *
 * @param numero             1 a 4
 * @param valorDoLivro       pontos de cada disciplina entregue
 * @param capacidade         quantas disciplinas a nave leva por vez
 * @param inimigos           quantidade de inimigos (inclui os perseguidores)
 * @param combustivelSegundos combustível do modo Contra o tempo
 * @param perseguidores      quantos dos inimigos são "Prazo de entrega" (perseguem); os outros são "Procrastinação"
 * @param meteoros           casas avisadas por turno na "Semana de provas" (0 = sem)
 * @param cafes              cafés no mapa (cada um devolve uma falta)
 */
public record Semestre(int numero, int valorDoLivro, int capacidade, int inimigos, int combustivelSegundos,
                       int perseguidores, int meteoros, int cafes) {

    /** Iguais em todos os semestres. */
    public static final int DISCIPLINAS = 6;
    public static final int PENDENCIAS = 6;
    public static final int FALTAS = 3;
    public static final int CREDITOS_INICIAIS = 40;
    public static final int TAMANHO_DO_MAPA = 5;

    public Semestre {
        if (numero < 1 || capacidade < 1 || inimigos < 0 || valorDoLivro < 1 || combustivelSegundos < 1
                || perseguidores < 0 || perseguidores > inimigos || meteoros < 0 || cafes < 0) {
            throw new IllegalArgumentException("Semestre inválido: " + numero);
        }
    }

    /** Semestre sem perseguidores, meteoros nem café. */
    public Semestre(int numero, int valorDoLivro, int capacidade, int inimigos, int combustivelSegundos) {
        this(numero, valorDoLivro, capacidade, inimigos, combustivelSegundos, 0, 0, 0);
    }

    /** "1º semestre", "4º semestre"... */
    public String nome() {
        return numero + "º semestre";
    }

    /**
     * Dificuldade equivalente, usada no ranking e no servidor (que só conhecem
     * três níveis): 1º Fácil, 2º e 3º Médio, 4º Difícil.
     */
    public Dificuldade dificuldadeEquivalente() {
        if (numero <= 1) {
            return Dificuldade.FACIL;
        }
        return numero <= 3 ? Dificuldade.MEDIO : Dificuldade.DIFICIL;
    }
}
