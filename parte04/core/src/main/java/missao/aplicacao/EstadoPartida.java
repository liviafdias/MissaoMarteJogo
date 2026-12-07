package missao.aplicacao;

public enum EstadoPartida {
    EM_ANDAMENTO,
    VITORIA,
    DERROTA_SEM_PONTOS,
    DERROTA_SEM_VIDAS,
    DERROTA_SEM_COMBUSTIVEL,
    ABANDONADA;

    public boolean terminou() {
        return this != EM_ANDAMENTO;
    }
}
