package missao.desktop;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

import missao.telas.JogoMissaoMarte;

/**
 * Lançador para computador (Windows, Linux, macOS).
 *
 * Só configura a janela e entrega o jogo do módulo core ao libGDX. Todo o
 * resto (regras e telas) está no core e será reaproveitado pelo Android.
 */
public class LancadorDesktop {

    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration configuracao = new Lwjgl3ApplicationConfiguration();
        configuracao.setTitle("Missão Marte Unifor");
        configuracao.setWindowedMode(960, 720);
        configuracao.useVsync(true);
        configuracao.setForegroundFPS(60);
        new Lwjgl3Application(new JogoMissaoMarte(), configuracao);
    }
}
