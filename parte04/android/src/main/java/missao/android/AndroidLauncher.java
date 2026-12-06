package missao.android;

import android.os.Bundle;

import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;

import missao.telas.JogoMissaoMarte;

/**
 * Lançador para Android: o equivalente ao LancadorDesktop.
 *
 * Só configura a tela do celular e entrega o MESMO jogo do módulo core ao
 * libGDX. Regras, telas, ranking e comunicação com o servidor são os mesmos
 * do desktop; nenhuma regra do jogo fica aqui.
 */
public class AndroidLauncher extends AndroidApplication {

    /**
     * No emulador do Android, "localhost" é o próprio celular virtual; o
     * computador onde roda o servidor é visto pelo endereço especial 10.0.2.2.
     * Em um celular de verdade, troque o endereço na tela Conta online.
     */
    private static final String SERVIDOR_DO_EMULADOR = "http://10.0.2.2:8080";

    @Override
    protected void onCreate(Bundle estadoSalvo) {
        super.onCreate(estadoSalvo);
        AndroidApplicationConfiguration configuracao = new AndroidApplicationConfiguration();
        configuracao.useImmersiveMode = true;   // esconde as barras do sistema durante o jogo
        configuracao.useAccelerometer = false;  // sensores não usados: economizam bateria
        configuracao.useCompass = false;
        initialize(new JogoMissaoMarte(SERVIDOR_DO_EMULADOR), configuracao);
    }
}
