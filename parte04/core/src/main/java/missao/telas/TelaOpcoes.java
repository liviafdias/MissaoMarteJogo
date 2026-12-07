package missao.telas;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;

/**
 * Opções (fase 7.4): sons, música de fundo e vibração. Cada botão (ou as
 * teclas 1, 2 e 3) liga e desliga; a mudança vale na hora e fica gravada
 * nas preferências do libGDX.
 */
public class TelaOpcoes extends TelaBase {

    public TelaOpcoes(JogoMissaoMarte jogo) {
        super(jogo);
    }

    private void montarBotoes() {
        OpcoesDoJogo opcoes = jogo.getOpcoes();
        botoes.limpar();
        botoes.adicionar("sons", "Sons: " + OpcoesDoJogo.rotulo(opcoes.sons()), 260, 430, 440, 64, opcoes.sons());
        botoes.adicionar("musica", "Música: " + OpcoesDoJogo.rotulo(opcoes.musica()), 260, 340, 440, 64,
                opcoes.musica());
        botoes.adicionar("vibracao", "Vibração: " + OpcoesDoJogo.rotulo(opcoes.vibracao()), 260, 250, 440, 64,
                opcoes.vibracao());
        botoes.adicionar("voltar", "Voltar", 330, 30, 300, 64);
    }

    @Override
    protected void tratarEntrada() {
        montarBotoes();
        String tocado = botaoTocado();
        OpcoesDoJogo opcoes = jogo.getOpcoes();
        if (apertou(Input.Keys.NUM_1, Input.Keys.NUMPAD_1) || "sons".equals(tocado)) {
            opcoes.alternarSons();
            jogo.aplicarOpcoes();
        } else if (apertou(Input.Keys.NUM_2, Input.Keys.NUMPAD_2) || "musica".equals(tocado)) {
            opcoes.alternarMusica();
            jogo.aplicarOpcoes();
        } else if (apertou(Input.Keys.NUM_3, Input.Keys.NUMPAD_3) || "vibracao".equals(tocado)) {
            opcoes.alternarVibracao();
            jogo.aplicarOpcoes();
            jogo.vibrar(100); // amostra, ao ligar
        } else if (apertou(Input.Keys.ENTER, Input.Keys.NUMPAD_ENTER, Input.Keys.ESCAPE) || "voltar".equals(tocado)) {
            jogo.trocarTela(new TelaConfiguracoes(jogo));
        }
    }

    @Override
    protected void desenhar(SpriteBatch batch, float delta) {
        batch.begin();
        recursos.getFonteTitulo().draw(batch, "VOLUME", 0, ALTURA - 80, LARGURA, Align.center, false);
        desenharBotoes(batch);
        String dica = telaDeToque()
                ? "Toque numa opção para ligar ou desligar. A vibração só funciona no celular."
                : "Teclas 1, 2 e 3 ligam e desligam  |  ESC volta. A vibração só funciona no celular.";
        recursos.getFontePequena().draw(batch, dica, 0, 175, LARGURA, Align.center, false);
        batch.end();
    }
}
