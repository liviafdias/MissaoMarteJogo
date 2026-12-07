package missao.telas;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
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
    /** Ícones pelo nome (painel, menu e tela do semestre): "prova", "credito", "icone_conta"... */
    private final Map<String, Texture> icones = new HashMap<>();
    private final Texture terreno;
    private final Texture plataforma;
    private final Texture vida;
    /** Textura de 1x1 pixel branco, usada para retângulos coloridos (painel, efeitos). */
    private final Texture pixel;
    /** Fase 7.3: círculo branco (base do direcional) e seta (as 4 direções), pintados com a cor do batch. */
    /** Fase 7.5: nave sem chama em 3 estados de dano e os 3 quadros da chama. */
    private final Texture[] naveComDano = new Texture[3];
    private final Texture[] chama = new Texture[3];
    private Music musica;
    private boolean sonsLigados = true;
    private Texture circulo;
    private TextureRegion seta;
    private Texture texturaDaSeta;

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
        // Graduação em Marte: vilões e café (cada um com símbolo próprio)
        registrarImagem('R', "prazo.png");          // Prazo de entrega
        registrarImagem('Z', "procrastinacao.png"); // Procrastinação
        registrarImagem('F', "pendencia.png");      // Pendência
        registrarImagem('C', "cafe.png");           // Café
        for (String nome : new String[] {"prova", "credito", "combustivel", "capelo", "ampulheta", "certo", "fundo",
                "icone_historia", "icone_controles", "icone_opcoes", "icone_ranking", "icone_global", "icone_historico",
                "icone_conta", "icone_apagar", "icone_sair", "icone_volume", "icone_menu"}) {
            icones.put(nome, carregar(nome + ".png"));
        }
        terreno = carregar("terreno.png");
        plataforma = carregar("plataforma.png");
        vida = carregar("vida.png");
        for (int i = 0; i < 3; i++) {
            naveComDano[i] = carregar("nave_dano" + i + ".png");
            chama[i] = carregar("chama" + i + ".png");
        }

        Pixmap branco = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        branco.setColor(Color.WHITE);
        branco.fill();
        pixel = new Texture(branco);
        branco.dispose();

        Pixmap disco = new Pixmap(256, 256, Pixmap.Format.RGBA8888);
        disco.setColor(Color.WHITE);
        disco.fillCircle(128, 128, 126);
        circulo = new Texture(disco);
        circulo.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        disco.dispose();

        Pixmap triangulo = new Pixmap(64, 64, Pixmap.Format.RGBA8888);
        triangulo.setColor(Color.WHITE);
        triangulo.fillTriangle(32, 6, 4, 58, 60, 58); // ponta para cima
        texturaDaSeta = new Texture(triangulo);
        texturaDaSeta.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        seta = new TextureRegion(texturaDaSeta);
        triangulo.dispose();

        for (Som som : Som.values()) {
            sons.put(som, Gdx.audio.newSound(Gdx.files.internal("sons/" + som.getArquivo())));
        }
        // Música de fundo: Music lê o arquivo aos poucos (streaming), adequado para trilhas longas
        musica = Gdx.audio.newMusic(Gdx.files.internal("sons/musica.wav"));
        musica.setLooping(true);
        musica.setVolume(0.5f);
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
        // Pixel art: amplia sem suavizar, para os pixels continuarem nítidos
        textura.setFilter(TextureFilter.Nearest, TextureFilter.Nearest);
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

    /** Ícone pelo nome (ex.: "prova", "credito", "icone_conta"); a nave, os livros e os vilões vêm de getImagem. */
    public Texture getIcone(String nome) {
        Texture icone = icones.get(nome);
        if (icone == null) {
            throw new IllegalArgumentException("Ícone inexistente: " + nome);
        }
        return icone;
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

    /** Nave sem chama: 0 = intacta, 1 = arranhada, 2 = muito danificada. */
    public Texture getNaveComDano(int dano) {
        return naveComDano[dano];
    }

    /** Quadro (0 a 2) da chama do propulsor; a ponta fica embaixo da imagem. */
    public Texture getChama(int quadro) {
        return chama[quadro];
    }

    public Texture getCirculo() {
        return circulo;
    }

    /** Seta apontando para cima; gire ao desenhar para as outras direções. */
    public TextureRegion getSeta() {
        return seta;
    }

    public Texture getPixel() {
        return pixel;
    }

    public void tocar(Som som) {
        if (sonsLigados) {
            sons.get(som).play(0.6f);
        }
    }

    /** Fase 7.4: liga ou desliga os efeitos sonoros (opção do jogador). */
    public void setSonsLigados(boolean ligados) {
        this.sonsLigados = ligados;
    }

    /** Fase 7.4: toca ou para a música de fundo (em loop). */
    public void setMusicaLigada(boolean ligada) {
        if (ligada && !musica.isPlaying()) {
            musica.play();
        } else if (!ligada && musica.isPlaying()) {
            musica.stop();
        }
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
        for (Texture textura : icones.values()) {
            textura.dispose();
        }
        terreno.dispose();
        plataforma.dispose();
        vida.dispose();
        pixel.dispose();
        circulo.dispose();
        for (int i = 0; i < 3; i++) {
            naveComDano[i].dispose();
            chama[i].dispose();
        }
        musica.dispose();
        texturaDaSeta.dispose();
        for (Sound som : sons.values()) {
            som.dispose();
        }
    }
}
