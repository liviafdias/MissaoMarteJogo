package missao.servidor.jogador;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

/** POST /api/jogadores: cadastro de jogador. */
@RestController
@RequestMapping("/api/jogadores")
public class JogadorController {

    private final ServicoDeJogadores servico;

    public JogadorController(ServicoDeJogadores servico) {
        this.servico = servico;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JogadorResposta cadastrar(@Valid @RequestBody CadastroRequisicao requisicao) {
        return JogadorResposta.de(servico.cadastrar(requisicao.nome(), requisicao.senha()));
    }
}
