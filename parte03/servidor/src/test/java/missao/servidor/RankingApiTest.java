package missao.servidor;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Issue #8: Top 10 com a maior pontuação de cada jogador. */
class RankingApiTest extends TesteDaApi {

    @Test
    @DisplayName("Ranking é público e começa vazio")
    void publicoEVazio() throws Exception {
        mvc.perform(get("/api/ranking"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("Cada jogador aparece uma vez, com sua maior pontuação; derrotas não contam")
    void maiorPontuacaoPorJogador() throws Exception {
        String livia = cadastrarEEntrar("Lívia");
        String ana = cadastrarEEntrar("Ana");
        registrarPartida(livia, 30, true);
        registrarPartida(livia, 55, true);
        registrarPartida(livia, 90, false); // derrota: não entra no ranking
        registrarPartida(ana, 40, true);

        mvc.perform(get("/api/ranking"))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].posicao").value(1))
                .andExpect(jsonPath("$[0].nome").value("Lívia"))
                .andExpect(jsonPath("$[0].melhorPontuacao").value(55))
                .andExpect(jsonPath("$[1].nome").value("Ana"))
                .andExpect(jsonPath("$[1].melhorPontuacao").value(40));
    }

    @Test
    @DisplayName("Mostra no máximo 10 jogadores")
    void limiteDeDez() throws Exception {
        for (int i = 1; i <= 12; i++) {
            String token = cadastrarEEntrar("Piloto" + i);
            registrarPartida(token, i * 5, true);
        }

        mvc.perform(get("/api/ranking"))
                .andExpect(jsonPath("$", hasSize(10)))
                .andExpect(jsonPath("$[0].nome").value("Piloto12"))
                .andExpect(jsonPath("$[9].nome").value("Piloto3"));
    }

    @Test
    @DisplayName("Empate é desempatado pelo nome, em ordem alfabética")
    void empate() throws Exception {
        String zeca = cadastrarEEntrar("Zeca");
        String bia = cadastrarEEntrar("Bia");
        registrarPartida(zeca, 50, true);
        registrarPartida(bia, 50, true);

        mvc.perform(get("/api/ranking"))
                .andExpect(jsonPath("$[0].nome").value("Bia"))
                .andExpect(jsonPath("$[1].nome").value("Zeca"));
    }
}
