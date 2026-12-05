package missao.servidor.jogador;

/** Dados públicos de um jogador (DTO de saída): sem hash de senha. */
public record JogadorResposta(Long id, String nome) {

    public static JogadorResposta de(Jogador jogador) {
        return new JogadorResposta(jogador.getId(), jogador.getNome());
    }
}
