package missao.aplicacao.online;

/**
 * Guarda a sessão do jogador enquanto o jogo está aberto.
 *
 * Sem sessão, o jogo funciona em "modo convidado": dá para jogar normalmente,
 * só que as partidas ficam apenas no ranking local.
 *
 * Só é usada pela thread de desenho do libGDX (as respostas do servidor
 * chegam até ela por Gdx.app.postRunnable), então não precisa de sincronização.
 */
public class ContaOnline {

    private SessaoOnline sessao;

    public boolean conectado() {
        return sessao != null;
    }

    public void iniciar(SessaoOnline novaSessao) {
        this.sessao = novaSessao;
    }

    /** Esquece a sessão (logout ou token expirado). */
    public void encerrar() {
        this.sessao = null;
    }

    public String getNome() {
        return conectado() ? sessao.nome() : null;
    }

    public String getToken() {
        if (!conectado()) {
            throw new IllegalStateException("Nenhum jogador conectado.");
        }
        return sessao.token();
    }

    /**
     * Trata uma falha vinda do servidor: se o token não vale mais, encerra a
     * sessão local e devolve uma mensagem que pede novo login.
     */
    public String mensagemPara(FalhaOnline falha) {
        if (falha.getTipo() == FalhaOnline.Tipo.NAO_AUTORIZADO && conectado()) {
            encerrar();
            return "Sessão expirada. Entre na conta novamente.";
        }
        return falha.getMessage();
    }
}
