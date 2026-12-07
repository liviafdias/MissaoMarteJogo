package missao.telas;

import java.io.UncheckedIOException;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;

/**
 * Configurações: as opções que não são o jogo em si, tiradas do menu para ele
 * ter poucas caixas. Volume (sons, música e vibração), conta online, histórico,
 * rankings e apagar o ranking local (pede confirmação S/N). Cada tela aberta
 * daqui volta para cá.
 */
public class TelaConfiguracoes extends TelaBase {

    private static final String[] IDS = { "volume", "conta", "historico", "local", "global", "apagar" };
    private static final String[] ROTULOS = {
        "Volume", "Conta online", "Meu histórico", "Ranking local", "Ranking global", "Apagar ranking"
    };
    private static final String[] ICONES = {
        "icone_volume", "icone_conta", "icone_historico", "icone_ranking", "icone_global", "icone_apagar"
    };
    private static final float LARGURA_BOTAO = 360;
    private static final float ALTURA_BOTAO = 64;

    private boolean perguntandoSeApaga;
    private String aviso = "";

    public TelaConfiguracoes(JogoMissaoMarte jogo) {
        super(jogo);
    }

    private void montarBotoes() {
        botoes.limpar();
        if (perguntandoSeApaga) {
            botoes.adicionar("sim", "Sim", 300, 140, 160, 64, true);
            botoes.adicionar("nao", "Não", 500, 140, 160, 64);
            return;
        }
        for (int i = 0; i < IDS.length; i++) {
            float x = i % 2 == 0 ? 100 : 500;
            float y = 440 - (i / 2) * (ALTURA_BOTAO + 18);
            botoes.adicionar(IDS[i], ROTULOS[i], x, y, LARGURA_BOTAO, ALTURA_BOTAO);
        }
        botoes.adicionar("voltar", "Voltar", 330, 40, 300, 64, true);
    }

    @Override
    protected void tratarEntrada() {
        montarBotoes();
        String tocado = botaoTocado();
        if (perguntandoSeApaga) {
            if (apertou(Input.Keys.S) || "sim".equals(tocado)) {
                apagarRanking();
                perguntandoSeApaga = false;
            } else if (apertou(Input.Keys.N, Input.Keys.ESCAPE) || "nao".equals(tocado)) {
                aviso = "Operação cancelada.";
                perguntandoSeApaga = false;
            }
            return;
        }
        if (tocado == null) {
            if (apertou(Input.Keys.ESCAPE)) {
                jogo.trocarTela(new TelaMenu(jogo));
            }
            return;
        }
        switch (tocado) {
            case "volume":
                jogo.trocarTela(new TelaOpcoes(jogo));
                break;
            case "conta":
                jogo.trocarTela(new TelaConta(jogo));
                break;
            case "historico":
                jogo.trocarTela(new TelaHistorico(jogo));
                break;
            case "local":
                jogo.trocarTela(new TelaRanking(jogo));
                break;
            case "global":
                jogo.trocarTela(new TelaRankingGlobal(jogo));
                break;
            case "apagar":
                perguntandoSeApaga = true;
                break;
            default:
                jogo.trocarTela(new TelaMenu(jogo));
        }
    }

    private void apagarRanking() {
        try {
            jogo.getRanking().apagar();
            aviso = "Ranking local apagado!";
        } catch (UncheckedIOException e) {
            aviso = e.getMessage();
        }
    }

    @Override
    protected void desenhar(SpriteBatch batch, float delta) {
        batch.begin();
        recursos.getFonteTitulo().draw(batch, "CONFIGURAÇÕES", 0, ALTURA - 70, LARGURA, Align.center, false);
        String situacao = jogo.getConta().conectado()
                ? "Conectado como " + jogo.getConta().getNome()
                : "Modo convidado: entre na conta para salvar as partidas online";
        recursos.getFontePequena().draw(batch, situacao, 0, ALTURA - 140, LARGURA, Align.center, false);
        if (perguntandoSeApaga) {
            recursos.getFonteTexto().draw(batch, "Apagar todo o ranking local? Isso não pode ser desfeito.",
                    0, 300, LARGURA, Align.center, false);
            desenharBotoes(batch);
        } else {
            desenharBotoes(batch);
            float lado = 40;
            int i = 0;
            for (BotoesDeToque.Botao b : botoes.todos()) {
                if (i < ICONES.length) {
                    batch.draw(recursos.getIcone(ICONES[i]), b.x + 16, b.y + (b.altura - lado) / 2, lado, lado);
                }
                i++;
            }
            recursos.getFonteTexto().draw(batch, aviso, 0, 170, LARGURA, Align.center, false);
        }
        batch.end();
    }
}
