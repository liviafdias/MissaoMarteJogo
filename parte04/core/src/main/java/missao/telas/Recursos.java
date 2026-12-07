package missao.telas;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.utils.Disposable;

/**
 * Recursos compartilhados por todas as telas: o SpriteBatch (que desenha
 * imagens e textos), as fontes, as imagens (texturas) e os sons.
 *
 * Esses objetos ocupam memória de vídeo e de áudio, que o Java não libera
 * sozinho: por isso são carregados uma única vez e liberados em dispose(),
 * chamado quando o jogo fecha.
 *
 * As imagens e os sons são gerados pelo próprio projeto
 * (ferramentas/GeradorDeAssets.java).
 */
public class Recursos implements Disposable {

    private final SpriteBatch batch;
    private final BitmapFont fonteTitulo;
    private final BitmapFont fonteTexto;
    private final BitmapFont fontePequena;

    /** Imagem de cada tipo de elemento, pelo símbolo que o próprio elemento informa. */
    private final Map<Character, Texture> imagensDosElementos = new HashMap<>();
    private final Texture terreno;
    private final Texture plataforma;
    private final Texture vida;
    /** Textura de 1x1 pixel branco, usada para retângulos coloridos (painel, efeitos). */
    private final Texture pixel;

    private final Map<Som, Sound> sons = new EnumMap<>(Som.class);

    public Recursos() {
        batch = new SpriteBatch();

        // A fonte DejaVu (licença livre, ver assets/fontes/LICENCA-DejaVu.txt)
        // é convertida em imagens de letras, já com os acentos do português.
        FreeTypeFontGenerator negrito = new FreeTypeFontGenerator(Gdx.files.internal("fontes/DejaVuSans-Bold.ttf"));
        FreeTypeFontGenerator normal = new FreeTypeFontGenerator(Gdx.files.internal("fontes/DejaVuSans.ttf"));
        // As letras são geradas em branco; a cor é aplicada depois com setColor,
        // o que permite mudar a cor de um texto sem gerar a fonte de novo.
        fonteTitulo = gerar(negrito, 44);
        fonteTitulo.setColor(Color.ORANGE);
        fonteTexto = gerar(normal, 24);
        fontePequena = gerar(normal, 16);
        fontePequena.setColor(Color.LIGHT_GRAY);
        // O gerador só é necessário durante a criação das fontes
        negrito.dispose();
        normal.dispose();

        // Tabela símbolo -> imagem: um novo tipo de elemento só precisa de uma linha aqui
        registrarImagem('^', "nave.png");
        registrarImagem('P', "professor.png");
        registrarImagem('E', "engenheiro.png");
        registrarImagem('A', "astronauta.png");
        registrarImagem('o', "asteroide.png");
        registrarImagem('+', "inimigo.png");
        registrarImagem('L', "livro.png"); // fase 7: disciplina
        terreno = carregar("terreno.png");
        plataforma = carregar("plataforma.png");
        vida = carregar("vida.png");

        Pixmap branco = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        branco.setColor(Color.WHITE);
        branco.fill();
        pixel = new Texture(branco);
        branco.dispose();

        for (Som som : Som.values()) {
            sons.put(som, Gdx.audio.newSound(Gdx.files.internal("sons/" + som.getArquivo())));
        }
    }

    private static BitmapFont gerar(FreeTypeFontGenerator gerador, int tamanho) {
        FreeTypeFontParameter parametros = new FreeTypeFontParameter();
        parametros.size = tamanho;
        return gerador.generateFont(parametros);
    }

    private void registrarImagem(char simbolo, String arquivo) {
        imagensDosElementos.put(simbolo, carregar(arquivo));
    }

    private static Texture carregar(String arquivo) {
        Texture textura = new Texture(Gdx.files.internal("imagens/" + arquivo));
        // Suaviza a imagem ao ampliar/reduzir (o tamanho da casa muda com o mapa)
        textura.setFilter(TextureFilter.Linear, TextureFilter.Linear);
        return textura;
    }

    public SpriteBatch getBatch() {
        return batch;
    }

    public BitmapFont getFonteTitulo() {
        return fonteTitulo;
    }

    public BitmapFont getFonteTexto() {
        return fonteTexto;
    }

    public BitmapFont getFontePequena() {
        return fontePequena;
    }

    /** Imagem do elemento com este símbolo, ou null se não houver uma registrada. */
    public Texture getImagem(char simbolo) {
        return imagensDosElementos.get(simbolo);
    }

    public Texture getTerreno() {
        return terreno;
    }

    public Texture getPlataforma() {
        return plataforma;
    }

    public Texture getVida() {
        return vida;
    }

    public Texture getPixel() {
        return pixel;
    }

    public void tocar(Som som) {
        sons.get(som).play(0.6f);
    }

    @Override
    public void dispose() {
        batch.dispose();
        fonteTitulo.dispose();
        fonteTexto.dispose();
        fontePequena.dispose();
        for (Texture textura : imagensDosElementos.values()) {
            textura.dispose();
        }
        terreno.dispose();
        plataforma.dispose();
        vida.dispose();
        pixel.dispose();
        for (Sound som : sons.values()) {
            som.dispose();
        }
    }
}
