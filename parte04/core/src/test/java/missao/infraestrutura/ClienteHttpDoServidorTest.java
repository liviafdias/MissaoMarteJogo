package missao.infraestrutura;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import missao.aplicacao.online.FalhaOnline;
import missao.aplicacao.online.PartidaOnline;
import missao.aplicacao.online.PosicaoOnline;
import missao.aplicacao.online.ResultadoOnline;
import missao.aplicacao.online.SessaoOnline;

/**
 * Testa o cliente HTTP contra um servidor falso (HttpServer do próprio JDK),
 * sem precisar do Spring rodando: o teste decide a resposta e confere o que o
 * jogo enviou (método, caminho, cabeçalho e corpo).
 */
class ClienteHttpDoServidorTest {

    private HttpServer servidor;
    private ClienteHttpDoServidor cliente;

    // Última requisição recebida pelo servidor falso
    private String metodo;
    private String caminho;
    private String autorizacao;
    private String corpoRecebido;

    // Próxima resposta que o servidor falso vai dar
    private int statusDaResposta = 200;
    private String corpoDaResposta = "";

    @BeforeEach
    void subirServidorFalso() throws IOException {
        servidor = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        servidor.createContext("/", this::responder);
        servidor.start();
        cliente = new ClienteHttpDoServidor("http://127.0.0.1:" + servidor.getAddress().getPort());
    }

    @AfterEach
    void derrubarServidorFalso() {
        servidor.stop(0);
    }

    private void responder(HttpExchange troca) throws IOException {
        metodo = troca.getRequestMethod();
        caminho = troca.getRequestURI().getPath();
        autorizacao = troca.getRequestHeaders().getFirst("Authorization");
        try (InputStream in = troca.getRequestBody()) {
            corpoRecebido = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        byte[] bytes = corpoDaResposta.getBytes(StandardCharsets.UTF_8);
        troca.getResponseHeaders().add("Content-Type", "application/json");
        troca.sendResponseHeaders(statusDaResposta, bytes.length == 0 ? -1 : bytes.length);
        if (bytes.length > 0) {
            try (OutputStream out = troca.getResponseBody()) {
                out.write(bytes);
            }
        }
        troca.close();
    }

    private void proximaResposta(int status, String corpo) {
        statusDaResposta = status;
        corpoDaResposta = corpo;
    }

    @Test
    @DisplayName("Cadastro envia POST /api/jogadores com nome e senha em JSON")
    void cadastro() {
        proximaResposta(201, "{\"id\":1,\"nome\":\"Lívia\"}");

        cliente.cadastrar("Lívia", "segredo123");

        assertEquals("POST", metodo);
        assertEquals("/api/jogadores", caminho);
        assertEquals("{\"nome\":\"Lívia\",\"senha\":\"segredo123\"}", corpoRecebido);
        assertNull(autorizacao);
    }

    @Test
    @DisplayName("Login devolve o token e o nome; o toString da sessão esconde o token")
    void login() {
        proximaResposta(200, "{\"token\":\"abc123\",\"nome\":\"Lívia\",\"expiraEm\":\"2026-12-06T12:00:00Z\"}");

        SessaoOnline sessao = cliente.entrar("lívia", "segredo123");

        assertEquals("/api/sessoes", caminho);
        assertEquals("abc123", sessao.token());
        assertEquals("Lívia", sessao.nome());
        assertTrue(!sessao.toString().contains("abc123"));
    }

    @Test
    @DisplayName("Aspas e barras no texto são escapadas no JSON")
    void escapaTexto() {
        proximaResposta(201, "");
        cliente.cadastrar("Ana", "a\"b\\c");
        assertEquals("{\"nome\":\"Ana\",\"senha\":\"a\\\"b\\\\c\"}", corpoRecebido);
    }

    @Test
    @DisplayName("Registrar partida envia o token no cabeçalho Authorization e todos os campos")
    void registrarPartida() {
        proximaResposta(201, "{\"id\":7}");

        cliente.registrarPartida("abc123", new ResultadoOnline(42, "MEDIO", 4, 21, 35, true));

        assertEquals("POST", metodo);
        assertEquals("/api/partidas", caminho);
        assertEquals("Bearer abc123", autorizacao);
        assertEquals("{\"pontuacao\":42,\"dificuldade\":\"MEDIO\",\"passageirosResgatados\":4,"
                + "\"movimentos\":21,\"tempoSegundos\":35,\"vitoria\":true}", corpoRecebido);
    }

    @Test
    @DisplayName("Histórico lê a lista de partidas do jogador")
    void historico() {
        proximaResposta(200, "[{\"id\":2,\"pontuacao\":10,\"dificuldade\":\"FACIL\",\"passageirosResgatados\":1,"
                + "\"movimentos\":30,\"tempoSegundos\":50,\"vitoria\":false,\"registradaEm\":\"2026-12-05T17:30:00Z\"},"
                + "{\"id\":1,\"pontuacao\":42,\"dificuldade\":\"MEDIO\",\"passageirosResgatados\":4,"
                + "\"movimentos\":21,\"tempoSegundos\":35,\"vitoria\":true,\"registradaEm\":\"2026-12-05T17:00:00Z\"}]");

        List<PartidaOnline> partidas = cliente.historico("abc123");

        assertEquals("GET", metodo);
        assertEquals("/api/partidas/minhas", caminho);
        assertEquals("Bearer abc123", autorizacao);
        assertEquals(List.of(
                new PartidaOnline(10, "FACIL", 1, 30, 50, false, "2026-12-05T17:30:00Z"),
                new PartidaOnline(42, "MEDIO", 4, 21, 35, true, "2026-12-05T17:00:00Z")), partidas);
    }

    @Test
    @DisplayName("Ranking global é lido sem token; lista vazia vira lista vazia")
    void ranking() {
        proximaResposta(200, "[{\"posicao\":1,\"nome\":\"Lívia\",\"melhorPontuacao\":55},"
                + "{\"posicao\":2,\"nome\":\"Ana\",\"melhorPontuacao\":40}]");
        assertEquals(List.of(new PosicaoOnline(1, "Lívia", 55), new PosicaoOnline(2, "Ana", 40)), cliente.ranking());
        assertEquals("/api/ranking", caminho);
        assertNull(autorizacao);

        proximaResposta(200, "[]");
        assertEquals(List.of(), cliente.ranking());
    }

    @Test
    @DisplayName("Logout envia DELETE e aceita resposta 204 sem corpo")
    void logout() {
        proximaResposta(204, "");
        cliente.sair("abc123");
        assertEquals("DELETE", metodo);
        assertEquals("/api/sessoes/atual", caminho);
        assertEquals("Bearer abc123", autorizacao);
    }

    @Test
    @DisplayName("401 vira NAO_AUTORIZADO com a mensagem do servidor")
    void naoAutorizado() {
        proximaResposta(401, "{\"status\":401,\"erro\":\"Unauthorized\",\"mensagem\":\"Nome ou senha incorretos.\"}");
        FalhaOnline falha = assertThrows(FalhaOnline.class, () -> cliente.entrar("Lívia", "errada"));
        assertEquals(FalhaOnline.Tipo.NAO_AUTORIZADO, falha.getTipo());
        assertEquals("Nome ou senha incorretos.", falha.getMessage());
    }

    @Test
    @DisplayName("409 vira NOME_EM_USO")
    void nomeEmUso() {
        proximaResposta(409, "{\"status\":409,\"mensagem\":\"Este nome de jogador já está em uso.\"}");
        FalhaOnline falha = assertThrows(FalhaOnline.class, () -> cliente.cadastrar("Lívia", "segredo123"));
        assertEquals(FalhaOnline.Tipo.NOME_EM_USO, falha.getTipo());
        assertEquals("Este nome de jogador já está em uso.", falha.getMessage());
    }

    @Test
    @DisplayName("400 mostra a mensagem e o primeiro campo inválido")
    void dadosInvalidos() {
        proximaResposta(400, "{\"status\":400,\"mensagem\":\"Dados inválidos.\","
                + "\"campos\":[{\"campo\":\"nome\",\"problema\":\"deve ter de 3 a 20 caracteres\"}]}");
        FalhaOnline falha = assertThrows(FalhaOnline.class, () -> cliente.cadastrar("Li", "segredo123"));
        assertEquals(FalhaOnline.Tipo.DADOS_INVALIDOS, falha.getTipo());
        assertEquals("Dados inválidos. (nome: deve ter de 3 a 20 caracteres)", falha.getMessage());
    }

    @Test
    @DisplayName("Erro 500 vira ERRO_DO_SERVIDOR com mensagem genérica")
    void erroInterno() {
        proximaResposta(500, "<html>erro</html>");
        FalhaOnline falha = assertThrows(FalhaOnline.class, () -> cliente.ranking());
        assertEquals(FalhaOnline.Tipo.ERRO_DO_SERVIDOR, falha.getTipo());
        assertEquals("O servidor respondeu com erro 500.", falha.getMessage());
    }

    @Test
    @DisplayName("Resposta que não é JSON vira ERRO_DO_SERVIDOR")
    void respostaInvalida() {
        proximaResposta(200, "isto não é json [");
        FalhaOnline falha = assertThrows(FalhaOnline.class, () -> cliente.ranking());
        assertEquals(FalhaOnline.Tipo.ERRO_DO_SERVIDOR, falha.getTipo());
    }

    @Test
    @DisplayName("Servidor desligado vira SEM_CONEXAO")
    void semConexao() throws IOException {
        int portaLivre;
        try (ServerSocket socket = new ServerSocket(0)) {
            portaLivre = socket.getLocalPort();
        }
        ClienteHttpDoServidor semServidor = new ClienteHttpDoServidor("http://127.0.0.1:" + portaLivre);
        FalhaOnline falha = assertThrows(FalhaOnline.class, semServidor::ranking);
        assertEquals(FalhaOnline.Tipo.SEM_CONEXAO, falha.getTipo());
        assertTrue(falha.getMessage().startsWith("Sem conexão com o servidor"));
    }
}
