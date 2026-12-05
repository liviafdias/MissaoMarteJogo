package missao.telas;

/** Efeitos sonoros do jogo (cada um corresponde a um arquivo em assets/sons). */
public enum Som {
    MOVER("mover.wav"),
    EMBARCAR("embarcar.wav"),
    COLISAO("colisao.wav"),
    LIMITE("limite.wav"),
    VITORIA("vitoria.wav"),
    DERROTA("derrota.wav");

    private final String arquivo;

    Som(String arquivo) {
        this.arquivo = arquivo;
    }

    public String getArquivo() {
        return arquivo;
    }
}
