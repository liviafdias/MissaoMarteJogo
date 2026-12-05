package missao.aplicacao.online;

/**
 * Sessão aberta no servidor. O token fica só na memória enquanto o jogo está
 * aberto: não é gravado em arquivo nem aparece em logs (toString mascarado).
 */
public record SessaoOnline(String token, String nome) {

    @Override
    public String toString() {
        return "SessaoOnline[nome=" + nome + ", token=***]";
    }
}
