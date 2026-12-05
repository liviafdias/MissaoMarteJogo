package missao.servidor.erro;

import org.springframework.http.HttpStatus;

/** Erro previsto pelas regras do servidor, já com o status HTTP correspondente. */
public class ErroDaApi extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final HttpStatus status;

    public ErroDaApi(HttpStatus status, String mensagem) {
        super(mensagem);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public static ErroDaApi naoAutenticado() {
        return new ErroDaApi(HttpStatus.UNAUTHORIZED, "Token ausente, inválido ou expirado.");
    }

    public static ErroDaApi credenciaisInvalidas() {
        // Mesma mensagem para usuário inexistente e senha errada: não revela quais nomes existem
        return new ErroDaApi(HttpStatus.UNAUTHORIZED, "Nome ou senha incorretos.");
    }

    public static ErroDaApi nomeEmUso() {
        return new ErroDaApi(HttpStatus.CONFLICT, "Este nome de jogador já está em uso.");
    }

    public static ErroDaApi dadosInvalidos(String mensagem) {
        return new ErroDaApi(HttpStatus.BAD_REQUEST, mensagem);
    }
}
