package missao.telas;

import com.badlogic.gdx.graphics.Color;

/** Cores da interface (painel, efeitos e textos de destaque). */
final class Paleta {

    static final Color FUNDO_PAINEL = new Color(0.12f, 0.07f, 0.16f, 0.92f);
    static final Color BORDA_MAPA = new Color(0.95f, 0.55f, 0.10f, 1f);
    static final Color FLASH_COLISAO = new Color(1f, 0.15f, 0.1f, 1f);
    static final Color TEXTO_GANHO = new Color(0.55f, 1f, 0.45f, 1f);
    /** Valor escrito na etiqueta do livro (fase 7). */
    static final Color TEXTO_LIVRO = new Color(0.12f, 0.20f, 0.45f, 1f);
    /** Botões de toque: fundo, fundo do botão em destaque e borda. */
    static final Color FUNDO_BOTAO = new Color(0.20f, 0.12f, 0.28f, 0.95f);
    static final Color FUNDO_BOTAO_DESTAQUE = new Color(0.55f, 0.18f, 0.12f, 0.95f);
    static final Color BORDA_BOTAO = new Color(0.95f, 0.55f, 0.10f, 1f);
    /** Borda discreta (cartões que não são novidade). */
    static final Color BORDA_BOTAO_APAGADA = new Color(0.45f, 0.35f, 0.55f, 1f);

    private Paleta() {
    }
}
