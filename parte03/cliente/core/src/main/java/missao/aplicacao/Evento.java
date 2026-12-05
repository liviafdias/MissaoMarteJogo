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
    ABANDONOU
}
