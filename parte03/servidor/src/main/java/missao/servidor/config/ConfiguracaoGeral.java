package missao.servidor.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Objetos compartilhados, criados pelo Spring e injetados onde forem necessários. */
@Configuration
public class ConfiguracaoGeral {

    /** BCrypt: hash lento e com "sal" aleatório; a senha nunca é guardada em texto puro. */
    @Bean
    public PasswordEncoder codificadorDeSenha() {
        return new BCryptPasswordEncoder();
    }

    /** Relógio injetável: permite testar expiração de token sem depender da hora real. */
    @Bean
    public Clock relogio() {
        return Clock.systemUTC();
    }
}
