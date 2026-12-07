package missao.dominio;

import java.util.List;

/**
 * A grade da "Graduação em Marte": os 8 semestres e as 6 disciplinas.
 *
 * A dificuldade cresce pelos dados (capacidade menor, mais inimigos, menos
 * combustível e, na fase 7.6, perseguidores a partir do 4º semestre e a
 * Semana de provas a partir do 6º), não por regras novas: ajustar o equilíbrio do jogo é mudar
 * esta tabela. Viabilidade verificada por simulação na fase_07.1.
 */
public final class GradeDoCurso {

    /** As mesmas 6 disciplinas em todos os semestres. */
    public static final List<String> DISCIPLINAS = List.of(
            "Algoritmos", "Cálculo", "Física", "Lógica", "Programação", "Banco de Dados");

    private static final List<Semestre> SEMESTRES = List.of(
            //            nº  livro  capac.  inimigos  comb.(s)  perseguidores  meteoros/turno
            new Semestre(1,  10,     4,      0,        85,       0,             0),
            new Semestre(2,  10,     4,      1,        75,       0,             0),
            new Semestre(3,  15,     3,      1,        70,       0,             0),
            new Semestre(4,  15,     3,      2,        65,       1,             0),
            new Semestre(5,  20,     2,      2,        65,       1,             0),
            new Semestre(6,  20,     2,      3,        60,       1,             1),
            new Semestre(7,  25,     2,      3,        55,       1,             1),
            new Semestre(8,  25,     2,      4,        50,       2,             2));

    private GradeDoCurso() {
    }

    public static int quantidadeDeSemestres() {
        return SEMESTRES.size();
    }

    /** Semestre pelo número (1 a 8). */
    public static Semestre semestre(int numero) {
        if (numero < 1 || numero > SEMESTRES.size()) {
            throw new IllegalArgumentException("Semestre inexistente: " + numero);
        }
        return SEMESTRES.get(numero - 1);
    }

    public static List<Semestre> todos() {
        return SEMESTRES;
    }
}
