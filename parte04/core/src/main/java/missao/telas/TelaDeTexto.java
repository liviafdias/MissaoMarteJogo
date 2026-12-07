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

    public TelaDeTexto(JogoMissaoMarte jogo, String titulo, List<String> paragrafos) {
        super(jogo);
        this.titulo = titulo;
        this.paragrafos = paragrafos;
    }

    /** A história da "Graduação em Marte". */
    public static TelaDeTexto historia(JogoMissaoMarte jogo) {
        return new TelaDeTexto(jogo, "HISTÓRIA", List.of(
                "A Unifor inaugurou o primeiro campus fora da Terra, em Marte.",
                "Você é a piloto-estudante encarregada de concluir a graduação. As 6 disciplinas do curso "
                        + "estão espalhadas pelo planeta, e cada semestre exige buscá-las com a sua nave e levá-las "
                        + "em segurança ao Campus.",
                "A cada semestre a nave leva menos livros por vez e aparece um vilão novo no caminho. "
                        + "Cuidado também com as pendências: cada batida é uma falta, e com 3 faltas você reprova.",
                "No 2º semestre aparece a Procrastinação, que vagueia sem rumo. No 3º, o Prazo de entrega: "
                        + "um relógio que persegue a nave. No 4º, a Semana de provas: casas marcadas com ! são "
                        + "atingidas no turno seguinte. No Campus você está a salvo.",
                "Encontrou um café? Passe por cima: ele devolve uma falta.",
                "No modo Contra o tempo, o combustível é medido em segundos: entregue tudo antes que acabe.",
                "Conclua os 4 semestres e chegue à Formatura!"));
    }

    /** Os controles da plataforma atual (toque no celular, teclado no computador). */
    public static TelaDeTexto controles(JogoMissaoMarte jogo, boolean telaDeToque) {
        if (telaDeToque) {
            return new TelaDeTexto(jogo, "CONTROLES", List.of(
                    "Direcional (círculo no painel): segure o dedo numa direção e a nave anda casa por casa. "
                            + "Um toque rápido anda uma casa.",
                    "A nave para sozinha ao chegar num livro, ao bater ou ao entregar no Campus. "
                            + "Para seguir, solte e toque de novo.",
                    "Livros e café são pegos ao passar por cima. Sair: abandona o semestre (toque duas vezes).",
                    "Botão Voltar do celular: volta ao menu (na partida, pede confirmação).",
                    "Atravessar a borda do mapa leva ao lado oposto, sem gastar crédito."));
        }
        return new TelaDeTexto(jogo, "CONTROLES", List.of(
                "W/A/S/D ou setas: move a nave. Segurando a tecla, ela continua andando.",
                "Livros e café são pegos ao passar por cima (não precisa de tecla).",
                "Q ou ESC: abandona o semestre.",
                "No menu, o número de cada opção a escolhe. ESC volta ou sai.",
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
        recursos.getFonteTitulo().draw(batch, titulo, 0, ALTURA - 80, LARGURA, Align.center, false);
        float y = ALTURA - 170;
        for (String paragrafo : paragrafos) {
            float altura = recursos.getFonteTexto().draw(batch, paragrafo, 80, y, LARGURA - 160, Align.left, true).height;
            y -= altura + 24;
        }
        desenharBotoes(batch);
        batch.end();
    }
}
