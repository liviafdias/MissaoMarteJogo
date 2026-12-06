package missao.telas;

import java.util.ArrayList;
import java.util.List;

/**
 * Conjunto de botões retangulares de uma tela, nas coordenadas virtuais
 * (960 x 720) do viewport.
 *
 * Só guarda as áreas e responde "qual botão está neste ponto?". O que cada
 * botão faz fica na tela, que traduz o botão para a MESMA ação do teclado
 * (um Comando, uma opção do menu...). Assim o toque não carrega regras do jogo.
 *
 * Não depende do libGDX: o desenho fica em TelaBase.desenharBotoes.
 */
final class BotoesDeToque {

    /** Um botão: identificador, texto e retângulo (x e y = canto inferior esquerdo). */
    static final class Botao {
        final String id;
        final String texto;
        final float x;
        final float y;
        final float largura;
        final float altura;
        final boolean destaque;

        Botao(String id, String texto, float x, float y, float largura, float altura, boolean destaque) {
            this.id = id;
            this.texto = texto;
            this.x = x;
            this.y = y;
            this.largura = largura;
            this.altura = altura;
            this.destaque = destaque;
        }

        boolean contem(float px, float py) {
            return px >= x && px <= x + largura && py >= y && py <= y + altura;
        }
    }

    private final List<Botao> botoes = new ArrayList<>();

    /** Recomeça a lista (as telas remontam os botões conforme o estado). */
    void limpar() {
        botoes.clear();
    }

    void adicionar(String id, String texto, float x, float y, float largura, float altura) {
        adicionar(id, texto, x, y, largura, altura, false);
    }

    void adicionar(String id, String texto, float x, float y, float largura, float altura, boolean destaque) {
        Botao novo = new Botao(id, texto, x, y, largura, altura, destaque);
        for (Botao existente : botoes) {
            if (sobrepoe(existente, novo)) {
                // Regra da MM-11: alvos de toque não podem se sobrepor (toque ambíguo)
                throw new IllegalArgumentException("Botões sobrepostos: " + existente.id + " e " + id);
            }
        }
        botoes.add(novo);
    }

    /** Id do botão que contém o ponto, ou null se o toque caiu fora dos botões. */
    String tocado(float x, float y) {
        for (Botao botao : botoes) {
            if (botao.contem(x, y)) {
                return botao.id;
            }
        }
        return null;
    }

    List<Botao> todos() {
        return botoes;
    }

    private static boolean sobrepoe(Botao a, Botao b) {
        return a.x < b.x + b.largura && b.x < a.x + a.largura
                && a.y < b.y + b.altura && b.y < a.y + a.altura;
    }
}
