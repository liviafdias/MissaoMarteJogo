package missao.servidor.jogador;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import missao.servidor.erro.ErroDaApi;

/** Regras de cadastro de jogadores. */
@Service
public class ServicoDeJogadores {

    /** Limite do BCrypt: só os primeiros 72 bytes da senha são considerados. */
    private static final int MAXIMO_BYTES_SENHA = 72;

    private final JogadorRepositorio jogadores;
    private final PasswordEncoder codificador;
    private final Clock relogio;

    public ServicoDeJogadores(JogadorRepositorio jogadores, PasswordEncoder codificador, Clock relogio) {
        this.jogadores = jogadores;
        this.codificador = codificador;
        this.relogio = relogio;
    }

    @Transactional
    public Jogador cadastrar(String nome, String senha) {
        String nomeLimpo = nome.trim();
        if (senha.getBytes(StandardCharsets.UTF_8).length > MAXIMO_BYTES_SENHA) {
            throw ErroDaApi.dadosInvalidos("A senha é longa demais.");
        }
        if (jogadores.existsByNomeIgnoreCase(nomeLimpo)) {
            throw ErroDaApi.nomeEmUso();
        }
        return jogadores.save(new Jogador(nomeLimpo, codificador.encode(senha), Instant.now(relogio)));
    }
}
