package missao.dominio;

import java.text.Normalizer;

/**
 * Níveis de dificuldade com progressão coerente: quanto mais difícil,
 * menos pontos e vidas e mais obstáculos.
 */
public enum Dificuldade {

    FACIL("Fácil", 40, 3, 3, 1, 5),
    MEDIO("Médio", 30, 5, 4, 2, 3),
    DIFICIL("Difícil", 20, 8, 5, 3, 2);

    private final String rotulo;
    private final int pontosIniciais;
    private final int quantidadeAsteroides;
    private final int quantidadePassageiros;
    private final int quantidadeInimigos;
    private final int vidas;

    Dificuldade(String rotulo, int pontosIniciais, int quantidadeAsteroides,
                int quantidadePassageiros, int quantidadeInimigos, int vidas) {
        this.rotulo = rotulo;
        this.pontosIniciais = pontosIniciais;
        this.quantidadeAsteroides = quantidadeAsteroides;
        this.quantidadePassageiros = quantidadePassageiros;
        this.quantidadeInimigos = quantidadeInimigos;
        this.vidas = vidas;
    }

    public int getPontosIniciais() {
        return pontosIniciais;
    }

    public int getQuantidadeAsteroides() {
        return quantidadeAsteroides;
    }

    public int getQuantidadePassageiros() {
        return quantidadePassageiros;
    }

    public int getQuantidadeInimigos() {
        return quantidadeInimigos;
    }

    public int getVidas() {
        return vidas;
    }

    /** Casas que esta dificuldade ocupa no mapa (elementos + base). */
    public int casasNecessarias() {
        return quantidadeAsteroides + quantidadePassageiros + quantidadeInimigos + 1;
    }

    /**
     * Converte o nome de uma dificuldade, com ou sem acento e em qualquer
     * caixa ("FACIL", "Fácil", "dificil"...). Atalhos de digitação como
     * "F" ou "1" ficam na interface, não aqui.
     *
     * @throws IllegalArgumentException se o nome não corresponder a nenhum nível
     */
    public static Dificuldade porNome(String nome) {
        String procurado = semAcento(nome);
        for (Dificuldade dificuldade : values()) {
            if (dificuldade.name().equals(procurado) || semAcento(dificuldade.rotulo).equals(procurado)) {
                return dificuldade;
            }
        }
        throw new IllegalArgumentException("Dificuldade inválida: " + nome);
    }

    private static String semAcento(String texto) {
        if (texto == null) {
            return "";
        }
        return Normalizer.normalize(texto.trim().toUpperCase(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
