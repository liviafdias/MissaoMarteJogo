package missao.aplicacao.online;

import java.util.List;

/**
 * O que o jogo precisa do servidor, sem dizer COMO a comunicação acontece.
 *
 * É uma "porta" da camada de aplicação: a implementação HTTP fica na
 * infraestrutura (ClienteHttpDoServidor) e os testes podem usar uma versão
 * falsa. Assim as telas não conhecem URLs, JSON nem HttpURLConnection.
 *
 * Todos os métodos bloqueiam até o servidor responder; por isso as telas os
 * chamam fora da thread de desenho (ver JogoMissaoMarte.executarOnline).
 * Em caso de problema, lançam {@link FalhaOnline}.
 */
public interface ServicoOnline {

    void cadastrar(String nome, String senha);

    SessaoOnline entrar(String nome, String senha);

    void sair(String token);

    void registrarPartida(String token, ResultadoOnline resultado);

    List<PartidaOnline> historico(String token);

    List<PosicaoOnline> ranking();
}
