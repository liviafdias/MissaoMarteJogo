package missao.console;

import java.io.UncheckedIOException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

import missao.aplicacao.EstadoPartida;
import missao.aplicacao.GeradorDeMissao;
import missao.aplicacao.Partida;
import missao.aplicacao.ranking.EntradaRanking;
import missao.aplicacao.ranking.Ranking;
import missao.dominio.Dificuldade;
import missao.dominio.Mapa;
import missao.dominio.Missao;

/**
 * Menu interativo: nova missão, ranking, apagar ranking e sair.
 *
 * Todas as dependências chegam pelo construtor (montadas no Main), em vez
 * de serem criadas aqui dentro: o menu não sabe como o cenário é gerado
 * nem como a partida é desenhada.
 */
public class MenuPrincipal {

    private final EntradaConsole entrada;
    private final TelaConsole tela;
    private final JogoConsole jogo;
    private final GeradorDeMissao gerador;
    private final Ranking ranking;
    private final Random random;
    private final Clock relogio;

    public MenuPrincipal(EntradaConsole entrada, TelaConsole tela, JogoConsole jogo,
                         GeradorDeMissao gerador, Ranking ranking, Random random, Clock relogio) {
        this.entrada = entrada;
        this.tela = tela;
        this.jogo = jogo;
        this.gerador = gerador;
        this.ranking = ranking;
        this.random = random;
        this.relogio = relogio;
    }

    public void executar() {
        boolean executando = true;
        while (executando) {
            tela.mostrarMenu();
            char opcao = entrada.lerTecla("Escolha uma opção: ");
            if (entrada.entradaEncerrada()) {
                tela.mostrarMensagem("Entrada encerrada. Obrigado por jogar!");
                return;
            }
            switch (opcao) {
                case '1':
                    iniciarNovaMissao();
                    break;
                case '2':
                    tela.mostrarRanking(ranking);
                    break;
                case '3':
                    apagarRanking();
                    break;
                case '4':
                    executando = !confirmarSaida();
                    break;
                case '\0':
                    break;
                default:
                    tela.mostrarErro("Opção inválida. Escolha 1, 2, 3 ou 4.");
            }
            tela.linhaEmBranco();
        }
    }

    private void iniciarNovaMissao() {
        tela.mostrarInstrucoes();

        String piloto = entrada.lerNome("Nome do piloto (Enter para anônimo): ", "Piloto Anônimo");
        Mapa mapa = entrada.lerMapa();
        Dificuldade dificuldade = entrada.lerDificuldade();
        tela.mostrarConfiguracao(dificuldade, mapa);

        Missao missao;
        try {
            missao = gerador.gerar(mapa, dificuldade);
        } catch (IllegalArgumentException | IllegalStateException e) {
            tela.mostrarErro(e.getMessage());
            return;
        }
        tela.mostrarLegenda(missao);

        Partida partida = new Partida(missao, dificuldade, piloto, random, relogio);
        jogo.jogar(partida);

        if (partida.getEstado() == EstadoPartida.VITORIA) {
            registrarVitoria(partida);
        }
        tela.mostrarRanking(ranking);
    }

    private void registrarVitoria(Partida partida) {
        Optional<EntradaRanking> recordeAnterior = ranking.melhor();
        tela.mostrarEstatisticas(partida, recordeAnterior);

        EntradaRanking registro = EntradaRanking.daPartida(partida, LocalDateTime.now(relogio));
        try {
            if (ranking.registrar(registro)) {
                tela.mostrarMensagem("Novo recorde! Você entrou no Top " + Ranking.TAMANHO + ".");
            }
        } catch (UncheckedIOException e) {
            tela.mostrarErro(e.getMessage());
        }
    }

    /** Pede confirmação antes de encerrar; devolve true se o jogador confirmou. */
    private boolean confirmarSaida() {
        if (!entrada.lerConfirmacao("Você realmente deseja sair do jogo? (s/n): ")) {
            tela.mostrarMensagem("Operação cancelada.");
            return false;
        }
        tela.mostrarMensagem("Encerrando o jogo Missão Marte Unifor...");
        return true;
    }

    private void apagarRanking() {
        if (!entrada.lerConfirmacao("Você realmente deseja apagar o histórico de ranking? (s/n): ")) {
            tela.mostrarMensagem("Operação cancelada.");
            return;
        }
        try {
            ranking.apagar();
            tela.mostrarMensagem("Histórico de ranking apagado!");
        } catch (UncheckedIOException e) {
            tela.mostrarErro(e.getMessage());
        }
    }
}
