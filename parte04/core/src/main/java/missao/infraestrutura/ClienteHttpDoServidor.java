package missao.infraestrutura;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonValue.ValueType;
import com.badlogic.gdx.utils.JsonWriter.OutputType;
import com.badlogic.gdx.utils.SerializationException;

import missao.aplicacao.online.FalhaOnline;
import missao.aplicacao.online.PartidaOnline;
import missao.aplicacao.online.PosicaoOnline;
import missao.aplicacao.online.ResultadoOnline;
import missao.aplicacao.online.ServicoOnline;
import missao.aplicacao.online.SessaoOnline;

/**
 * Implementação HTTP do {@link ServicoOnline}: fala com a API REST da parte03/servidor.
 *
 * Usa {@code HttpURLConnection}, que existe tanto no Java do desktop quanto no
 * Android (o {@code java.net.http.HttpClient} não existe no Android). O JSON é
 * lido e escrito com as classes JsonReader/JsonValue do próprio libGDX.
 *
 * Os métodos bloqueiam: chame-os fora da thread de desenho.
 */
public class ClienteHttpDoServidor implements ServicoOnline {

    private static final int TEMPO_CONEXAO_MS = 5000;
    private static final int TEMPO_RESPOSTA_MS = 10000;

    private final String endereco;

    /** @param endereco endereço já padronizado, sem barra no final (ex.: http://localhost:8080) */
    public ClienteHttpDoServidor(String endereco) {
        this.endereco = endereco;
    }

    @Override
    public void cadastrar(String nome, String senha) {
        enviar("POST", "/api/jogadores", null, credenciais(nome, senha));
    }

    @Override
    public SessaoOnline entrar(String nome, String senha) {
        JsonValue resposta = enviar("POST", "/api/sessoes", null, credenciais(nome, senha));
        String token = resposta.getString("token", null);
        if (token == null || token.isEmpty()) {
            throw respostaInesperada(null);
        }
        return new SessaoOnline(token, resposta.getString("nome", nome));
    }

    @Override
    public void sair(String token) {
        enviar("DELETE", "/api/sessoes/atual", token, null);
    }

    @Override
    public void registrarPartida(String token, ResultadoOnline r) {
        JsonValue corpo = new JsonValue(ValueType.object);
        corpo.addChild("pontuacao", new JsonValue(r.pontuacao()));
        corpo.addChild("dificuldade", new JsonValue(r.dificuldade()));
        corpo.addChild("passageirosResgatados", new JsonValue(r.passageirosResgatados()));
        corpo.addChild("movimentos", new JsonValue(r.movimentos()));
        corpo.addChild("tempoSegundos", new JsonValue(r.tempoSegundos()));
        corpo.addChild("vitoria", new JsonValue(r.vitoria()));
        enviar("POST", "/api/partidas", token, corpo);
    }

    @Override
    public List<PartidaOnline> historico(String token) {
        List<PartidaOnline> partidas = new ArrayList<>();
        for (JsonValue p : lista(enviar("GET", "/api/partidas/minhas", token, null))) {
            partidas.add(new PartidaOnline(p.getInt("pontuacao"), p.getString("dificuldade"),
                    p.getInt("passageirosResgatados"), p.getInt("movimentos"), p.getLong("tempoSegundos"),
                    p.getBoolean("vitoria"), p.getString("registradaEm", "")));
        }
        return partidas;
    }

    @Override
    public List<PosicaoOnline> ranking() {
        List<PosicaoOnline> posicoes = new ArrayList<>();
        for (JsonValue p : lista(enviar("GET", "/api/ranking", null, null))) {
            posicoes.add(new PosicaoOnline(p.getInt("posicao"), p.getString("nome"), p.getInt("melhorPontuacao")));
        }
        return posicoes;
    }

    /** Garante que a resposta é uma lista JSON (o leitor do libGDX é tolerante e aceitaria outro texto). */
    private static JsonValue lista(JsonValue resposta) {
        if (!resposta.isArray()) {
            throw respostaInesperada(null);
        }
        return resposta;
    }

    private static FalhaOnline respostaInesperada(Throwable causa) {
        return new FalhaOnline(FalhaOnline.Tipo.ERRO_DO_SERVIDOR, "Resposta inesperada do servidor.", causa);
    }

    private static JsonValue credenciais(String nome, String senha) {
        JsonValue corpo = new JsonValue(ValueType.object);
        corpo.addChild("nome", new JsonValue(nome));
        corpo.addChild("senha", new JsonValue(senha));
        return corpo;
    }

    /** Faz a requisição e devolve o JSON da resposta (objeto vazio se não houver corpo). */
    private JsonValue enviar(String metodo, String caminho, String token, JsonValue corpo) {
        HttpURLConnection conexao = null;
        try {
            conexao = (HttpURLConnection) new URL(endereco + caminho).openConnection();
            conexao.setRequestMethod(metodo);
            conexao.setConnectTimeout(TEMPO_CONEXAO_MS);
            conexao.setReadTimeout(TEMPO_RESPOSTA_MS);
            conexao.setRequestProperty("Accept", "application/json");
            if (token != null) {
                conexao.setRequestProperty("Authorization", "Bearer " + token);
            }
            if (corpo != null) {
                byte[] bytes = corpo.toJson(OutputType.json).getBytes(StandardCharsets.UTF_8);
                conexao.setDoOutput(true);
                conexao.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                try (OutputStream saida = conexao.getOutputStream()) {
                    saida.write(bytes);
                }
            }

            int status = conexao.getResponseCode();
            boolean sucesso = status >= 200 && status < 300;
            String texto = lerTudo(sucesso ? conexao.getInputStream() : conexao.getErrorStream());
            if (!sucesso) {
                throw falhaDoStatus(status, texto);
            }
            return texto.trim().isEmpty() ? new JsonValue(ValueType.object) : new JsonReader().parse(texto);
        } catch (ConnectException | UnknownHostException | SocketTimeoutException e) {
            throw new FalhaOnline(FalhaOnline.Tipo.SEM_CONEXAO,
                    "Sem conexão com o servidor (" + endereco + ").", e);
        } catch (IOException e) {
            throw new FalhaOnline(FalhaOnline.Tipo.SEM_CONEXAO,
                    "Falha de comunicação com o servidor.", e);
        } catch (SerializationException | IllegalArgumentException e) {
            throw respostaInesperada(e);
        } finally {
            if (conexao != null) {
                conexao.disconnect();
            }
        }
    }

    /** Traduz o status HTTP e a mensagem padronizada do servidor (campo "mensagem"). */
    static FalhaOnline falhaDoStatus(int status, String texto) {
        String mensagem = mensagemDoServidor(texto);
        switch (status) {
            case 400:
                return new FalhaOnline(FalhaOnline.Tipo.DADOS_INVALIDOS,
                        mensagem != null ? mensagem : "Dados inválidos.");
            case 401:
                return new FalhaOnline(FalhaOnline.Tipo.NAO_AUTORIZADO,
                        mensagem != null ? mensagem : "Não autorizado.");
            case 409:
                return new FalhaOnline(FalhaOnline.Tipo.NOME_EM_USO,
                        mensagem != null ? mensagem : "Este nome já está em uso.");
            default:
                return new FalhaOnline(FalhaOnline.Tipo.ERRO_DO_SERVIDOR,
                        "O servidor respondeu com erro " + status + ".");
        }
    }

    /** A mensagem do servidor, acrescida do primeiro campo inválido, se houver. */
    private static String mensagemDoServidor(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return null;
        }
        try {
            JsonValue erro = new JsonReader().parse(texto);
            String mensagem = erro.getString("mensagem", null);
            JsonValue campos = erro.get("campos");
            if (mensagem != null && campos != null && campos.child != null) {
                mensagem += " (" + campos.child.getString("campo", "?") + ": "
                        + campos.child.getString("problema", "?") + ")";
            }
            return mensagem;
        } catch (SerializationException e) {
            return null;
        }
    }

    private static String lerTudo(InputStream entrada) throws IOException {
        if (entrada == null) {
            return "";
        }
        try (InputStream in = entrada) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int lidos;
            while ((lidos = in.read(buffer)) != -1) {
                bytes.write(buffer, 0, lidos);
            }
            return bytes.toString(StandardCharsets.UTF_8.name());
        }
    }
}
