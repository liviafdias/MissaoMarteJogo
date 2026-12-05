package missao.servidor.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import missao.servidor.autenticacao.InterceptadorDeAutenticacao;

/** Define quais rotas exigem token. */
@Configuration
public class ConfiguracaoWeb implements WebMvcConfigurer {

    private final InterceptadorDeAutenticacao interceptador;

    public ConfiguracaoWeb(InterceptadorDeAutenticacao interceptador) {
        this.interceptador = interceptador;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registro) {
        registro.addInterceptor(interceptador)
                .addPathPatterns("/api/partidas", "/api/partidas/**", "/api/sessoes/atual");
    }
}
