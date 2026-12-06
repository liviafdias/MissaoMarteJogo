package missao.telas;

import java.io.UncheckedIOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;

import missao.aplicacao.EstadoPartida;
import missao.aplicacao.Partida;
import missao.aplicacao.online.ContaOnline;
import missao.aplicacao.online.ResultadoOnline;
import missao.aplicacao.ranking.EntradaRanking;
import missao.aplicacao.ranking.Ranking;

/**
 * Resumo da partida. Em caso de vitória, mostra as estatísticas (como o
 * console) e registra a partida no ranking local.
 *
 * Se o jogador estiver conectado, envia o resultado ao servidor (vitória ou
 * derrota) sem travar a tela; a linha "Enviando..." é trocada pela resposta.
 * No modo convidado, nada é enviado.
 */
public class TelaFimDeJogo extends TelaBase {

    private final Partida partida;
    private final List<String> ultimasMensagens;
    private final List<String> linhas = new ArrayList<>();
    private final String titulo;
    private final Color corDoTitulo;
    private String situacaoOnline;

    public TelaFimDeJogo(JogoMissaoMarte jogo, Partida partida, List<String> ultimasMensagens) {
        super(jogo);
        this.partida = partida;
        this.ultimasMensagens = ultimasMensagens;

        EstadoPartida estado = partida.getEstado();
        if (estado == EstadoPartida.VITORIA) {
            titulo = "MISSÃO CONCLUÍDA!";
            corDoTitulo = Color.LIME;
            registrarVitoria();
        } else {
            titulo = estado == EstadoPartida.ABANDONADA ? "MISSÃO ABANDONADA" : "GAME OVER";
            corDoTitulo = Color.SCARLET;
        }
        enviarAoServidor();
    }

    private void enviarAoServidor() {
        ContaOnline conta = jogo.getConta();
        if (!conta.conectado()) {
            situacaoOnline = "Modo convidado: entre na conta para salvar suas partidas online.";
            return;
        }
        situacaoOnline = "Enviando a partida ao servidor...";
        String token = conta.getToken();
        ResultadoOnline resultado = ResultadoOnline.daPartida(partida);
        jogo.executarOnline(servico -> {
            servico.registrarPartida(token, resultado);
            return Boolean.TRUE;
        }, ok -> situacaoOnline = "Partida salva no servidor (" + conta.getNome() + ").",
           falha -> situacaoOnline = "Não foi salva online: " + conta.mensagemPara(falha));
    }

    private void registrarVitoria() {
        Ranking ranking = jogo.getRanking();
        Optional<EntradaRanking> recordeAnterior = ranking.melhor();

        linhas.add("Pontuação final: " + partida.getPontos() + " pontos");
        linhas.add("Movimentos efetuados: " + partida.getMovimentos());
        linhas.add("Tempo de jogo: " + partida.getTempoDeJogoSegundos() + " segundos");
        linhas.add("Passageiros resgatados: " + partida.getPassageirosResgatados());
        if (recordeAnterior.isPresent()) {
            EntradaRanking recorde = recordeAnterior.get();
            linhas.add(partida.getPontos() > recorde.pontuacao()
                    ? "Novo recorde absoluto!"
                    : "Recorde a ser batido: " + recorde.pontuacao() + " pontos (" + recorde.nome() + ")");
        }

        EntradaRanking registro = EntradaRanking.daPartida(partida, LocalDateTime.now(jogo.getRelogio()));
        try {
            if (ranking.registrar(registro)) {
                linhas.add("Você entrou no Top " + Ranking.TAMANHO + "!");
            }
        } catch (UncheckedIOException e) {
            linhas.add(e.getMessage());
        }
    }

    @Override
    protected void tratarEntrada() {
        botoes.limpar();
        botoes.adicionar("voltar", "Voltar ao menu", 330, 20, 300, 64);
        if (apertou(Input.Keys.ENTER, Input.Keys.NUMPAD_ENTER, Input.Keys.ESCAPE, Input.Keys.SPACE)
                || "voltar".equals(botaoTocado())) {
            jogo.trocarTela(new TelaMenu(jogo));
        }
    }

    @Override
    protected void desenhar(SpriteBatch batch, float delta) {
        batch.begin();
        Color corOriginal = new Color(recursos.getFonteTitulo().getColor());
        recursos.getFonteTitulo().setColor(corDoTitulo);
        recursos.getFonteTitulo().draw(batch, titulo, 0, ALTURA - 100, LARGURA, Align.center, false);
        recursos.getFonteTitulo().setColor(corOriginal);

        float y = ALTURA - 190;
        for (String mensagem : ultimasMensagens) {
            recursos.getFontePequena().draw(batch, mensagem, 0, y, LARGURA, Align.center, false);
            y -= 26;
        }

        y -= 30;
        for (String linha : linhas) {
            recursos.getFonteTexto().draw(batch, linha, 0, y, LARGURA, Align.center, false);
            y -= 40;
        }

        recursos.getFontePequena().draw(batch, situacaoOnline, 40, 125, LARGURA - 80, Align.center, true);
        desenharBotoes(batch);
        batch.end();
    }
}
