package missao.telas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;

/**
 * Menu principal: Jogar, História, Controles, Configurações e Sair.
 *
 * Sprint 4: as opções viraram botões (toque ou clique); o teclado continua
 * funcionando (teclas 1 a 5 e ENTER para jogar), e os dois caminhos chegam ao
 * mesmo método. Pixel art: cada botão tem o seu ícone, uma faixa com os
 * ícones do jogo resume a jogabilidade e a nave flutua ao lado dos botões.
 * Rankings, histórico, conta online e volume ficam em Configurações, para o
 * menu ter poucas caixas. Sair pede confirmação (S/N).
 */
public class TelaMenu extends TelaBase {

    private static final String[] OPCOES = { "Jogar", "História", "Controles", "Configurações", "Sair" };
    /** Ícone de cada opção, na mesma ordem (null = imagem da nave). */
    private static final String[] ICONES = { null, "icone_historia", "icone_controles", "icone_opcoes", "icone_sair" };
    private static final int SAIR = 5;
    private static final float LARGURA_BOTAO = 400;
    private static final float ALTURA_BOTAO = 60;

    private boolean perguntandoSeSai;
    private float tempo;

    public TelaMenu(JogoMissaoMarte jogo) {
        super(jogo);
    }

    @Override
    public void show() {
        Gdx.app.log(JogoMissaoMarte.ETIQUETA, "TelaMenu.show()");
    }

    /** Remonta os botões conforme o estado: as 5 opções, ou Sim/Não ao sair. */
    private void montarBotoes() {
        botoes.limpar();
        if (perguntandoSeSai) {
            botoes.adicionar("sim", "Sim", 300, 140, 160, 64, true);
            botoes.adicionar("nao", "Não", 500, 140, 160, 64);
            return;
        }
        for (int i = 0; i < OPCOES.length; i++) {
            float y = 392 - i * (ALTURA_BOTAO + 12);
            botoes.adicionar(String.valueOf(i + 1), OPCOES[i], (LARGURA - LARGURA_BOTAO) / 2, y,
                    LARGURA_BOTAO, ALTURA_BOTAO, i == 0);
        }
    }

    @Override
    protected void tratarEntrada() {
        montarBotoes();
        String tocado = botaoTocado();
        if (perguntandoSeSai) {
            if (apertou(Input.Keys.S) || "sim".equals(tocado)) {
                Gdx.app.exit();
            } else if (apertou(Input.Keys.N, Input.Keys.ESCAPE) || "nao".equals(tocado)) {
                perguntandoSeSai = false;
            }
            return;
        }
        int[][] teclas = {
            { Input.Keys.NUM_1, Input.Keys.NUMPAD_1, Input.Keys.ENTER, Input.Keys.NUMPAD_ENTER },
            { Input.Keys.NUM_2, Input.Keys.NUMPAD_2 }, { Input.Keys.NUM_3, Input.Keys.NUMPAD_3 },
            { Input.Keys.NUM_4, Input.Keys.NUMPAD_4 }, { Input.Keys.NUM_5, Input.Keys.NUMPAD_5, Input.Keys.ESCAPE },
        };
        for (int opcao = 1; opcao <= OPCOES.length; opcao++) {
            if (apertou(teclas[opcao - 1]) || String.valueOf(opcao).equals(tocado)) {
                escolher(opcao);
                return;
            }
        }
    }

    /** Ponto único das opções: teclado e toque chegam aqui. */
    private void escolher(int opcao) {
        switch (opcao) {
            case 1:
                jogo.trocarTela(new TelaConfiguracao(jogo));
                break;
            case 2:
                jogo.trocarTela(TelaDeTexto.historia(jogo));
                break;
            case 3:
                jogo.trocarTela(TelaDeTexto.controles(jogo, telaDeToque()));
                break;
            case 4:
                jogo.trocarTela(new TelaConfiguracoes(jogo));
                break;
            default:
                perguntandoSeSai = true;
        }
    }

    @Override
    protected void desenhar(SpriteBatch batch, float delta) {
        tempo += delta;
        batch.begin();
        recursos.getFonteTitulo().draw(batch, "MISSÃO MARTE UNIFOR", 0, ALTURA - 70, LARGURA, Align.center, false);
        recursos.getFontePequena().draw(batch, "GRADUAÇÃO EM MARTE", 0, ALTURA - 126, LARGURA, Align.center, false);
        desenharComoJogar(batch, ALTURA - 160);
        String situacao = jogo.getConta().conectado()
                ? "Conectado como " + jogo.getConta().getNome()
                : "Modo convidado (partidas só no ranking local)";
        recursos.getFontePequena().draw(batch, situacao, 0, ALTURA - 222, LARGURA, Align.center, false);

        if (perguntandoSeSai) {
            recursos.getFonteTexto().draw(batch, "Você realmente deseja sair do jogo?", 0, 260, LARGURA, Align.center, false);
            desenharBotoes(batch);
        } else {
            desenharBotoes(batch);
            desenharIconesDosBotoes(batch);
            desenharDecoracao(batch);
            String dica = telaDeToque() ? "Toque numa opção" : "Clique numa opção  |  ENTER joga  |  ESC sai";
            recursos.getFontePequena().draw(batch, dica, 0, 26, LARGURA, Align.center, false);
        }
        batch.end();
    }

    /** O ícone de cada opção, à esquerda do texto do botão. */
    private void desenharIconesDosBotoes(SpriteBatch batch) {
        float lado = 40;
        int i = 0;
        for (BotoesDeToque.Botao b : botoes.todos()) {
            if (i >= ICONES.length) {
                break;
            }
            Texture icone = ICONES[i] == null ? recursos.getImagem('^') : recursos.getIcone(ICONES[i]);
            batch.draw(icone, b.x + 16, b.y + (b.altura - lado) / 2, lado, lado);
            i++;
        }
    }

    /** A nave flutuando à esquerda (com a chama) e o prazo "de olho" nela, à direita. */
    private void desenharDecoracao(SpriteBatch batch) {
        float lado = 112;
        float flutua = (float) Math.sin(tempo * 2) * 8;
        float naveX = 70;
        float naveY = 200 + flutua;
        Texture chama = recursos.getChama((int) (tempo * 10) % 3);
        batch.draw(chama, naveX + lado * 0.32f, naveY - lado * 0.55f, lado * 0.36f, lado * 0.72f);
        batch.draw(recursos.getNaveComDano(0), naveX, naveY, lado, lado);
        float prazoY = 214 - flutua;
        batch.draw(recursos.getImagem('R'), LARGURA - 70 - 96, prazoY, 96, 96);
        batch.draw(recursos.getImagem('L'), LARGURA - 70 - 140, 150 + flutua / 2, 48, 48);
    }

    /**
     * A jogabilidade em uma linha de ícones: [nave] pegue os [livro] e leve ao
     * [Campus] | evite [pendência] [procrastinação] [prazo] [provas] | [café] +1 falta.
     */
    private void desenharComoJogar(SpriteBatch batch, float y) {
        Object[] itens = {
            recursos.getImagem('^'), "pegue os", recursos.getImagem('L'), "e leve ao", recursos.getPlataforma(),
            "   evite", recursos.getImagem('F'), recursos.getImagem('Z'), recursos.getImagem('R'), recursos.getIcone("prova"),
            "   ", recursos.getImagem('C'), "devolve 1 falta"
        };
        BitmapFont fonte = recursos.getFontePequena();
        float lado = 32;
        float espaco = 6;
        GlyphLayout medida = new GlyphLayout();
        float largura = 0;
        for (Object item : itens) {
            if (item instanceof Texture) {
                largura += lado + espaco;
            } else {
                medida.setText(fonte, (String) item);
                largura += medida.width + espaco;
            }
        }
        float x = (LARGURA - largura) / 2;
        for (Object item : itens) {
            if (item instanceof Texture) {
                batch.draw((Texture) item, x, y - lado + 6, lado, lado);
                x += lado + espaco;
            } else {
                medida.setText(fonte, (String) item);
                fonte.draw(batch, (String) item, x, y - 4);
                x += medida.width + espaco;
            }
        }
    }

    @Override
    public void hide() {
        Gdx.app.log(JogoMissaoMarte.ETIQUETA, "TelaMenu.hide()");
    }
}
