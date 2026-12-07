package missao.aplicacao;

import java.time.Duration;

import missao.dominio.Semestre;

/** Os dois modos da "Graduação em Marte" (fase 7). */
public enum ModoDeJogo {

    /** Os 8 semestres sem limite de tempo. */
    CLASSICO("Clássico"),
    /** Os mesmos semestres, com combustível medido em segundos. */
    CONTRA_O_TEMPO("Contra o tempo");

    private final String rotulo;

    ModoDeJogo(String rotulo) {
        this.rotulo = rotulo;
    }

    /** Combustível do semestre neste modo, ou null quando não há limite de tempo. */
    public Duration combustivelDe(Semestre semestre) {
        return this == CONTRA_O_TEMPO ? Duration.ofSeconds(semestre.combustivelSegundos()) : null;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
