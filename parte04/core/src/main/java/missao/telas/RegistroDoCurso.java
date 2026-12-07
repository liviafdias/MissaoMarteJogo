package missao.telas;

import java.io.UncheckedIOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import missao.aplicacao.Graduacao;
import missao.aplicacao.online.ContaOnline;
import missao.aplicacao.online.ResultadoOnline;
import missao.aplicacao.ranking.EntradaRanking;
import missao.aplicacao.ranking.Ranking;

/**
 * Registra o fim do curso: ranking local e, com a conta conectada, envio ao
 * servidor (sem travar a tela). Usado pela tela de fim de jogo e pelo
 * abandono da missão no ícone de menu, para os dois caminhos registrarem igual.
 */
final class RegistroDoCurso {

    private RegistroDoCurso() {
    }

    /**
     * @param avisos         recebe as frases para mostrar (recorde, Top 5, erros)
     * @param situacaoOnline recebe a situação do envio ao servidor (pode chegar depois)
     */
    static void registrar(JogoMissaoMarte jogo, Graduacao graduacao, List<String> avisos,
                          Consumer<String> situacaoOnline) {
        registrarNoRankingLocal(jogo, graduacao, avisos);
        enviarAoServidor(jogo, graduacao, situacaoOnline);
    }

    private static void registrarNoRankingLocal(JogoMissaoMarte jogo, Graduacao graduacao, List<String> avisos) {
        if (graduacao.getPontosTotais() <= 0) {
            avisos.add("Conclua ao menos um semestre para entrar no ranking.");
            return;
        }
        Ranking ranking = jogo.getRanking();
        Optional<EntradaRanking> recordeAnterior = ranking.melhor();
        if (recordeAnterior.isPresent() && graduacao.getPontosTotais() > recordeAnterior.get().pontuacao()) {
            avisos.add("Novo recorde absoluto!");
        }
        try {
            if (ranking.registrar(EntradaRanking.daGraduacao(graduacao, LocalDateTime.now(jogo.getRelogio())))) {
                avisos.add("Você entrou no Top " + Ranking.TAMANHO + " do ranking local!");
            }
        } catch (UncheckedIOException e) {
            avisos.add(e.getMessage());
        }
    }

    private static void enviarAoServidor(JogoMissaoMarte jogo, Graduacao graduacao, Consumer<String> situacaoOnline) {
        ContaOnline conta = jogo.getConta();
        if (!conta.conectado()) {
            situacaoOnline.accept("Modo convidado: entre na conta (em Configurações) para salvar suas partidas online.");
            return;
        }
        situacaoOnline.accept("Enviando o resultado ao servidor...");
        String token = conta.getToken();
        ResultadoOnline resultado = ResultadoOnline.daGraduacao(graduacao);
        jogo.executarOnline(servico -> {
            servico.registrarPartida(token, resultado);
            return Boolean.TRUE;
        }, ok -> situacaoOnline.accept("Resultado salvo no servidor (" + conta.getNome() + ")."),
           falha -> situacaoOnline.accept("Não foi salvo online: " + conta.mensagemPara(falha)));
    }
}
