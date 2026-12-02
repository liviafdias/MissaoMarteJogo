package missao.console;

import java.io.PrintStream;
import java.util.Scanner;

import missao.dominio.Dificuldade;
import missao.dominio.Mapa;

/**
 * Leitura do teclado com as validações de entrada: pergunta, valida e,
 * quando a resposta é inválida, avisa e pergunta de novo.
 *
 * Recebe o Scanner e o PrintStream de fora (o PrintStream serve só para as
 * perguntas e os avisos de validação), o que permite testar sem terminal.
 */
public class EntradaConsole {

    private final Scanner scanner;
    private final PrintStream out;
    private boolean entradaEncerrada;

    public EntradaConsole(Scanner scanner, PrintStream out) {
        this.scanner = scanner;
        this.out = out;
    }

    /** Devolve string vazia no fim da entrada, em vez de lançar exceção. */
    public String lerLinha() {
        if (!scanner.hasNextLine()) {
            entradaEncerrada = true;
            return "";
        }
        return scanner.nextLine().trim();
    }

    public String lerLinha(String prompt) {
        out.print(prompt);
        return lerLinha();
    }

    /** true depois que a entrada terminou (Ctrl+Z no Windows, Ctrl+D no Linux). */
    public boolean entradaEncerrada() {
        return entradaEncerrada;
    }

    /** Primeira letra digitada, em minúscula, ou '\0' se a linha estiver vazia. */
    public char lerTecla(String prompt) {
        String linha = lerLinha(prompt);
        return linha.isEmpty() ? '\0' : Character.toLowerCase(linha.charAt(0));
    }

    public String lerNome(String prompt, String padrao) {
        String nome = lerLinha(prompt);
        // vírgulas e aspas atrapalhariam o JSON do ranking
        nome = nome.replace("\"", "").replace(",", " ").replaceAll("\\s+", " ").trim();
        return nome.isEmpty() ? padrao : nome;
    }

    /** Enter usa o valor padrão; texto inválido ou fora da faixa pergunta de novo. */
    public int lerInteiro(String prompt, int minimo, int maximo, int padrao) {
        while (true) {
            String linha = lerLinha(prompt);
            if (linha.isEmpty()) {
                out.printf("Usando o valor padrão: %d%n", padrao);
                return padrao;
            }
            try {
                int valor = Integer.parseInt(linha);
                if (valor >= minimo && valor <= maximo) {
                    return valor;
                }
                out.printf("Informe um número entre %d e %d.%n", minimo, maximo);
            } catch (NumberFormatException e) {
                out.println("Entrada inválida. Digite apenas números.");
            }
        }
    }

    public Mapa lerMapa() {
        int tamanho = lerInteiro(
                String.format("Tamanho do mapa de %d a %d (Enter para %d): ",
                        Mapa.TAMANHO_MINIMO, Mapa.TAMANHO_MAXIMO, Mapa.TAMANHO_PADRAO),
                Mapa.TAMANHO_MINIMO, Mapa.TAMANHO_MAXIMO, Mapa.TAMANHO_PADRAO);
        return new Mapa(tamanho);
    }

    public Dificuldade lerDificuldade() {
        while (true) {
            String linha = lerLinha("Dificuldade - (F)ácil, (M)édio ou (D)ifícil (Enter para Médio): ");
            try {
                return dificuldadeDigitada(linha);
            } catch (IllegalArgumentException e) {
                out.println("Dificuldade inválida! Digite F, M ou D.");
            }
        }
    }

    /**
     * Atalhos do teclado: Enter = Médio; F/M/D ou 1/2/3; ou o nome completo,
     * com ou sem acento (convertido pelo próprio domínio).
     */
    static Dificuldade dificuldadeDigitada(String texto) {
        switch (texto.trim().toUpperCase()) {
            case "":
                return Dificuldade.MEDIO;
            case "F":
            case "1":
                return Dificuldade.FACIL;
            case "M":
            case "2":
                return Dificuldade.MEDIO;
            case "D":
            case "3":
                return Dificuldade.DIFICIL;
            default:
                return Dificuldade.porNome(texto);
        }
    }

    /** true somente para "s" ou "sim". */
    public boolean lerConfirmacao(String prompt) {
        String resposta = lerLinha(prompt).toLowerCase();
        return resposta.equals("s") || resposta.equals("sim");
    }
}
