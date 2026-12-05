package missao.servidor.jogador;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Dados recebidos no cadastro (DTO de entrada). */
public record CadastroRequisicao(
        @NotBlank(message = "é obrigatório")
        @Size(min = 3, max = 20, message = "deve ter de 3 a 20 caracteres")
        @Pattern(regexp = "[\\p{L}\\p{N} ._-]+", message = "aceita letras, números, espaço, ponto, hífen e sublinhado")
        String nome,

        @NotBlank(message = "é obrigatória")
        @Size(min = 6, max = 72, message = "deve ter de 6 a 72 caracteres")
        String senha) {

    /** Evita que a senha apareça em logs caso o objeto seja impresso. */
    @Override
    public String toString() {
        return "CadastroRequisicao[nome=" + nome + ", senha=***]";
    }
}
