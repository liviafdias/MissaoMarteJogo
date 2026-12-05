package missao.telas;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.function.Function;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;

import missao.aplicacao.online.PartidaOnline;
import missao.aplicacao.online.ServicoOnline;

/** Partidas do jogador conectado, das mais recentes para as mais antigas. */
public class TelaHistorico extends TelaConsultaOnline<PartidaOnline> {

    private static final int LINHAS_NA_TELA = 10;
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    public TelaHistorico(JogoMissaoMarte jogo) {
        super(jogo, "MEU HISTÓRICO");
    }

    @Override
    protected String impedimento() {
        return jogo.getConta().conectado() ? null : "Entre na sua conta (opção 5 do menu) para ver o histórico.";
    }

    @Override
    protected Function<ServicoOnline, List<PartidaOnline>> busca() {
        String token = jogo.getConta().getToken(); // lido aqui, na thread de desenho
        return servico -> servico.historico(token);
    }

    @Override
    protected String textoListaVazia() {
        return "Nenhuma partida salva online ainda.";
    }

    @Override
    protected void desenharItens(SpriteBatch batch, List<PartidaOnline> itens, float y) {
        recursos.getFontePequena().draw(batch, "Jogador: " + jogo.getConta().getNome()
                + "  |  " + itens.size() + " partida(s) salva(s)", 0, y + 30, LARGURA, Align.center, false);
        y -= 20;
        int mostrar = Math.min(LINHAS_NA_TELA, itens.size());
        for (int i = 0; i < mostrar; i++) {
            PartidaOnline p = itens.get(i);
            recursos.getFontePequena().draw(batch, String.format("%s   %-8s  %-7s  %5d pts  %d resgatados  %d mov.  %ds",
                    formatarData(p.registradaEm()), p.vitoria() ? "Vitória" : "Derrota", p.dificuldade(),
                    p.pontuacao(), p.passageirosResgatados(), p.movimentos(), p.tempoSegundos()), 70, y);
            y -= 40;
        }
        if (itens.size() > mostrar) {
            recursos.getFontePequena().draw(batch, "(mostrando as " + mostrar + " mais recentes)",
                    0, y, LARGURA, Align.center, false);
        }
    }

    /** "2026-12-05T17:30:00Z" -> "05/12 14:30" no fuso do computador. */
    static String formatarData(String isoUtc) {
        try {
            return FORMATO.format(Instant.parse(isoUtc).atZone(ZoneId.systemDefault()));
        } catch (DateTimeParseException | NullPointerException e) {
            return "--/-- --:--";
        }
    }
}
