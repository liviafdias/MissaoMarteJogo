package missao.servidor.autenticacao;

import java.time.Instant;

/** Resposta do login (DTO de saída): o token é mostrado só aqui, uma única vez. */
public record SessaoResposta(String token, String nome, Instant expiraEm) {

    @Override
    public String toString() {
        return "SessaoResposta[nome=" + nome + ", token=***, expiraEm=" + expiraEm + "]";
    }
}
