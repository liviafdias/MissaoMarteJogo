package missao.servidor;

import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;

import missao.servidor.jogador.Jogador;

/** Issue #7: cadastro e login, com casos válidos e inválidos. */
class CadastroELoginTest extends TesteDaApi {

    @Autowired
    private PasswordEncoder codificador;

    @Test
    @DisplayName("Cadastro válido devolve 201 com id e nome, sem a senha")
    void cadastroValido() throws Exception {
        mvc.perform(post("/api/jogadores").contentType(MediaType.APPLICATION_JSON).content(json("Lívia", "segredo123")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("Lívia"))
                .andExpect(jsonPath("$.senha").doesNotExist())
                .andExpect(jsonPath("$.hashDaSenha").doesNotExist());
    }

    @Test
    @DisplayName("A senha é guardada como hash BCrypt, nunca em texto puro")
    void senhaGuardadaComoHash() throws Exception {
        cadastrar("Lívia", "segredo123");

        Jogador salvo = jogadores.findByNomeIgnoreCase("Lívia").orElseThrow();
        assertNotEquals("segredo123", salvo.getHashDaSenha());
        assertFalse(salvo.getHashDaSenha().contains("segredo123"));
        assertTrue(salvo.getHashDaSenha().startsWith("$2"), "formato BCrypt");
        assertTrue(codificador.matches("segredo123", salvo.getHashDaSenha()));
    }

    @Test
    @DisplayName("Nome repetido (mesmo com outra caixa) devolve 409")
    void nomeRepetido() throws Exception {
        cadastrar("Lívia", "segredo123");
        mvc.perform(post("/api/jogadores").contentType(MediaType.APPLICATION_JSON).content(json("LÍVIA", "outra123")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.mensagem").value("Este nome de jogador já está em uso."));
    }

    @Test
    @DisplayName("Nome curto e senha curta devolvem 400 com os campos inválidos")
    void dadosInvalidos() throws Exception {
        mvc.perform(post("/api/jogadores").contentType(MediaType.APPLICATION_JSON).content(json("Li", "123")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos."))
                .andExpect(jsonPath("$.campos[*].campo", hasItem("nome")))
                .andExpect(jsonPath("$.campos[*].campo", hasItem("senha")));
    }

    @Test
    @DisplayName("Nome com caracteres não permitidos devolve 400")
    void nomeComCaracteresInvalidos() throws Exception {
        mvc.perform(post("/api/jogadores").contentType(MediaType.APPLICATION_JSON).content(json("<script>", "segredo123")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos[0].campo").value("nome"));
    }

    @Test
    @DisplayName("JSON malformado devolve 400 padronizado")
    void jsonMalformado() throws Exception {
        mvc.perform(post("/api/jogadores").contentType(MediaType.APPLICATION_JSON).content("{nome:"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("Login válido devolve um token e a validade")
    void loginValido() throws Exception {
        cadastrar("Lívia", "segredo123");
        mvc.perform(post("/api/sessoes").contentType(MediaType.APPLICATION_JSON).content(json("lívia", "segredo123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isString())
                .andExpect(jsonPath("$.nome").value("Lívia"))
                .andExpect(jsonPath("$.expiraEm").isString());
    }

    @Test
    @DisplayName("Senha errada e usuário inexistente devolvem o mesmo 401")
    void loginInvalido() throws Exception {
        cadastrar("Lívia", "segredo123");
        mvc.perform(post("/api/sessoes").contentType(MediaType.APPLICATION_JSON).content(json("Lívia", "errada999")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensagem").value("Nome ou senha incorretos."));
        mvc.perform(post("/api/sessoes").contentType(MediaType.APPLICATION_JSON).content(json("Ninguem", "segredo123")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensagem").value("Nome ou senha incorretos."));
    }

    @Test
    @DisplayName("O banco guarda o hash do token, não o token")
    void tokenGuardadoComoHash() throws Exception {
        String token = cadastrarEEntrar("Lívia");
        assertTrue(sessoes.findAll().stream().noneMatch(s -> s.getHashDoToken().equals(token)));
    }
}
