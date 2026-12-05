package missao.servidor.autenticacao;

import jakarta.validation.constraints.NotBlank;

/** Dados recebidos no login (DTO de entrada). */
public record LoginRequisicao(
        @NotBlank(message = "é obrigatório") String nome,
        @NotBlank(message = "é obrigatória") String senha) {

    /** Evita que a senha apareça em logs caso o objeto seja impresso. */
    @Override
    public String toString() {
        return "LoginRequisicao[nome=" + nome + ", senha=***]";
    }
}
