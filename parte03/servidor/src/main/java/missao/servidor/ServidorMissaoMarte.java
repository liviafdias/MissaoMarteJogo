package missao.servidor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Ponto de entrada do servidor de contas, partidas e ranking. */
@SpringBootApplication
public class ServidorMissaoMarte {

    public static void main(String[] args) {
        SpringApplication.run(ServidorMissaoMarte.class, args);
    }
}
