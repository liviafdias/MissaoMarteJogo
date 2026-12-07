package missao.telas;

import java.util.List;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;

/**
 * Tela de leitura com um título e parágrafos (fase 7.4): usada pela História
 * e pelos Controles. ENTER, ESC, Voltar do Android ou o botão voltam ao menu.
 */
public class TelaDeTexto extends TelaBase {

    private final String titulo;
    private final List<String> paragrafos;
    /** Depois de qual parágrafo desenhar os 3 passos do objetivo com ícones (-1 = não desenhar). */
    private final int passosDepoisDo;

    public TelaDeTexto(JogoMissaoMarte jogo, String titulo, List<String> paragrafos) {
        this(jogo, titulo, paragrafos, -1);
    }

    private TelaDeTexto(JogoMissaoMarte jogo, String titulo, List<String> paragrafos, int passosDepoisDo) {
        super(jogo);
        this.titulo = titulo;
        this.paragrafos = paragrafos;
        this.passosDepoisDo = passosDepoisDo;
    }

    /** A história da "Graduação em Marte", com o objetivo em 3 passos ilustrados. */
    public static TelaDeTexto historia(JogoMissaoMarte jogo) {
        return new TelaDeTexto(jogo, "HISTÓRIA", List.of(
                "A Unifor abriu o primeiro campus fora da Terra, em Marte. Você é a piloto-estudante "
                        + "que precisa concluir a graduação em 4 semestres.",
                "A cada semestre a nave leva menos livros por vez e surge um vilão novo: a Procrastinação, "
                        + "o Prazo de entrega e a Semana de provas. Com 3 faltas, você reprova; um café devolve uma.",
                "No modo Contra o tempo, o combustível acaba em segundos. Chegue à Formatura!"), 0);
    }

    /** Os controles da plataforma atual (toque no celular, teclado no computador). */
    public static TelaDeTexto controles(JogoMissaoMarte jogo, boolean telaDeToque) {
        if (telaDeToque) {
            return new TelaDeTexto(jogo, "CONTROLES", List.of(
                    "Direcional (círculo no painel): segure o dedo numa direção e a nave anda casa por casa. "
                            + "Um toque rápido anda uma casa.",
                    "A nave para sozinha ao bater ou ao entregar no Campus. Para seguir, solte e toque de novo.",
                    "Livros e café são pegos ao passar por cima. Casinha (no canto do painel): abandona a missão e volta ao menu.",
                    "Botão Voltar do celular: volta ao menu (na partida, abandona a missão).",
                    "Atravessar a borda do mapa leva ao lado oposto, sem gastar crédito."));
        }
        return new TelaDeTexto(jogo, "CONTROLES", List.of(
                "W/A/S/D ou setas: move a nave. Segurando a tecla, ela continua andando.",
                "Livros e café são pegos ao passar por cima (não precisa de tecla).",
                "Q, ESC ou a casinha (no canto do painel): abandona a missão e volta ao menu.",
                "No menu, clique numa opção (ENTER joga). Rankings, conta e volume ficam em Configurações. ESC volta ou sai.",
                "Atravessar a borda do mapa leva ao lado oposto, sem gastar crédito. "
                        + "Os livros desembarcam sozinhos ao chegar no Campus (0,0)."));
    }

    @Override
    protected void tratarEntrada() {
        botoes.limpar();
        botoes.adicionar("voltar", "Voltar", 330, 30, 300, 64, true);
        if (apertou(Input.Keys.ENTER, Input.Keys.NUMPAD_ENTER, Input.Keys.ESCAPE, Input.Keys.SPACE)
                || "voltar".equals(botaoTocado())) {
            jogo.trocarTela(new TelaMenu(jogo));
        }
    }

    @Override
    protected void desenhar(SpriteBatch batch, float delta) {
        batch.begin();
        recursos.getFonteTitulo().draw(batch, titulo, 0, ALTURA - 60, LARGURA, Align.center, false);
        float y = ALTURA - 140;
        for (int i = 0; i < paragrafos.size(); i++) {
            float altura = recursos.getFonteTexto().draw(batch, paragrafos.get(i), 80, y, LARGURA - 160, Align.left, true)
                    .height;
            y -= altura + 24;
            if (i == passosDepoisDo) {
                PassosDoObjetivo.desenhar(batch, recursos, y);
                y -= PassosDoObjetivo.ALTURA + 10;
            }
        }
        desenharBotoes(batch);
        batch.end();
    }
}
