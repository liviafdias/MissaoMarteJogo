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
import missao.aplicacao.Graduacao;
import missao.aplicacao.Partida;
import missao.aplicacao.online.ContaOnline;
import missao.aplicacao.online.ResultadoOnline;
import missao.aplicacao.ranking.EntradaRanking;
import missao.aplicacao.ranking.Ranking;
import missao.dominio.GradeDoCurso;

/**
 * Fim de um semestre ou do curso (fase 7, "Graduação em Marte").
 *
 * Três situações, decididas pela Graduacao (a tela só mostra):
 *  - semestre concluído: mostra o resumo e segue para o próximo semestre;
 *  - Formatura (último semestre concluído) ou fim do curso (derrota ou trancamento):
 *    mostra o total, registra no ranking local e, com a conta conectada,
 *    envia ao servidor sem travar a tela.
 */
public class TelaFimDeJogo extends TelaBase {

    private final Graduacao graduacao;
    private final List<String> ultimasMensagens;
    private final List<String> linhas = new ArrayList<>();
    private final String titulo;
    private final Color corDoTitulo;
    private String situacaoOnline = "";

    /** Fim da partida de um semestre. */
    public TelaFimDeJogo(JogoMissaoMarte jogo, Graduacao graduacao, Partida partida, List<String> ultimasMensagens) {
        super(jogo);
        this.graduacao = graduacao;
        this.ultimasMensagens = ultimasMensagens;

        String nomeDoSemestre = graduacao.getSemestre().nome();
        graduacao.concluirSemestre(partida);
        EstadoPartida estado = partida.getEstado();

        linhas.add("Pontos no semestre: " + partida.getPontos()
                + "   |   Movimentos: " + partida.getMovimentos()
                + "   |   Tempo: " + partida.getTempoDeJogoSegundos() + " s");
        linhas.add("Disciplinas entregues: " + partida.getPassageirosResgatados());

        if (graduacao.getSituacao() == Graduacao.Situacao.FORMADA) {
            titulo = "FORMATURA!";
            corDoTitulo = Color.GOLD;
            linhas.add("Você concluiu os " + GradeDoCurso.quantidadeDeSemestres() + " semestres da Graduação em Marte!");
            encerrarCurso();
        } else if (estado == EstadoPartida.VITORIA) {
            titulo = nomeDoSemestre.toUpperCase() + " CONCLUÍDO!";
            corDoTitulo = Color.LIME;
            linhas.add("+" + partida.getPontos() + " pontos  (total do curso: " + graduacao.getPontosTotais() + ")");
            linhas.add("Próximo: " + graduacao.getSemestre().nome());
        } else {
            titulo = motivo(estado);
            corDoTitulo = Color.SCARLET;
            linhas.add("O " + nomeDoSemestre + " não foi concluído: os pontos dele não entram no total.");
            encerrarCurso();
        }
    }

    /** Curso trancado entre semestres (sem partida em andamento). */
    public TelaFimDeJogo(JogoMissaoMarte jogo, Graduacao graduacao) {
        super(jogo);
        this.graduacao = graduacao;
        this.ultimasMensagens = List.of();
        titulo = "CURSO TRANCADO";
        corDoTitulo = Color.SCARLET;
        encerrarCurso();
    }

    private static String motivo(EstadoPartida estado) {
        switch (estado) {
            case DERROTA_SEM_VIDAS:
                return "REPROVADO POR FALTAS";
            case DERROTA_SEM_PONTOS:
                return "SEM CRÉDITOS";
            case DERROTA_SEM_COMBUSTIVEL:
                return "COMBUSTÍVEL ESGOTADO";
            default:
                return "CURSO TRANCADO";
        }
    }

    /** Resumo final, ranking local e envio ao servidor. */
    private void encerrarCurso() {
        linhas.add("Semestres concluídos: " + graduacao.getSemestresConcluidos() + " de 8"
                + "   |   Modo: " + graduacao.getModo());
        linhas.add("TOTAL DO CURSO: " + graduacao.getPontosTotais() + " pontos");
        registrarNoRankingLocal();
        enviarAoServidor();
    }

    private void registrarNoRankingLocal() {
        if (graduacao.getPontosTotais() <= 0) {
            linhas.add("Conclua ao menos um semestre para entrar no ranking.");
            return;
        }
        Ranking ranking = jogo.getRanking();
        Optional<EntradaRanking> recordeAnterior = ranking.melhor();
        if (recordeAnterior.isPresent() && graduacao.getPontosTotais() > recordeAnterior.get().pontuacao()) {
            linhas.add("Novo recorde absoluto!");
        }
        try {
            if (ranking.registrar(EntradaRanking.daGraduacao(graduacao, LocalDateTime.now(jogo.getRelogio())))) {
                linhas.add("Você entrou no Top " + Ranking.TAMANHO + "!");
            }
        } catch (UncheckedIOException e) {
            linhas.add(e.getMessage());
        }
    }

    private void enviarAoServidor() {
        ContaOnline conta = jogo.getConta();
        if (!conta.conectado()) {
            situacaoOnline = "Modo convidado: entre na conta para salvar suas partidas online.";
            return;
        }
        situacaoOnline = "Enviando o resultado ao servidor...";
        String token = conta.getToken();
        ResultadoOnline resultado = ResultadoOnline.daGraduacao(graduacao);
        jogo.executarOnline(servico -> {
            servico.registrarPartida(token, resultado);
            return Boolean.TRUE;
        }, ok -> situacaoOnline = "Resultado salvo no servidor (" + conta.getNome() + ").",
           falha -> situacaoOnline = "Não foi salvo online: " + conta.mensagemPara(falha));
    }

    @Override
    protected void tratarEntrada() {
        botoes.limpar();
        String rotulo = graduacao.terminou() ? "Voltar ao menu" : "Próximo semestre";
        botoes.adicionar("seguir", rotulo, 330, 20, 300, 64, !graduacao.terminou());
        if (apertou(Input.Keys.ENTER, Input.Keys.NUMPAD_ENTER, Input.Keys.ESCAPE, Input.Keys.SPACE)
                || "seguir".equals(botaoTocado())) {
            if (graduacao.terminou()) {
                jogo.trocarTela(new TelaMenu(jogo));
            } else {
                jogo.trocarTela(new TelaObjetivoDoSemestre(jogo, graduacao));
            }
        }
    }

    @Override
    protected void desenhar(SpriteBatch batch, float delta) {
        batch.begin();
        Color corOriginal = new Color(recursos.getFonteTitulo().getColor());
        recursos.getFonteTitulo().setColor(corDoTitulo);
        recursos.getFonteTitulo().draw(batch, titulo, 0, ALTURA - 90, LARGURA, Align.center, false);
        recursos.getFonteTitulo().setColor(corOriginal);

        float y = ALTURA - 170;
        for (String mensagem : ultimasMensagens) {
            recursos.getFontePequena().draw(batch, mensagem, 0, y, LARGURA, Align.center, false);
            y -= 26;
        }

        y -= 24;
        for (String linha : linhas) {
            recursos.getFonteTexto().draw(batch, linha, 40, y, LARGURA - 80, Align.center, false);
            y -= 38;
        }

        recursos.getFontePequena().draw(batch, situacaoOnline, 40, 125, LARGURA - 80, Align.center, true);
        desenharBotoes(batch);
        batch.end();
    }
}
