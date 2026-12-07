package missao.telas;

/**
 * Opções do jogador (fase 7.4): sons, música de fundo e vibração.
 *
 * Só guarda os valores; o JogoMissaoMarte grava nas preferências do libGDX
 * (arquivo do usuário, fora do projeto) e aplica nos Recursos. Sem libGDX:
 * testável sozinha.
 */
public final class OpcoesDoJogo {

    private boolean sons;
    private boolean musica;
    private boolean vibracao;

    public OpcoesDoJogo(boolean sons, boolean musica, boolean vibracao) {
        this.sons = sons;
        this.musica = musica;
        this.vibracao = vibracao;
    }

    /** Tudo ligado: o padrão da primeira vez. */
    public static OpcoesDoJogo padrao() {
        return new OpcoesDoJogo(true, true, true);
    }

    public boolean sons() {
        return sons;
    }

    public boolean musica() {
        return musica;
    }

    public boolean vibracao() {
        return vibracao;
    }

    public void alternarSons() {
        sons = !sons;
    }

    public void alternarMusica() {
        musica = !musica;
    }

    public void alternarVibracao() {
        vibracao = !vibracao;
    }

    /** "Ligado"/"Desligado", para as telas. */
    static String rotulo(boolean ligado) {
        return ligado ? "Ligado" : "Desligado";
    }
}
