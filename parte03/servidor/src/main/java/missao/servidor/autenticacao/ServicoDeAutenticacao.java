package missao.servidor.autenticacao;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import missao.servidor.erro.ErroDaApi;
import missao.servidor.jogador.Jogador;
import missao.servidor.jogador.JogadorRepositorio;

/** Login, validação do token e logout. É aqui que o token é validado. */
@Service
public class ServicoDeAutenticacao {

    private final JogadorRepositorio jogadores;
    private final SessaoRepositorio sessoes;
    private final PasswordEncoder codificador;
    private final GeradorDeToken gerador;
    private final Clock relogio;
    private final Duration validade;

    public ServicoDeAutenticacao(JogadorRepositorio jogadores, SessaoRepositorio sessoes,
                                 PasswordEncoder codificador, GeradorDeToken gerador, Clock relogio,
                                 @Value("${missao.token.validade-horas:24}") long validadeEmHoras) {
        this.jogadores = jogadores;
        this.sessoes = sessoes;
        this.codificador = codificador;
        this.gerador = gerador;
        this.relogio = relogio;
        this.validade = Duration.ofHours(validadeEmHoras);
    }

    @Transactional
    public SessaoResposta entrar(String nome, String senha) {
        Jogador jogador = jogadores.findByNomeIgnoreCase(nome.trim())
                .filter(j -> codificador.matches(senha, j.getHashDaSenha()))
                .orElseThrow(ErroDaApi::credenciaisInvalidas);
        String token = gerador.novoToken();
        Instant expiraEm = Instant.now(relogio).plus(validade);
        sessoes.save(new Sessao(gerador.hash(token), jogador, expiraEm));
        return new SessaoResposta(token, jogador.getNome(), expiraEm);
    }

    /** Devolve o jogador dono do token, ou lança 401 se o token for inválido ou estiver expirado. */
    @Transactional(readOnly = true)
    public Jogador validar(String token) {
        if (token == null || token.isBlank()) {
            throw ErroDaApi.naoAutenticado();
        }
        Sessao sessao = sessoes.findByHashDoToken(gerador.hash(token))
                .orElseThrow(ErroDaApi::naoAutenticado);
        if (sessao.expirou(Instant.now(relogio))) {
            throw ErroDaApi.naoAutenticado();
        }
        return sessao.getJogador();
    }

    @Transactional
    public void sair(String token) {
        sessoes.findByHashDoToken(gerador.hash(token)).ifPresent(sessoes::delete);
    }
}
