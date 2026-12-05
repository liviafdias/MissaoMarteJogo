package missao.servidor.erro;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import missao.servidor.erro.ErroResposta.CampoInvalido;

/**
 * Converte qualquer erro em um ErroResposta padronizado.
 * Nunca devolve detalhes internos (pilha de erro, SQL, senhas).
 */
@RestControllerAdvice
public class TratadorDeErros {

    private final Clock relogio;

    public TratadorDeErros(Clock relogio) {
        this.relogio = relogio;
    }

    /** Erros previstos pelas regras (401, 409, 400...). */
    @ExceptionHandler(ErroDaApi.class)
    public ResponseEntity<ErroResposta> erroDaApi(ErroDaApi e) {
        return resposta(e.getStatus(), e.getMessage(), List.of());
    }

    /** Campos que não passaram na validação (@NotBlank, @Size...). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResposta> validacao(MethodArgumentNotValidException e) {
        List<CampoInvalido> campos = e.getBindingResult().getFieldErrors().stream()
                .map(erro -> new CampoInvalido(erro.getField(), erro.getDefaultMessage()))
                .toList();
        return resposta(HttpStatus.BAD_REQUEST, "Dados inválidos.", campos);
    }

    /** Corpo ausente, JSON malformado ou valor de tipo errado (ex.: dificuldade inexistente). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResposta> jsonInvalido(HttpMessageNotReadableException e) {
        return resposta(HttpStatus.BAD_REQUEST, "Corpo da requisição ausente ou em formato inválido.", List.of());
    }

    private ResponseEntity<ErroResposta> resposta(HttpStatus status, String mensagem, List<CampoInvalido> campos) {
        ErroResposta corpo = new ErroResposta(status.value(), status.getReasonPhrase(), mensagem, campos,
                Instant.now(relogio));
        return ResponseEntity.status(status).body(corpo);
    }
}
