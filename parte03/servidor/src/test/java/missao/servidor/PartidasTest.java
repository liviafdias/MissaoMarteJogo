package missao.servidor;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import missao.servidor.autenticacao.Sessao;

/** Issue #8: registro de partidas, histórico isolado por jogador e proteção por token. */
class PartidasTest extends TesteDaApi {

    @Test
    @DisplayName("Registrar partida sem token devolve 401")
    void semToken() throws Exception {
        mvc.perform(post("/api/partidas").contentType(MediaType.APPLICATION_JSON).content(partida(40, true)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensagem").value("Token ausente, inválido ou expirado."));
    }

    @Test
    @DisplayName("Token inventado devolve 401")
    void tokenInvalido() throws Exception {
        mvc.perform(get("/api/partidas/minhas").header("Authorization", "Bearer token-inventado"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Partida registrada aparece no histórico do jogador")
    void registrarEConsultar() throws Exception {
        String token = cadastrarEEntrar("Lívia");

        mvc.perform(post("/api/partidas").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(partida(42, true)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.pontuacao").value(42))
                .andExpect(jsonPath("$.dificuldade").value("MEDIO"))
                .andExpect(jsonPath("$.vitoria").value(true));

        mvc.perform(get("/api/partidas/minhas").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].pontuacao").value(42));
    }

    @Test
    @DisplayName("Cada jogador vê só o próprio histórico")
    void historicoIsolado() throws Exception {
        String tokenLivia = cadastrarEEntrar("Lívia");
        String tokenAna = cadastrarEEntrar("Ana");
        registrarPartida(tokenLivia, 50, true);
        registrarPartida(tokenLivia, 10, false);
        registrarPartida(tokenAna, 30, true);

        mvc.perform(get("/api/partidas/minhas").header("Authorization", "Bearer " + tokenLivia))
                .andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(get("/api/partidas/minhas").header("Authorization", "Bearer " + tokenAna))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].pontuacao").value(30));
    }

    @Test
    @DisplayName("Dados inválidos da partida devolvem 400")
    void partidaInvalida() throws Exception {
        String token = cadastrarEEntrar("Lívia");
        String semPontuacao = "{\"dificuldade\":\"MEDIO\",\"passageirosResgatados\":1,"
                + "\"movimentos\":3,\"tempoSegundos\":5,\"vitoria\":true}";
        mvc.perform(post("/api/partidas").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(semPontuacao))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos[0].campo").value("pontuacao"));

        String dificuldadeInexistente = partida(10, true).replace("MEDIO", "IMPOSSIVEL");
        mvc.perform(post("/api/partidas").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(dificuldadeInexistente))
                .andExpect(status().isBadRequest());

        String movimentosNegativos = partida(10, true).replace("\"movimentos\":21", "\"movimentos\":-1");
        mvc.perform(post("/api/partidas").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(movimentosNegativos))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos[0].campo").value("movimentos"));
    }

    @Test
    @DisplayName("Depois do logout, o token deixa de valer")
    void logout() throws Exception {
        String token = cadastrarEEntrar("Lívia");

        mvc.perform(delete("/api/sessoes/atual").header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/partidas/minhas").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Token expirado devolve 401")
    void tokenExpirado() throws Exception {
        String token = cadastrarEEntrar("Lívia");
        Sessao sessao = sessoes.findAll().get(0);
        sessao.setExpiraEm(Instant.now().minusSeconds(60));
        sessoes.save(sessao);

        mvc.perform(get("/api/partidas/minhas").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }
}
