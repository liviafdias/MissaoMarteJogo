package missao.telas;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;

import missao.aplicacao.Graduacao;
import missao.aplicacao.ModoDeJogo;
import missao.dominio.Semestre;

/**
 * Anúncio do semestre (fase 7): antes de cada nível, mostra o objetivo, o
 * valor dos livros, a capacidade da nave, os inimigos, as faltas e, no modo
 * Contra o tempo, os segundos de combustível.
 *
 * Só mostra dados do Semestre e da Graduacao; não decide nada.
 */
public class TelaObjetivoDoSemestre extends TelaBase {

    private final Graduacao graduacao;

    public TelaObjetivoDoSemestre(JogoMissaoMarte jogo, Graduacao graduacao) {
        super(jogo);
        this.graduacao = graduacao;
    }

    @Override
    protected void tratarEntrada() {
        botoes.limpar();
        botoes.adicionar("trancar", "Trancar o curso", 170, 40, 300, 64);
        botoes.adicionar("decolar", "Decolar", 490, 40, 300, 64, true);
        String tocado = botaoTocado();
        if (apertou(Input.Keys.ENTER, Input.Keys.NUMPAD_ENTER, Input.Keys.SPACE) || "decolar".equals(tocado)) {
            jogo.trocarTela(new TelaPartida(jogo, graduacao, graduacao.iniciarSemestre()));
        } else if (apertou(Input.Keys.ESCAPE) || "trancar".equals(tocado)) {
            graduacao.trancar();
            jogo.trocarTela(new TelaFimDeJogo(jogo, graduacao));
        }
    }

    @Override
    protected void desenhar(SpriteBatch batch, float delta) {
        Semestre semestre = graduacao.getSemestre();
        batch.begin();
        recursos.getFonteTitulo().draw(batch, semestre.nome().toUpperCase(), 0, ALTURA - 80, LARGURA, Align.center, false);
        recursos.getFontePequena().draw(batch, "Modo " + graduacao.getModo() + "  |  Piloto: " + graduacao.getPiloto()
                + "  |  Pontos acumulados: " + graduacao.getPontosTotais(), 0, ALTURA - 140, LARGURA, Align.center, false);

        float y = ALTURA - 210;
        recursos.getFonteTexto().draw(batch, "Leve as " + Semestre.DISCIPLINAS + " disciplinas ao Campus (0,0).",
                0, y, LARGURA, Align.center, false);
        y -= 50;
        recursos.getFonteTexto().draw(batch, "Cada livro vale " + semestre.valorDoLivro() + " pontos. Sua nave leva "
                + semestre.capacidade() + " por vez.", 0, y, LARGURA, Align.center, false);
        y -= 50;
        recursos.getFonteTexto().draw(batch, "Inimigos: " + semestre.inimigos() + "   |   Faltas permitidas: "
                + Semestre.FALTAS + "   |   Créditos: " + Semestre.CREDITOS_INICIAIS, 0, y, LARGURA, Align.center, false);
        y -= 44;
        // Fase 7.6: os desafios novos são anunciados antes de começar
        if (semestre.perseguidores() > 0) {
            recursos.getFontePequena().draw(batch, "Época de avaliação: " + semestre.perseguidores()
                    + (semestre.perseguidores() == 1 ? " caneta vermelha persegue" : " canetas vermelhas perseguem")
                    + " a nave (a cada 3 turnos).", 0, y, LARGURA, Align.center, false);
            y -= 30;
        }
        if (semestre.meteoros() > 0) {
            recursos.getFontePequena().draw(batch, "Semana de provas: casas marcadas com ! são atingidas no turno seguinte.",
                    0, y, LARGURA, Align.center, false);
            y -= 30;
        }
        y -= 16;
        if (graduacao.getModo() == ModoDeJogo.CONTRA_O_TEMPO) {
            Color original = new Color(recursos.getFonteTexto().getColor());
            recursos.getFonteTexto().setColor(Paleta.BORDA_MAPA);
            recursos.getFonteTexto().draw(batch, "Há " + semestre.combustivelSegundos() + " segundos de combustível.",
                    0, y, LARGURA, Align.center, false);
            recursos.getFonteTexto().setColor(original);
        }
        recursos.getFontePequena().draw(batch, "Cada movimento custa 1 crédito; atravessar a borda é grátis. "
                + "Os pontos dos livros entram ao desembarcar no Campus.", 40, 165, LARGURA - 80, Align.center, true);
        desenharBotoes(batch);
        batch.end();
    }
}
