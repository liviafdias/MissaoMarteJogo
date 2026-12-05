package missao.telas;

import java.time.format.DateTimeFormatter;
import java.util.List;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;

import missao.aplicacao.ranking.EntradaRanking;
import missao.aplicacao.ranking.Ranking;

/** Mostra o Top 5, lido do mesmo ranking usado pelo console. */
public class TelaRanking extends TelaBase {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public TelaRanking(JogoMissaoMarte jogo) {
        super(jogo);
    }

    @Override
    protected void tratarEntrada() {
        if (apertou(Input.Keys.ENTER, Input.Keys.NUMPAD_ENTER, Input.Keys.ESCAPE, Input.Keys.SPACE)) {
            jogo.trocarTela(new TelaMenu(jogo));
        }
    }

    @Override
    protected void desenhar(SpriteBatch batch, float delta) {
        Ranking ranking = jogo.getRanking();
        batch.begin();
        recursos.getFonteTitulo().draw(batch, "RANKING TOP " + Ranking.TAMANHO, 0, ALTURA - 90, LARGURA, Align.center, false);

        if (ranking.vazio()) {
            recursos.getFonteTexto().draw(batch, "Ranking vazio. Seja o primeiro a marcar pontos!",
                    0, ALTURA / 2, LARGURA, Align.center, false);
        } else {
            float y = ALTURA - 200;
            List<EntradaRanking> entradas = ranking.getEntradas();
            for (int i = 0; i < entradas.size(); i++) {
                EntradaRanking e = entradas.get(i);
                recursos.getFonteTexto().draw(batch,
                        String.format("%d. %s  -  %d pontos", i + 1, e.nome(), e.pontuacao()), 120, y);
                recursos.getFontePequena().draw(batch,
                        String.format("%s  |  %d resgatados  |  %ds  |  %s", e.dificuldade(),
                                e.passageirosResgatados(), e.tempoJogoSegundos(),
                                e.dataHora() == null ? "-" : e.dataHora().format(FORMATO_DATA)),
                        150, y - 30);
                y -= 80;
            }
        }

        recursos.getFontePequena().draw(batch, "ENTER volta ao menu", 0, 60, LARGURA, Align.center, false);
        batch.end();
    }
}
