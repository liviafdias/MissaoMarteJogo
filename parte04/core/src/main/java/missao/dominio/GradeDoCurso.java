package missao.dominio;

import java.util.List;

/**
 * A grade da "Graduação em Marte": os 4 semestres e as 6 disciplinas.
 *
 * Cada semestre apresenta um "vilão" novo: 1º só pendências; 2º a
 * Procrastinação; 3º o Prazo de entrega (persegue); 4º tudo junto, mais a
 * Semana de provas. O espaço na nave diminui (4, 3, 2, 2) e o café aparece do
 * 2º em diante. A dificuldade cresce pelos dados, não por regras novas:
 * ajustar o equilíbrio do jogo é mudar esta tabela (viabilidade conferida
 * por simulação).
 */
public final class GradeDoCurso {

    /** As mesmas 6 disciplinas em todos os semestres. */
    public static final List<String> DISCIPLINAS = List.of(
            "Algoritmos", "Cálculo", "Física", "Lógica", "Programação", "Banco de Dados");

    private static final List<Semestre> SEMESTRES = List.of(
            //            nº  livro  capac.  inimigos  comb.(s)  prazos  provas/turno  cafés
            new Semestre(1,  10,     4,      0,        85,       0,      0,            0),
            new Semestre(2,  15,     3,      1,        75,       0,      0,            1),
            new Semestre(3,  20,     2,      2,        65,       1,      0,            1),
            new Semestre(4,  25,     2,      3,        55,       1,      1,            1));

    private GradeDoCurso() {
    }

    public static int quantidadeDeSemestres() {
        return SEMESTRES.size();
    }

    /** Semestre pelo número (1 a 4). */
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
