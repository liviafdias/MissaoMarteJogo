package missao.aplicacao;

public enum EstadoPartida {
    EM_ANDAMENTO,
    VITORIA,
    DERROTA_SEM_PONTOS,
    DERROTA_SEM_VIDAS,
    ABANDONADA;

    public boolean terminou() {
        return this != EM_ANDAMENTO;
    }
}
