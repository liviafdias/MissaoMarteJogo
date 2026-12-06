package missao.aplicacao.online;

/** Valida e padroniza o endereço digitado pelo jogador (ex.: "localhost:8080" -> "http://localhost:8080"). */
public final class EnderecoDoServidor {

    public static final String PADRAO = "http://localhost:8080";

    private EnderecoDoServidor() {
    }

    /** Endereço padronizado, ou exceção com mensagem para o jogador se for inválido. */
    public static String normalizar(String digitado) {
        String endereco = digitado == null ? "" : digitado.trim();
        if (endereco.isEmpty()) {
            throw new IllegalArgumentException("Informe o endereço do servidor.");
        }
        String protocolo = "http://";
        if (endereco.startsWith("https://")) {
            protocolo = "https://";
        }
        String resto = endereco.startsWith(protocolo) ? endereco.substring(protocolo.length()) : endereco;
        while (resto.endsWith("/")) {
            resto = resto.substring(0, resto.length() - 1);
        }
        if (resto.isEmpty() || resto.contains(" ") || resto.contains("://")) {
            throw new IllegalArgumentException("Endereço do servidor inválido.");
        }
        return protocolo + resto;
    }
}
