package missao.telas;

import java.util.function.IntPredicate;

/**
 * Um campo de texto digitado letra a letra (como o nome na TelaConfiguracao),
 * com limite de tamanho, filtro de caracteres e opção de esconder o conteúdo
 * (senha). Não depende do libGDX: só guarda e edita o texto.
 */
final class CampoDeTexto {

    private final String rotulo;
    private final int tamanhoMaximo;
    private final IntPredicate aceita;
    private final boolean secreto;
    private final StringBuilder texto = new StringBuilder();

    CampoDeTexto(String rotulo, int tamanhoMaximo, IntPredicate aceita, boolean secreto) {
        this.rotulo = rotulo;
        this.tamanhoMaximo = tamanhoMaximo;
        this.aceita = aceita;
        this.secreto = secreto;
    }

    /** Acrescenta o caractere se for permitido e couber; devolve se aceitou. */
    boolean digitar(char caractere) {
        if (Character.isISOControl(caractere) || !aceita.test(caractere) || texto.length() >= tamanhoMaximo) {
            return false;
        }
        texto.append(caractere);
        return true;
    }

    void apagarUltimo() {
        if (texto.length() > 0) {
            texto.deleteCharAt(texto.length() - 1);
        }
    }

    void definir(String valor) {
        texto.setLength(0);
        for (char c : valor.toCharArray()) {
            digitar(c);
        }
    }

    void limpar() {
        texto.setLength(0);
    }

    String getTexto() {
        return texto.toString();
    }

    String getRotulo() {
        return rotulo;
    }

    /** O que aparece na tela: a senha vira asteriscos. */
    String paraExibir() {
        if (!secreto) {
            return texto.toString();
        }
        char[] asteriscos = new char[texto.length()];
        java.util.Arrays.fill(asteriscos, '*');
        return new String(asteriscos);
    }

    /** Caracteres aceitos em nomes de jogador (os mesmos que o servidor aceita). */
    static boolean caractereDeNome(int c) {
        return Character.isLetterOrDigit(c) || c == ' ' || c == '.' || c == '_' || c == '-';
    }

    /** Qualquer caractere visível, sem espaço (endereços). */
    static boolean caractereDeEndereco(int c) {
        return c > ' ' && c != 127;
    }

    /** Qualquer caractere visível (senhas). */
    static boolean caractereDeSenha(int c) {
        return c >= ' ' && c != 127;
    }
}
