package missao.aplicacao.online;

/** Problema na comunicação com o servidor, com uma mensagem pronta para mostrar ao jogador. */
public class FalhaOnline extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** O tipo do problema, para a tela decidir o que fazer (ex.: sessão expirada pede novo login). */
    public enum Tipo {
        SEM_CONEXAO,
        NAO_AUTORIZADO,
        DADOS_INVALIDOS,
        NOME_EM_USO,
        ERRO_DO_SERVIDOR
    }

    private final Tipo tipo;

    public FalhaOnline(Tipo tipo, String mensagem) {
        super(mensagem);
        this.tipo = tipo;
    }

    public FalhaOnline(Tipo tipo, String mensagem, Throwable causa) {
        super(mensagem, causa);
        this.tipo = tipo;
    }

    public Tipo getTipo() {
        return tipo;
    }
}
