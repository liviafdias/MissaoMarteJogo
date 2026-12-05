package missao.servidor;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

import missao.servidor.autenticacao.SessaoRepositorio;
import missao.servidor.jogador.JogadorRepositorio;
import missao.servidor.partida.PartidaRepositorio;

/**
 * Base dos testes da API: sobe o servidor com um banco H2 em memória e usa o
 * MockMvc para simular requisições HTTP. Cada teste começa com o banco vazio.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:testes;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
public abstract class TesteDaApi {

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected JogadorRepositorio jogadores;

    @Autowired
    protected SessaoRepositorio sessoes;

    @Autowired
    protected PartidaRepositorio partidas;

    @BeforeEach
    void limparBanco() {
        partidas.deleteAll();
        sessoes.deleteAll();
        jogadores.deleteAll();
    }

    protected static String json(String nome, String senha) {
        return "{\"nome\":\"" + nome + "\",\"senha\":\"" + senha + "\"}";
    }

    protected void cadastrar(String nome, String senha) throws Exception {
        mvc.perform(post("/api/jogadores").contentType(MediaType.APPLICATION_JSON).content(json(nome, senha)))
                .andExpect(status().isCreated());
    }

    /** Faz login e devolve o token. */
    protected String entrar(String nome, String senha) throws Exception {
        String corpo = mvc.perform(post("/api/sessoes").contentType(MediaType.APPLICATION_JSON).content(json(nome, senha)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(corpo, "$.token");
    }

    protected String cadastrarEEntrar(String nome) throws Exception {
        cadastrar(nome, "segredo123");
        return entrar(nome, "segredo123");
    }

    protected static String partida(int pontuacao, boolean vitoria) {
        return "{\"pontuacao\":" + pontuacao + ",\"dificuldade\":\"MEDIO\",\"passageirosResgatados\":4,"
                + "\"movimentos\":21,\"tempoSegundos\":35,\"vitoria\":" + vitoria + "}";
    }

    protected void registrarPartida(String token, int pontuacao, boolean vitoria) throws Exception {
        mvc.perform(post("/api/partidas").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(partida(pontuacao, vitoria)))
                .andExpect(status().isCreated());
    }
}
