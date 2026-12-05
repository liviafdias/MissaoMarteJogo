package missao.servidor.autenticacao;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.stereotype.Component;

/** Cria tokens aleatórios e calcula o hash SHA-256 que é guardado no banco. */
@Component
public class GeradorDeToken {

    private static final int BYTES_DO_TOKEN = 32;

    private final SecureRandom aleatorio = new SecureRandom();

    /** 32 bytes aleatórios em Base64 URL (cerca de 43 caracteres), impossível de adivinhar. */
    public String novoToken() {
        byte[] bytes = new byte[BYTES_DO_TOKEN];
        aleatorio.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public String hash(String token) {
        try {
            byte[] resumo = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(resumo);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponível", e);
        }
    }
}
