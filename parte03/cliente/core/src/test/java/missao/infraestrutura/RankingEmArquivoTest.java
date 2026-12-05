package missao.infraestrutura;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import missao.aplicacao.ranking.EntradaRanking;
import missao.dominio.Dificuldade;

/** Usa uma pasta temporária criada pelo JUnit, apagada ao fim de cada teste. */
class RankingEmArquivoTest {

    @TempDir
    Path pasta;

    @Test
    @DisplayName("Sem arquivo, o ranking começa vazio")
    void semArquivo() {
        RankingEmArquivo repositorio = new RankingEmArquivo(pasta.resolve("ranking.json"));
        assertTrue(repositorio.carregar().isEmpty());
    }

    @Test
    @DisplayName("Grava e lê de volta todos os campos")
    void gravaELe() {
        Path arquivo = pasta.resolve("ranking.json");
        EntradaRanking original = new EntradaRanking("Lívia", 63, LocalDateTime.of(2026, 12, 2, 20, 15),
                3, Dificuldade.DIFICIL, 47);

        new RankingEmArquivo(arquivo).salvar(List.of(original));
        List<EntradaRanking> lidas = new RankingEmArquivo(arquivo).carregar();

        assertEquals(List.of(original), lidas);
    }

    @Test
    @DisplayName("Nome com vírgula, aspas e chaves não corrompe o arquivo")
    void nomeComCaracteresEspeciais() {
        Path arquivo = pasta.resolve("ranking.json");
        String nome = "Silva, Ana \"Ás\" {piloto}";
        EntradaRanking original = new EntradaRanking(nome, 50, LocalDateTime.of(2026, 12, 1, 9, 0),
                4, Dificuldade.FACIL, 20);

        new RankingEmArquivo(arquivo).salvar(List.of(original));

        assertEquals(nome, new RankingEmArquivo(arquivo).carregar().get(0).nome());
    }

    @Test
    @DisplayName("Lê o formato do jogo original (name/score/passageirosColetados)")
    void leFormatoAntigo() throws IOException {
        Path arquivo = pasta.resolve("ranking.json");
        Files.writeString(arquivo, "[{\"name\":\"Antigo\",\"score\":33,\"dificuldade\":\"FACIL\","
                + "\"passageirosColetados\":4,\"dataHora\":\"2026-11-30 10:20:30\",\"tempoJogo\":77}]",
                StandardCharsets.UTF_8);

        EntradaRanking lida = new RankingEmArquivo(arquivo).carregar().get(0);

        assertEquals("Antigo", lida.nome());
        assertEquals(33, lida.pontuacao());
        assertEquals(4, lida.passageirosResgatados());
        assertEquals(Dificuldade.FACIL, lida.dificuldade());
        assertEquals(77, lida.tempoJogoSegundos());
        assertNotNull(lida.dataHora());
    }

    @Test
    @DisplayName("Arquivo com conteúdo inválido não derruba o jogo")
    void arquivoInvalido() throws IOException {
        Path arquivo = pasta.resolve("ranking.json");
        Files.writeString(arquivo, "isto não é json", StandardCharsets.UTF_8);

        assertTrue(new RankingEmArquivo(arquivo).carregar().isEmpty());
    }

    @Test
    @DisplayName("Apagar remove o arquivo")
    void apagar() {
        Path arquivo = pasta.resolve("ranking.json");
        RankingEmArquivo repositorio = new RankingEmArquivo(arquivo);
        repositorio.salvar(List.of(new EntradaRanking("A", 10, LocalDateTime.now(), 1, Dificuldade.MEDIO, 5)));
        assertTrue(Files.exists(arquivo));

        repositorio.apagar();

        assertFalse(Files.exists(arquivo));
    }
}
