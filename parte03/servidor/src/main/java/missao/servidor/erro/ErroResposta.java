package missao.servidor.erro;

import java.time.Instant;
import java.util.List;

/** Formato único de erro devolvido por toda a API. */
public record ErroResposta(int status, String erro, String mensagem, List<CampoInvalido> campos, Instant momento) {

    public record CampoInvalido(String campo, String problema) {
    }
}
