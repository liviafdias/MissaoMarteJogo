package missao.aplicacao;

/**
 * Fatos que aconteceram em um turno. A Partida informa os eventos e cada
 * interface decide como mostrá-los (texto, som, animação...).
 */
public enum Evento {
    MOVEU,
    LIMITE_DO_MAPA,
    EMBARCOU,
    SEM_PASSAGEIRO,
    NAVE_CHEIA,
    COLISAO,
    SEM_VIDAS,
    SEM_PONTOS,
    VITORIA,
    ABANDONOU,
    /** Fase 7: passageiros desembarcados na base (Campus). */
    DESEMBARCOU,
    /** Fase 7: a nave saiu por uma borda e entrou pela oposta (mapa toroidal). */
    ATRAVESSOU_BORDA,
    /** Fase 7: o combustível do modo Contra o tempo acabou. */
    SEM_COMBUSTIVEL,
    /** Fase 7.6: a nave estava numa casa atingida pela Semana de provas (vem junto com COLISAO). */
    ATINGIDA_NA_SEMANA_DE_PROVAS,
    /** A nave pegou um café e recuperou uma falta (se tinha perdido alguma). */
    TOMOU_CAFE,
    /** Com o que foi a colisão (vem junto com COLISAO): uma pendência... */
    BATEU_NA_PENDENCIA,
    /** ...a Procrastinação... */
    PEGA_PELA_PROCRASTINACAO,
    /** ...ou o Prazo de entrega. */
    ALCANCADA_PELO_PRAZO
}
