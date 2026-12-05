package missao.servidor.autenticacao;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

/** POST /api/sessoes (login) e DELETE /api/sessoes/atual (logout). */
@RestController
@RequestMapping("/api/sessoes")
public class AutenticacaoController {

    private final ServicoDeAutenticacao servico;

    public AutenticacaoController(ServicoDeAutenticacao servico) {
        this.servico = servico;
    }

    @PostMapping
    public SessaoResposta entrar(@Valid @RequestBody LoginRequisicao requisicao) {
        return servico.entrar(requisicao.nome(), requisicao.senha());
    }

    /** Rota protegida: o interceptador já validou o token antes de chegar aqui. */
    @DeleteMapping("/atual")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sair(@RequestAttribute(InterceptadorDeAutenticacao.ATRIBUTO_TOKEN) String token) {
        servico.sair(token);
    }
}
