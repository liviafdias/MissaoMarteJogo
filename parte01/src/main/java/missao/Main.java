package missao;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.Charset;
import java.nio.file.Paths;
import java.time.Clock;
import java.util.Random;
import java.util.Scanner;

import missao.aplicacao.GeradorDeMissao;
import missao.aplicacao.ranking.Ranking;
import missao.console.EntradaConsole;
import missao.console.JogoConsole;
import missao.console.MenuPrincipal;
import missao.console.TelaConsole;
import missao.infraestrutura.RankingEmArquivo;

/**
 * Ponto de entrada. Apenas monta as dependências e entrega o controle ao
 * menu: nenhuma regra de jogo, desenho ou persistência aqui.
 */
public class Main {

    private static final String ARQUIVO_RANKING = "ranking.json";

    public static void main(String[] args) {
        // Usa a codificação do próprio terminal (no Windows, normalmente cp850),
        // para que acentos digitados e exibidos fiquem corretos.
        Charset charset = System.console() != null ? System.console().charset() : Charset.defaultCharset();
        PrintStream out = new PrintStream(new FileOutputStream(FileDescriptor.out), true, charset);

        try (Scanner scanner = new Scanner(System.in, charset)) {
            Random random = new Random();
            Clock relogio = Clock.systemDefaultZone();

            EntradaConsole entrada = new EntradaConsole(scanner, out);
            TelaConsole tela = new TelaConsole(out);
            JogoConsole jogo = new JogoConsole(entrada, tela);
            GeradorDeMissao gerador = new GeradorDeMissao(random);
            Ranking ranking = new Ranking(new RankingEmArquivo(Paths.get(ARQUIVO_RANKING)));

            new MenuPrincipal(entrada, tela, jogo, gerador, ranking, random, relogio).executar();
        }
    }
}
