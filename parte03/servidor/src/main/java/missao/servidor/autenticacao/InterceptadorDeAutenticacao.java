package missao.servidor.autenticacao;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import missao.servidor.jogador.Jogador;

/**
 * Executa antes dos controllers das rotas protegidas (ver ConfiguracaoWeb):
 * lê o cabeçalho "Authorization: Bearer <token>", valida e guarda o jogador
 * na requisição. Sem token válido, a requisição para aqui com 401.
 */
@Component
public class InterceptadorDeAutenticacao implements HandlerInterceptor {

    public static final String ATRIBUTO_JOGADOR = "jogadorAutenticado";
    public static final String ATRIBUTO_TOKEN = "tokenDaSessao";
    private static final String PREFIXO = "Bearer ";

    private final ServicoDeAutenticacao autenticacao;

    public InterceptadorDeAutenticacao(ServicoDeAutenticacao autenticacao) {
        this.autenticacao = autenticacao;
    }

    @Override
    public boolean preHandle(HttpServletRequest requisicao, HttpServletResponse resposta, Object handler) {
        String cabecalho = requisicao.getHeader("Authorization");
        String token = cabecalho != null && cabecalho.startsWith(PREFIXO)
                ? cabecalho.substring(PREFIXO.length()).trim()
                : null;
        Jogador jogador = autenticacao.validar(token);
        requisicao.setAttribute(ATRIBUTO_JOGADOR, jogador);
        requisicao.setAttribute(ATRIBUTO_TOKEN, token);
        return true;
    }
}
