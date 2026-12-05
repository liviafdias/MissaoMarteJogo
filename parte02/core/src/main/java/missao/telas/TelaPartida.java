package missao.telas;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.utils.Align;

import missao.aplicacao.Comando;
import missao.aplicacao.Partida;
import missao.aplicacao.ResultadoTurno;
import missao.dominio.Dificuldade;
import missao.dominio.ElementoEspacial;
import missao.dominio.Mapa;
import missao.dominio.Missao;
import missao.dominio.Nave;
import missao.dominio.Passageiro;

/**
 * Tela da partida. Faz três coisas, e só elas:
 *  1. lê o teclado e converte a tecla em Comando (TecladoGrafico);
 *  2. entrega o comando à Partida e guarda as mensagens do ResultadoTurno;
 *  3. desenha o estado da missão (mapa à esquerda, informações à direita).
 *
 * Quem decide colisão, pontos, vidas e vitória é a Partida, da camada de
 * aplicação, a mesma usada pelo console na parte01.
 */
public class TelaPartida extends TelaBase {

    private static final float LADO_MAPA = 640;
    private static final float MAPA_X = 20;
    private static final float MAPA_Y = 40;
    private static final float PAINEL_X = 690;
    private static final int MAXIMO_DE_MENSAGENS = 3;

    private final Partida partida;
    private final List<String> mensagens = new ArrayList<>();
    private float atrasoParaFim = -1;

    public TelaPartida(JogoMissaoMarte jogo, String piloto, Mapa mapa, Dificuldade dificuldade) {
        super(jogo);
        Missao missao = jogo.getGerador().gerar(mapa, dificuldade);
        this.partida = new Partida(missao, dificuldade, piloto, jogo.getRandom(), jogo.getRelogio());
        mensagens.add("Boa missão, " + piloto + "!");
    }

    // ------------------------------------------------------------------
    // Entrada: tecla -> Comando -> Partida
    // ------------------------------------------------------------------

    @Override
    protected void tratarEntrada() {
        if (partida.getEstado().terminou()) {
            return;
        }
        for (int tecla : TecladoGrafico.TECLAS_DA_PARTIDA) {
            if (Gdx.input.isKeyJustPressed(tecla)) {
                executar(TecladoGrafico.paraComando(tecla));
                return; // um comando por quadro
            }
        }
    }

    private void executar(Comando comando) {
        ResultadoTurno resultado = partida.executar(comando);
        for (String mensagem : MensagensDoTurno.de(resultado, partida.getMissao().getNave())) {
            adicionarMensagem(mensagem);
        }
        if (partida.getEstado().terminou()) {
            atrasoParaFim = 1.2f; // deixa o jogador ver o último quadro antes do resumo
        }
    }

    private void adicionarMensagem(String mensagem) {
        mensagens.add(mensagem);
        while (mensagens.size() > MAXIMO_DE_MENSAGENS) {
            mensagens.remove(0);
        }
    }

    // ------------------------------------------------------------------
    // Desenho
    // ------------------------------------------------------------------

    @Override
    protected void desenhar(SpriteBatch batch, float delta) {
        Missao missao = partida.getMissao();
        Mapa mapa = missao.getMapa();
        int casas = mapa.getMax() - mapa.getMin() + 1;
        float lado = LADO_MAPA / casas;

        desenharCasasEElementos(missao, lado);

        batch.begin();
        desenharSimbolos(batch, missao, lado);
        desenharPainel(batch, missao);
        batch.end();

        if (atrasoParaFim >= 0) {
            atrasoParaFim -= delta;
            if (atrasoParaFim < 0) {
                jogo.trocarTela(new TelaFimDeJogo(jogo, partida, new ArrayList<>(mensagens)));
            }
        }
    }

    /** Formas: casas do tabuleiro, plataforma e um círculo colorido para cada elemento. */
    private void desenharCasasEElementos(Missao missao, float lado) {
        Mapa mapa = missao.getMapa();
        ShapeRenderer formas = recursos.getFormas();
        formas.setProjectionMatrix(viewport.getCamera().combined);
        formas.begin(ShapeType.Filled);
        for (int x = mapa.getMin(); x <= mapa.getMax(); x++) {
            for (int y = mapa.getMin(); y <= mapa.getMax(); y++) {
                float px = telaX(mapa, x, lado);
                float py = telaY(mapa, y, lado);
                formas.setColor(mapa.ehBase(x, y) ? Paleta.PLATAFORMA : Paleta.CASA);
                formas.rect(px + 1, py + 1, lado - 2, lado - 2);

                ElementoEspacial elemento = missao.elementoEm(x, y);
                if (elemento != null) {
                    formas.setColor(Paleta.corDo(elemento.getSimbolo()));
                    formas.circle(px + lado / 2, py + lado / 2, lado * 0.38f);
                }
            }
        }
        formas.end();
    }

    /** Textos: o símbolo de cada elemento por cima do círculo, e o L da plataforma vazia. */
    private void desenharSimbolos(SpriteBatch batch, Missao missao, float lado) {
        Mapa mapa = missao.getMapa();
        BitmapFont fonte = lado >= 36 ? recursos.getFonteTexto() : recursos.getFontePequena();
        for (int x = mapa.getMin(); x <= mapa.getMax(); x++) {
            for (int y = mapa.getMin(); y <= mapa.getMax(); y++) {
                ElementoEspacial elemento = missao.elementoEm(x, y);
                String simbolo = elemento != null ? String.valueOf(elemento.getSimbolo())
                        : mapa.ehBase(x, y) ? "L" : null;
                if (simbolo != null) {
                    float py = telaY(mapa, y, lado) + lado / 2 + fonte.getCapHeight() / 2;
                    fonte.setColor(Color.BLACK);
                    fonte.draw(batch, simbolo, telaX(mapa, x, lado), py, lado, Align.center, false);
                }
            }
        }
        recursos.getFonteTexto().setColor(Color.WHITE);
        recursos.getFontePequena().setColor(Color.LIGHT_GRAY);
    }

    /** Painel da direita (HUD): estado da partida, legenda, mensagens e controles. */
    private void desenharPainel(SpriteBatch batch, Missao missao) {
        Nave nave = missao.getNave();
        BitmapFont texto = recursos.getFonteTexto();
        BitmapFont pequena = recursos.getFontePequena();
        float y = ALTURA - 40;

        texto.draw(batch, partida.getPiloto(), PAINEL_X, y);
        y -= 30;
        pequena.draw(batch, "Dificuldade: " + partida.getDificuldade(), PAINEL_X, y);
        y -= 40;

        texto.draw(batch, "Pontos: " + partida.getPontos(), PAINEL_X, y);
        y -= 32;
        texto.draw(batch, "Vidas: " + nave.getVidas(), PAINEL_X, y);
        y -= 32;
        texto.draw(batch, "A bordo: " + nave.getQuantidadeEmbarcada() + "/" + nave.getCapacidade(), PAINEL_X, y);
        y -= 32;
        texto.draw(batch, "Restantes: " + missao.getPassageiros().size(), PAINEL_X, y);
        y -= 30;
        pequena.draw(batch, "Movimentos: " + partida.getMovimentos()
                + "   Tempo: " + partida.getTempoDeJogoSegundos() + "s", PAINEL_X, y);
        y -= 26;
        pequena.draw(batch, resumoDosPassageiros(missao), PAINEL_X, y, LARGURA - PAINEL_X - 10, Align.left, true);
        y -= 50;

        pequena.draw(batch, "Legenda:", PAINEL_X, y);
        y -= 22;
        for (Map.Entry<Character, String> item : legenda(missao).entrySet()) {
            pequena.draw(batch, item.getKey() + " = " + item.getValue(), PAINEL_X + 10, y);
            y -= 20;
        }

        y = 225;
        for (String mensagem : mensagens) {
            pequena.draw(batch, mensagem, PAINEL_X, y, LARGURA - PAINEL_X - 10, Align.left, true);
            y -= 42;
        }

        pequena.draw(batch, "WASD/setas: mover", PAINEL_X, 80);
        pequena.draw(batch, "C/espaço: embarcar", PAINEL_X, 60);
        pequena.draw(batch, "ESC/Q: abandonar", PAINEL_X, 40);
    }

    private String resumoDosPassageiros(Missao missao) {
        if (missao.todosEmbarcados()) {
            return "Todos a bordo! Volte à plataforma (0,0).";
        }
        Map<String, Integer> contagem = new LinkedHashMap<>();
        for (Passageiro p : missao.getPassageiros()) {
            contagem.merge(p.getTipo(), 1, Integer::sum);
        }
        StringBuilder resumo = new StringBuilder("A resgatar: ");
        String separador = "";
        for (Map.Entry<String, Integer> entrada : contagem.entrySet()) {
            resumo.append(separador).append(entrada.getValue()).append("x ").append(entrada.getKey());
            separador = ", ";
        }
        return resumo.toString();
    }

    /** Legenda montada a partir dos elementos da missão, como no console. */
    private Map<Character, String> legenda(Missao missao) {
        Map<Character, String> legenda = new LinkedHashMap<>();
        for (ElementoEspacial elemento : missao.getElementos()) {
            legenda.putIfAbsent(elemento.getSimbolo(), elemento.getDescricao());
        }
        legenda.put('L', "Plataforma de pouso");
        return legenda;
    }

    /** Converte a coordenada do jogo em posição na tela. O y do jogo cresce para baixo; o da tela, para cima. */
    private static float telaX(Mapa mapa, int x, float lado) {
        return MAPA_X + (x - mapa.getMin()) * lado;
    }

    private static float telaY(Mapa mapa, int y, float lado) {
        return MAPA_Y + (mapa.getMax() - y) * lado;
    }
}
