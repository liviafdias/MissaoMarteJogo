package missao.console;

import java.io.PrintStream;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import missao.aplicacao.Partida;
import missao.aplicacao.ranking.EntradaRanking;
import missao.aplicacao.ranking.Ranking;
import missao.dominio.Dificuldade;
import missao.dominio.ElementoEspacial;
import missao.dominio.Mapa;
import missao.dominio.Missao;
import missao.dominio.Nave;
import missao.dominio.Passageiro;

/**
 * Tudo o que aparece no terminal: menu, instruções, legenda, mapa, status,
 * estatísticas, ranking e mensagens. Não lê o teclado.
 *
 * Na Sprint 2, o libGDX terá suas próprias telas e entrada: o que é
 * reaproveitado é a camada de aplicação (Partida, Comando, ResultadoTurno).
 */
public class TelaConsole {

    private static final String LINHA = "================================================================";
    private static final char SIMBOLO_BASE = 'L';
    private static final char SIMBOLO_VAZIO = '.';
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final PrintStream out;

    public TelaConsole(PrintStream out) {
        this.out = out;
    }

    public void mostrarMenu() {
        out.println(LINHA);
        out.println("           MISSÃO MARTE UNIFOR - MENU PRINCIPAL");
        out.println(LINHA);
        out.println("1. Nova missão");
        out.println("2. Ranking");
        out.println("3. Apagar ranking");
        out.println("4. Sair");
        out.println(LINHA);
    }

    public void mostrarInstrucoes() {
        out.println();
        out.println("Bem-vindo à Missão Marte Unifor! Sua nave foi selecionada para uma");
        out.println("expedição de resgate e pesquisa na superfície marciana.");
        out.println();
        out.println("Objetivo:");
        out.println(" - Encontrar e embarcar todos os passageiros");
        out.println(" - Evitar colisões com asteroides e inimigos");
        out.println(" - Voltar à plataforma de pouso (0,0) para concluir");
        out.println(" - Manter a pontuação acima de zero");
        out.println();
        out.println("Comandos:");
        out.println(" - w/s/a/d: mover a nave (cada movimento custa 1 ponto)");
        out.println(" - c: embarcar passageiro na posição atual");
        out.println(" - q: abandonar a missão");
        out.println();
    }

    /** Legenda montada a partir dos elementos da missão: cada um informa símbolo e descrição. */
    public void mostrarLegenda(Missao missao) {
        Map<Character, String> legenda = new LinkedHashMap<>();
        for (ElementoEspacial elemento : missao.getElementos()) {
            legenda.putIfAbsent(elemento.getSimbolo(), elemento.getDescricao());
        }
        legenda.put(SIMBOLO_BASE, "Plataforma de pouso");
        legenda.put(SIMBOLO_VAZIO, "Vazio");

        out.println("Legenda:");
        for (Map.Entry<Character, String> item : legenda.entrySet()) {
            out.printf(" - %c = %s%n", item.getKey(), item.getValue());
        }
        out.println();
    }

    public void mostrarConfiguracao(Dificuldade dificuldade, Mapa mapa) {
        out.println();
        out.printf("Dificuldade: %s | Mapa: %d a %d | Pontos iniciais: %d | Vidas: %d%n",
                dificuldade, mapa.getMin(), mapa.getMax(),
                dificuldade.getPontosIniciais(), dificuldade.getVidas());
        out.println(LINHA);
    }

    public void desenharMapa(Missao missao) {
        Mapa mapa = missao.getMapa();
        out.println();
        out.println("======================== MAPA DA MISSÃO ========================");
        out.print("    ");
        for (int x = mapa.getMin(); x <= mapa.getMax(); x++) {
            out.printf(" %2d", x);
        }
        out.println();
        out.print("    ");
        for (int x = mapa.getMin(); x <= mapa.getMax(); x++) {
            out.print(" __");
        }
        out.println();

        for (int y = mapa.getMin(); y <= mapa.getMax(); y++) {
            out.printf("%3d|", y);
            for (int x = mapa.getMin(); x <= mapa.getMax(); x++) {
                out.printf(" %2c", simboloDaCasa(missao, x, y));
            }
            out.println();
        }
        mostrarResumoDePassageiros(missao);
    }

    /** Polimorfismo no lugar de uma cadeia de instanceof. */
    private char simboloDaCasa(Missao missao, int x, int y) {
        ElementoEspacial elemento = missao.elementoEm(x, y);
        if (elemento != null) {
            return elemento.getSimbolo();
        }
        if (missao.getMapa().ehBase(x, y)) {
            return SIMBOLO_BASE;
        }
        return SIMBOLO_VAZIO;
    }

    /** Mostra quantos passageiros de cada tipo faltam, sem entregar as coordenadas. */
    private void mostrarResumoDePassageiros(Missao missao) {
        if (missao.todosEmbarcados()) {
            out.println("Todos os passageiros foram resgatados. Retorne à plataforma de pouso (0,0)!");
            return;
        }
        Map<String, Integer> contagem = new LinkedHashMap<>();
        for (Passageiro p : missao.getPassageiros()) {
            contagem.merge(p.getTipo(), 1, Integer::sum);
        }
        StringBuilder resumo = new StringBuilder("A resgatar: ");
        boolean primeiro = true;
        for (Map.Entry<String, Integer> entrada : contagem.entrySet()) {
            if (!primeiro) {
                resumo.append(" | ");
            }
            resumo.append(entrada.getValue()).append("x ").append(entrada.getKey());
            primeiro = false;
        }
        out.println(resumo);
    }

    public void mostrarStatus(Partida partida) {
        Missao missao = partida.getMissao();
        Nave nave = missao.getNave();
        out.printf("Piloto: %s | Nave em (%d,%d) | Pontos: %d | A bordo: %d/%d | Restantes: %d | Vidas: %d%n",
                partida.getPiloto(), nave.getX(), nave.getY(), partida.getPontos(),
                nave.getQuantidadeEmbarcada(), nave.getCapacidade(),
                missao.getPassageiros().size(), nave.getVidas());
    }

    /** Resumo exibido ao vencer, com o recorde que existia antes desta partida. */
    public void mostrarEstatisticas(Partida partida, Optional<EntradaRanking> recordeAnterior) {
        out.println();
        out.println(LINHA);
        out.println("Estatísticas da partida:");
        out.printf(" - Pontuação final: %d pontos%n", partida.getPontos());
        out.printf(" - Movimentos efetuados: %d%n", partida.getMovimentos());
        out.printf(" - Tempo de jogo: %d segundos%n", partida.getTempoDeJogoSegundos());
        out.printf(" - Passageiros resgatados: %d%n", partida.getPassageirosResgatados());
        if (recordeAnterior.isPresent()) {
            EntradaRanking recorde = recordeAnterior.get();
            if (partida.getPontos() > recorde.pontuacao()) {
                out.println(" - Novo recorde absoluto!");
            } else {
                out.printf(" - Recorde a ser batido: %d pontos (Piloto: %s)%n",
                        recorde.pontuacao(), recorde.nome());
            }
        }
        out.println(LINHA);
    }

    public void mostrarRanking(Ranking ranking) {
        out.println();
        if (ranking.vazio()) {
            out.println("Ranking vazio. Seja o primeiro a marcar pontos!");
            return;
        }
        out.println("Ranking Top " + Ranking.TAMANHO + ":");
        List<EntradaRanking> entradas = ranking.getEntradas();
        for (int i = 0; i < entradas.size(); i++) {
            EntradaRanking e = entradas.get(i);
            out.printf("%d. %-15s %3d pontos | %-7s | %d resgatados | %3ds | %s%n",
                    i + 1, e.nome(), e.pontuacao(), e.dificuldade(),
                    e.passageirosResgatados(), e.tempoJogoSegundos(),
                    e.dataHora() == null ? "-" : e.dataHora().format(FORMATO_DATA));
        }
    }

    public void mostrarMensagem(String mensagem) {
        out.println(mensagem);
    }

    public void mostrarErro(String mensagem) {
        out.println("[!] " + mensagem);
    }

    public void linhaEmBranco() {
        out.println();
    }
}
