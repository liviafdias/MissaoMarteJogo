package missao.servidor.partida;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Resultado enviado pelo cliente (DTO de entrada). O servidor só verifica se os
 * valores são plausíveis: ele não executa a lógica do jogo (ver limitações no README).
 */
public record PartidaRequisicao(
        @NotNull(message = "é obrigatória") @Min(value = -1000, message = "valor fora do permitido")
        @Max(value = 100000, message = "valor fora do permitido") Integer pontuacao,
        @NotNull(message = "é obrigatória") Dificuldade dificuldade,
        @NotNull(message = "é obrigatório") @Min(value = 0, message = "não pode ser negativo")
        @Max(value = 10, message = "valor fora do permitido") Integer passageirosResgatados,
        @NotNull(message = "é obrigatório") @Min(value = 0, message = "não pode ser negativo") Integer movimentos,
        @NotNull(message = "é obrigatório") @Min(value = 0, message = "não pode ser negativo") Long tempoSegundos,
        @NotNull(message = "é obrigatório") Boolean vitoria) {
}
