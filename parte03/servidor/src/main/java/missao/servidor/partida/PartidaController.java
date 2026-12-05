package missao.servidor.partida;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import missao.servidor.autenticacao.InterceptadorDeAutenticacao;
import missao.servidor.jogador.Jogador;

/**
 * POST /api/partidas e GET /api/partidas/minhas. As duas rotas exigem token:
 * o jogador vem do interceptador, nunca do corpo da requisição.
 */
@RestController
@RequestMapping("/api/partidas")
public class PartidaController {

    private final ServicoDePartidas servico;

    public PartidaController(ServicoDePartidas servico) {
        this.servico = servico;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PartidaResposta registrar(
            @RequestAttribute(InterceptadorDeAutenticacao.ATRIBUTO_JOGADOR) Jogador jogador,
            @Valid @RequestBody PartidaRequisicao requisicao) {
        return servico.registrar(jogador, requisicao);
    }

    @GetMapping("/minhas")
    public List<PartidaResposta> minhas(
            @RequestAttribute(InterceptadorDeAutenticacao.ATRIBUTO_JOGADOR) Jogador jogador) {
        return servico.historico(jogador);
    }
}
