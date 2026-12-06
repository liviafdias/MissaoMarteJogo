package missao.telas;

import java.util.List;
import java.util.function.Function;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import missao.aplicacao.online.PosicaoOnline;
import missao.aplicacao.online.ServicoOnline;

/** Top 10 do servidor: a melhor pontuação de cada jogador. Não precisa de login. */
public class TelaRankingGlobal extends TelaConsultaOnline<PosicaoOnline> {

    public TelaRankingGlobal(JogoMissaoMarte jogo) {
        super(jogo, "RANKING GLOBAL");
    }

    @Override
    protected Function<ServicoOnline, List<PosicaoOnline>> busca() {
        return ServicoOnline::ranking;
    }

    @Override
    protected String textoListaVazia() {
        return "Ninguém pontuou online ainda. Seja o primeiro!";
    }

    @Override
    protected void desenharItens(SpriteBatch batch, List<PosicaoOnline> itens, float y) {
        String nomeDaConta = jogo.getConta().getNome();
        for (PosicaoOnline p : itens) {
            boolean souEu = p.nome().equalsIgnoreCase(String.valueOf(nomeDaConta));
            recursos.getFonteTexto().draw(batch,
                    String.format("%2d. %-20s %6d pontos%s", p.posicao(), p.nome(), p.melhorPontuacao(),
                            souEu ? "  <- você" : ""),
                    140, y);
            y -= 46;
        }
    }
}
