import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.util.Random;

import javax.imageio.ImageIO;

/**
 * Gera as imagens (PNG 64x64) e os sons (WAV) do jogo, desenhados e
 * sintetizados por código: nenhum arquivo de terceiros.
 *
 * Uso, a partir da pasta parte02:
 *     java ferramentas/GeradorDeAssets.java
 *
 * Grava em assets/imagens e assets/sons. Os sorteios usam semente fixa,
 * então rodar de novo produz exatamente os mesmos arquivos.
 */
public class GeradorDeAssets {

    private static final int LADO = 64;
    private static final int TAXA = 22050; // amostras de áudio por segundo

    public static void main(String[] args) throws IOException {
        File imagens = new File("assets/imagens");
        File sons = new File("assets/sons");
        imagens.mkdirs();
        sons.mkdirs();

        // Graduação em Marte: pixel art 16 x 16 (o jogo amplia sem suavizar)
        salvar(pxNave(), imagens, "nave.png");
        salvar(pxNave(), imagens, "nave_dano0.png");
        salvar(pxNaveDano1(), imagens, "nave_dano1.png");
        salvar(pxNaveDano2(), imagens, "nave_dano2.png");
        salvar(pxChama0(), imagens, "chama0.png");
        salvar(pxChama1(), imagens, "chama1.png");
        salvar(pxChama2(), imagens, "chama2.png");
        salvar(pxLivro(), imagens, "livro.png");                   // disciplina (o valor é escrito por cima no jogo)
        salvar(pxPrazo(), imagens, "prazo.png");                   // Prazo de entrega (persegue)
        salvar(pxProcrastinacao(), imagens, "procrastinacao.png"); // Procrastinação (vagueia)
        salvar(pxPendencia(), imagens, "pendencia.png");           // Pendência (obstáculo)
        salvar(pxCafe(), imagens, "cafe.png");                     // Café (devolve 1 falta)
        salvar(pxPlataforma(), imagens, "plataforma.png");         // Campus
        salvar(pxTerreno(), imagens, "terreno.png");
        salvar(pxVida(), imagens, "vida.png");                     // falta (coração)
        salvar(pxProva(), imagens, "prova.png");                   // aviso da Semana de provas
        salvar(pxCredito(), imagens, "credito.png");
        salvar(pxCombustivel(), imagens, "combustivel.png");
        salvar(pxCapelo(), imagens, "capelo.png");                 // Formatura
        salvar(pxAmpulheta(), imagens, "ampulheta.png");           // tempo de jogo
        salvar(pxCerto(), imagens, "certo.png");                   // semestre concluído
        salvar(fundo(), imagens, "fundo.png");                     // céu e horizonte de Marte (fundo das telas)
        for (String icone : new String[] {"historia", "controles", "opcoes", "ranking", "global", "historico",
                "conta", "apagar", "sair", "volume", "menu"}) {
            salvar(icone(icone), imagens, "icone_" + icone + ".png"); // ícones do menu
        }
        // Modos antigos (parte 01 a 03): desenho com Java 2D, mantido como estava
        salvar(pessoa(new Color(240, 200, 40), true, false), imagens, "professor.png");
        salvar(pessoa(new Color(90, 200, 70), false, true), imagens, "engenheiro.png");
        salvar(astronauta(), imagens, "astronauta.png");
        salvar(asteroide(), imagens, "asteroide.png");
        salvar(inimigo(), imagens, "inimigo.png");

        wav(sons, "mover.wav", tom(0.06, 520, 620, 0.35));
        wav(sons, "embarcar.wav", juntar(tom(0.08, 660, 660, 0.5), tom(0.08, 880, 880, 0.5), tom(0.12, 1320, 1320, 0.45)));
        wav(sons, "colisao.wav", ruido(0.35, 0.8));
        wav(sons, "limite.wav", tom(0.12, 140, 110, 0.5));
        wav(sons, "vitoria.wav", juntar(tom(0.14, 523, 523, 0.5), tom(0.14, 659, 659, 0.5),
                tom(0.14, 784, 784, 0.5), tom(0.35, 1046, 1046, 0.5)));
        wav(sons, "musica.wav", musica()); // fase 7.4: trilha de fundo em loop (16 s)
        wav(sons, "derrota.wav", juntar(tom(0.2, 440, 415, 0.5), tom(0.2, 392, 370, 0.5), tom(0.45, 330, 260, 0.5)));

        System.out.println("Assets gerados em assets/imagens e assets/sons");
    }

    // ------------------------------------------------------------------
    // Imagens
    // ------------------------------------------------------------------

    private static Graphics2D pincel(BufferedImage img) {
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g;
    }

    private static BufferedImage nova() {
        return new BufferedImage(LADO, LADO, BufferedImage.TYPE_INT_ARGB);
    }

    /**
     * Fase 7.6: "Época de avaliação", uma caneta vermelha de correção com olhos
     * bravos, inclinada como quem vem riscar a prova.
     */
    /** Boneco simples: cabeça e corpo; óculos (professor) ou capacete (engenheiro). */
    private static BufferedImage pessoa(Color cor, boolean oculos, boolean capacete) {
        BufferedImage img = nova();
        Graphics2D g = pincel(img);
        g.setColor(cor.darker());
        g.fill(new RoundRectangle2D.Double(16, 34, 32, 26, 14, 14));
        g.setColor(cor);
        g.fill(new RoundRectangle2D.Double(18, 36, 28, 22, 12, 12));
        g.setColor(new Color(250, 215, 175));
        g.fill(new Ellipse2D.Double(20, 8, 24, 26));
        g.setColor(new Color(40, 30, 30));
        g.fill(new Ellipse2D.Double(26, 18, 4, 4));
        g.fill(new Ellipse2D.Double(34, 18, 4, 4));
        if (oculos) {
            g.setStroke(new BasicStroke(2f));
            g.drawOval(23, 15, 9, 9);
            g.drawOval(32, 15, 9, 9);
            g.drawLine(31, 19, 33, 19);
        }
        if (capacete) {
            g.setColor(new Color(255, 200, 0));
            g.fillArc(18, 4, 28, 22, 0, 180);
            g.fillRect(16, 14, 32, 4);
        }
        g.setColor(new Color(40, 30, 30));
        g.setStroke(new BasicStroke(2f));
        g.drawArc(27, 22, 10, 6, 200, 140);
        g.dispose();
        return img;
    }

    private static BufferedImage astronauta() {
        BufferedImage img = nova();
        Graphics2D g = pincel(img);
        g.setColor(new Color(150, 120, 220));
        g.fill(new RoundRectangle2D.Double(16, 32, 32, 28, 14, 14));
        g.setColor(new Color(235, 235, 245));
        g.fill(new Ellipse2D.Double(14, 4, 36, 34));
        g.setPaint(new GradientPaint(20, 12, new Color(60, 30, 120), 44, 30, new Color(160, 120, 255)));
        g.fill(new RoundRectangle2D.Double(20, 12, 24, 18, 12, 12));
        g.setColor(new Color(255, 255, 255, 170));
        g.fill(new Ellipse2D.Double(24, 14, 7, 5));
        g.setColor(new Color(255, 80, 80));
        g.fillRect(28, 42, 8, 6);
        g.dispose();
        return img;
    }

    private static BufferedImage asteroide() {
        BufferedImage img = nova();
        Graphics2D g = pincel(img);
        Random r = new Random(7);
        Polygon rocha = new Polygon();
        for (int i = 0; i < 11; i++) {
            double angulo = 2 * Math.PI * i / 11;
            double raio = 22 + r.nextInt(7);
            rocha.addPoint((int) (32 + raio * Math.cos(angulo)), (int) (32 + raio * Math.sin(angulo)));
        }
        g.setPaint(new GradientPaint(10, 10, new Color(170, 160, 150), 54, 54, new Color(70, 62, 58)));
        g.fill(rocha);
        g.setColor(new Color(60, 52, 48));
        g.setStroke(new BasicStroke(2f));
        g.draw(rocha);
        g.setColor(new Color(80, 72, 66));
        g.fill(new Ellipse2D.Double(20, 18, 10, 8));
        g.fill(new Ellipse2D.Double(36, 34, 12, 10));
        g.fill(new Ellipse2D.Double(24, 40, 6, 5));
        g.dispose();
        return img;
    }

    private static BufferedImage inimigo() {
        BufferedImage img = nova();
        Graphics2D g = pincel(img);
        g.setColor(new Color(110, 255, 160, 120));
        g.fill(new Polygon(new int[] {22, 42, 52, 12}, new int[] {38, 38, 62, 62}, 4));
        g.setPaint(new GradientPaint(0, 24, new Color(255, 90, 90), 0, 44, new Color(150, 20, 30)));
        g.fill(new Ellipse2D.Double(4, 26, 56, 18));
        g.setColor(new Color(120, 230, 255, 220));
        g.fill(new Ellipse2D.Double(20, 12, 24, 22));
        g.setColor(new Color(40, 200, 90));
        g.fill(new Ellipse2D.Double(26, 16, 12, 12));
        g.setColor(Color.BLACK);
        g.fill(new Ellipse2D.Double(28, 19, 3, 4));
        g.fill(new Ellipse2D.Double(33, 19, 3, 4));
        g.setColor(new Color(255, 230, 90));
        for (int x = 12; x <= 48; x += 12) {
            g.fill(new Ellipse2D.Double(x, 33, 5, 5));
        }
        g.dispose();
        return img;
    }

    private static int clamp(int valor) {
        return Math.max(0, Math.min(255, valor));
    }

    // ------------------------------------------------------------------
    // Pixel art (16 x 16): cada imagem é uma grade de letras; cada letra é
    // uma cor da PALETA ("." = transparente). O jogo amplia sem suavizar.
    // ------------------------------------------------------------------

    private static final java.util.Map<Character, Color> PALETA = new java.util.HashMap<>();
    static {
        PALETA.put('k', new Color(26, 16, 40));
        PALETA.put('w', new Color(250, 248, 240));
        PALETA.put('g', new Color(200, 200, 212));
        PALETA.put('G', new Color(140, 140, 160));
        PALETA.put('d', new Color(80, 76, 96));
        PALETA.put('r', new Color(232, 60, 52));
        PALETA.put('R', new Color(150, 20, 32));
        PALETA.put('o', new Color(255, 150, 30));
        PALETA.put('y', new Color(255, 220, 60));
        PALETA.put('Y', new Color(255, 250, 190));
        PALETA.put('b', new Color(60, 110, 220));
        PALETA.put('B', new Color(30, 50, 130));
        PALETA.put('c', new Color(120, 220, 255));
        PALETA.put('l', new Color(190, 235, 255));
        PALETA.put('p', new Color(176, 164, 222));
        PALETA.put('P', new Color(120, 104, 180));
        PALETA.put('q', new Color(222, 214, 248));
        PALETA.put('n', new Color(150, 90, 45));
        PALETA.put('N', new Color(95, 55, 25));
        PALETA.put('e', new Color(250, 238, 210));
        PALETA.put('E', new Color(214, 196, 160));
        PALETA.put('m', new Color(196, 98, 60));
        PALETA.put('M', new Color(160, 72, 44));
        PALETA.put('h', new Color(214, 120, 78));
        PALETA.put('s', new Color(120, 52, 34));
        PALETA.put('v', new Color(90, 200, 110));
        PALETA.put('V', new Color(40, 130, 70));
        PALETA.put('u', new Color(70, 70, 90));
        PALETA.put('U', new Color(50, 50, 66));
    }

    /** Converte uma grade de letras em imagem (1 letra = 1 pixel). */
    private static BufferedImage pixelArt(String... grade) {
        BufferedImage img = new BufferedImage(grade[0].length(), grade.length, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < grade.length; y++) {
            for (int x = 0; x < grade[y].length(); x++) {
                Color cor = PALETA.get(grade[y].charAt(x));
                if (cor != null) {
                    img.setRGB(x, y, cor.getRGB());
                }
            }
        }
        return img;
    }

    /** Nave (aponta para cima; o jogo gira). */
    private static BufferedImage pxNave() {
        return pixelArt(
                ".......kk.......",
                "......kcck......",
                "......kcck......",
                ".....kwlcwk.....",
                ".....kwllwk.....",
                "....kwwwwwwk....",
                "....kwwbbwwk....",
                "...kgwbbbbwgk...",
                "...kgwwbbwwgk...",
                "..kRgwwwwwwgRk..",
                ".kRRgwwwwwwgRRk.",
                "kRRkgwwwwwwgkRRk",
                "kRk.kgGGGGgk.kRk",
                "kk..kGkddkGk..kk",
                "....kk.kk.kk....",
                "................");
    }

    /** Nave arranhada. */
    private static BufferedImage pxNaveDano1() {
        return pixelArt(
                ".......kk.......",
                "......kcck......",
                "......kcck......",
                ".....kwlcwk.....",
                ".....kwllwk.....",
                "....kwwwwwwk....",
                "....kwdbbwwk....",
                "...kgwbbbbdgk...",
                "...kgwwbbwwgk...",
                "..kRgwwdwwwgRk..",
                ".kRRgwwwwdwgRGk.",
                "kRGkgdwwwwwgkRRk",
                "kRk.kgGGGGgk.kRk",
                "kk..kGkddkGk..kk",
                "....kk.kk.kk....",
                "................");
    }

    /** Nave muito danificada (asa quebrada e faíscas). */
    private static BufferedImage pxNaveDano2() {
        return pixelArt(
                ".......kk.......",
                "......kcck......",
                "......kcck......",
                ".....kwkcwk...y.",
                ".....kwllwk..y.y",
                "....kwwwkwwk..y.",
                "....kwdbkwwk....",
                "...kgwbbbkdgk...",
                "...kgwkbbwwdk...",
                "..kRgdkdwwkgRk..",
                "...RgwwkwdkgRGk.",
                ".kkkgdwwwdwgkRRk",
                "..k.kgGGGGgk.kRk",
                "....kGkddkGk..kk",
                "....kk.kk.kk....",
                "................");
    }

    /** Chama curta (8 x 16; a parte de cima encosta na nave). */
    private static BufferedImage pxChama0() {
        return pixelArt(
                ".yyYYyy.",
                ".yyYYyy.",
                "..yYYy..",
                "..yyyy..",
                "...rr...",
                "...rr...",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........");
    }

    /** Chama média. */
    private static BufferedImage pxChama1() {
        return pixelArt(
                ".yyYYyy.",
                ".yyYYyy.",
                "..yYYy..",
                "..yYYy..",
                "..yYYy..",
                "..yyyy..",
                "...yy...",
                "...rr...",
                "...rr...",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........");
    }

    /** Chama longa. */
    private static BufferedImage pxChama2() {
        return pixelArt(
                ".yyYYyy.",
                ".yyYYyy.",
                ".yyYYyy.",
                "..yYYy..",
                "..yYYy..",
                "..yYYy..",
                "..yyyy..",
                "...yy...",
                "...yy...",
                "...oo...",
                "...rr...",
                "...rr...",
                "........",
                "........",
                "........",
                "........");
    }

    /** Disciplina (o jogo escreve o valor na etiqueta). */
    private static BufferedImage pxLivro() {
        return pixelArt(
                "..kkkkkkkkkkkk..",
                ".kBBbbbbbbbbbbk.",
                ".kBBbbbbbbbbeek.",
                ".kBybbbbbbbbeek.",
                ".kBBbEEEEEEEeek.",
                ".kBBbeeeeeeeeek.",
                ".kBybeeeeeeeeek.",
                ".kBBbeeeeeeeeek.",
                ".kBBbeeeeeeeeek.",
                ".kBybeeeeeeeeek.",
                ".kBBbeeeeeeeeek.",
                ".kBBbeeeeeeeeek.",
                ".kBybbbbbbbbeek.",
                ".kBBbbbbbbbbeek.",
                ".kBBbbbbbbbbeek.",
                "..kkkkkkkkkkkk..");
    }

    /** Prazo de entrega: despertador bravo. */
    private static BufferedImage pxPrazo() {
        return pixelArt(
                "..kk........kk..",
                ".kRRk......kRRk.",
                ".kRkkkkkkkkkkRk.",
                "..kkrrrrrrrrkk..",
                ".krreeeeeeeerrk.",
                "krreekeeeekeerrk",
                "kreeekkeekkeeerk",
                "kreeekkeekkeeerk",
                "kreeeeeReeeeeerk",
                "kreeeeeReeeeeerk",
                "kreeeeeRRReeeerk",
                ".kreeeeeeeeeerk.",
                ".krreeeeeeeerrk.",
                "..kkrrrrrrrrkk..",
                "..kRk......kRk..",
                ".kk..........kk.");
    }

    /** Procrastinação: nuvem sonolenta soltando "z". */
    private static BufferedImage pxProcrastinacao() {
        return pixelArt(
                "...........wwww.",
                ".............w..",
                "............w...",
                ".www...kkkkwwww.",
                "..w...kppppk....",
                ".www.kpqqqppk...",
                "...kkpqqqqqppk..",
                "..kpppqqqqqppk..",
                ".kppppqqqqqpppk.",
                ".kpppkpqqqppkppk",
                ".kppppkkppkkpppk",
                ".kpppppppppppppk",
                "..kpppppPPppppk.",
                "..kpppppPPppppk.",
                "...kkkkkkkkkkk..",
                "................");
    }

    /** Pendência: formulários com carimbo. */
    private static BufferedImage pxPendencia() {
        return pixelArt(
                "..kkkkkkkkk.....",
                ".kwwwwwwwwwk....",
                ".kwwwwwwwwwek...",
                ".kwwGGGGGwwegk..",
                ".kwwwwwwwwwegEk.",
                ".kwwGGGGGwwegEk.",
                ".kwwwwwwwwwegEk.",
                ".kwwGGGGGwwegEk.",
                ".kwwwwwwwwwegEk.",
                ".kwrrrrrrrwegEk.",
                ".kwrwrrrwrwegEk.",
                ".kwrrrrrrrwegEk.",
                "..keeeeeeeeegEk.",
                "...kgggggggggEk.",
                "....kEEEEEEEEEk.",
                ".....kkkkkkkkk..");
    }

    /** Café. */
    private static BufferedImage pxCafe() {
        return pixelArt(
                ".........g......",
                ".....g....g.....",
                "......g..g......",
                ".....g....g.....",
                "......g..g......",
                "................",
                "...kkkkkkkkk....",
                "..knNNNNNNNnk...",
                "..knnnnnnnnnkk..",
                "..kwwwwwwwwwwwk.",
                "..kbbbbbbbbb.wk.",
                "..kwwwwwwwww.wk.",
                "..kwwwwwwwwwwk..",
                "..kwwwwwwwwwk...",
                ".kkkwwwwwwwkkk..",
                "kgggggggggggggk.");
    }

    /** Campus (plataforma de pouso). */
    private static BufferedImage pxPlataforma() {
        return pixelArt(
                ".kkkkkkkkkkkkkk.",
                "kouuuuuouuuuuuok",
                "kuUUUUUUUUUUUUuk",
                "kuUUUUUUUUUUUUuk",
                "kuUUUyUUUUyUUUuk",
                "kuUUUyUUUUyUUUuk",
                "kuUUUyUUUUyUUUuk",
                "koUUUyyyyyyUUUuk",
                "kuUUUyyyyyyUUUok",
                "kuUUUyUUUUyUUUuk",
                "kuUUUyUUUUyUUUuk",
                "kuUUUyUUUUyUUUuk",
                "kuUUUUUUUUUUUUuk",
                "kuUUUUUUUUUUUUuk",
                "kouuuuuuouuuuuok",
                ".kkkkkkkkkkkkkk.");
    }

    /** Terreno de Marte (se repete em todas as casas). */
    private static BufferedImage pxTerreno() {
        return pixelArt(
                "mmmmmmmmmmmmmmmm",
                "mmmmMmmMmmmmMmmm",
                "mMhMmmmmmmhmmMmm",
                "mmmmmmMMmmmmmhmm",
                "mmmMmmmmmmmmmmmh",
                "mmmmssmmmmhmmmmm",
                "mMmmshmmmmmmmmmM",
                "mmMmmMmmmmmmmmmm",
                "mmmmmmmmmmmmmmmm",
                "mmhmmMmmmmmmmMmM",
                "mmmmMmmmmmmhmmhm",
                "mMmMmmmmmMmssmmm",
                "mMmmmmmmmmmshmmm",
                "mhMmmmmmmmMmmmmm",
                "mmmmmmmmmmmmmmMm",
                "mmmmmmmmmmmmmmhm");
    }

    /** Falta (coração). */
    private static BufferedImage pxVida() {
        return pixelArt(
                "................",
                "................",
                "...kkk....kkk...",
                "..krrrk..krrrk..",
                ".krwrrrkkrrrrrk.",
                ".krwrrrrrrrrrrk.",
                ".krrrrrrrrrrrrk.",
                ".krrrrrrrrrrrRk.",
                "..krrrrrrrrrRk..",
                "...krrrrrrrRk...",
                "....krrrrrRk....",
                ".....krrrRk.....",
                "......krRk......",
                ".......kk.......",
                "................",
                "................");
    }

    /** Aviso da Semana de provas. */
    private static BufferedImage pxProva() {
        return pixelArt(
                ".....kkkkkk.....",
                "...kkrrrrrrkk...",
                "..krrrRRRRrrrk..",
                ".krrRRrwwrRRrrk.",
                ".krRrrrwwrrrRrk.",
                "krrRrrrwwrrrRrrk",
                "krRrrrrwwrrrrRrk",
                "krRrrrrwwrrrrRrk",
                "krRrrrrwwrrrrRrk",
                "krRrrrrwwrrrrRrk",
                "krrRrrrrrrrrRrrk",
                ".krRrrrwwrrrRrk.",
                ".krrRRrwwrRRrrk.",
                "..krrrRRRRrrrk..",
                "...kkrrrrrrkk...",
                ".....kkkkkk.....");
    }

    /** Créditos (moeda). */
    private static BufferedImage pxCredito() {
        return pixelArt(
                "................",
                ".....kkkkkk.....",
                "...kkyyyyyykk...",
                "..kyyyyyyyyyyk..",
                "..kyyooooooyyk..",
                ".kyyooyyyyooyyk.",
                ".kyyoooyyoooyyk.",
                ".kyyoooyyoooyyk.",
                ".kyyoooyyoooyyk.",
                ".kyyoooyyoooyyk.",
                ".kyyooyyyyooyyk.",
                "..kyyooooooyyk..",
                "..kyyyyyyyyyyk..",
                "...kkyyyyyykk...",
                ".....kkkkkk.....",
                "................");
    }

    /** Combustível (galão). */
    private static BufferedImage pxCombustivel() {
        return pixelArt(
                ".........kkk....",
                ".....kkkkGGGk...",
                "....krrrrGGGk...",
                "...kkrrrrGGGk...",
                "..krrrrrrrrrrk..",
                "..krrrrrrrrrrk..",
                "..krrrrrrrrrrk..",
                "..krrRRRRRRrrk..",
                "..krrRrRRrRrrk..",
                "..krrRRrRRRrrk..",
                "..krrRRRrRRrrk..",
                "..krrRrRRrRrrk..",
                "..krrRRRRRRrrk..",
                "..krrrrrrrrrrk..",
                "..krrrrrrrrrrk..",
                "...kkkkkkkkkk...");
    }

    /** Ícone: controles. */
    private static BufferedImage pxIconeControles() {
        return pixelArt(
                "................",
                "......kkkk......",
                ".....kggggk.....",
                ".....kgddgk.....",
                ".....kggggk.....",
                "..kkkkggggkkkk..",
                ".kggggggggggggk.",
                ".kgdggggggggdgk.",
                ".kgdggggggggdgk.",
                ".kggggggggggggk.",
                "..kkkkggggkkkk..",
                ".....kggggk.....",
                ".....kgddgk.....",
                ".....kggggk.....",
                "......kkkk......",
                "................");
    }

    /** Ícone: opcoes. */
    private static BufferedImage pxIconeOpcoes() {
        return pixelArt(
                ".......GG.......",
                "....kkkGGkkk....",
                "..GkGGGGGGGGkG..",
                "..kGGGGGGGGGGk..",
                ".kGGGGGGGGGGGGk.",
                ".kGGGGGGGGGGGGk.",
                ".kGGGGkkkkGGGGk.",
                "GGGGGGk..kGGGGGG",
                "GGGGGGk..kGGGGGG",
                ".kGGGGkkkkGGGGk.",
                ".kGGGGGGGGGGGGk.",
                ".kGGGGGGGGGGGGk.",
                "..kGGGGGGGGGGk..",
                "..GkGGGGGGGGkG..",
                "....kkkGGkkk....",
                ".......GG.......");
    }

    /** Ícone: ranking. */
    private static BufferedImage pxIconeRanking() {
        return pixelArt(
                "................",
                "....kkkkkkkk....",
                ".kkkyyyyyyyykkk.",
                "kyyyyyYyyyyyyyyk",
                "kykkyyYyyyyykkyk",
                "kykkyyYyyyyykkyk",
                "kykkyyyyyyyykkyk",
                ".k.kyyyyyyyyk.k.",
                "...kyyyyyyyyk...",
                "...kyyyyyyyk....",
                "....kyyyyyyk....",
                ".....kyyykk.....",
                "....kkkyykkk....",
                "...knnyyyynnk...",
                "...knnnnnnnnk...",
                "....kkkkkkkk....");
    }

    /** Ícone: global. */
    private static BufferedImage pxIconeGlobal() {
        return pixelArt(
                ".......kk.......",
                "....kkkbbkkk....",
                "...kbbbbbbbbk...",
                "..kbbbvvbbbbbk..",
                ".kbbbvvvbbbbbbk.",
                ".kbbbvvbbbbbbbk.",
                ".kbbbbvbbbbbbbk.",
                "kbbbbbbbbbvvbbbk",
                "kbbbbbbbbbvvvbbk",
                ".kbbbbbbbbbvbbk.",
                ".kbbbvvbbbbbbbk.",
                ".kbbbbvvbbbbbbk.",
                "..kbbbbbbbbbbk..",
                "...kbbbbbbbbk...",
                "....kkkbbkkk....",
                ".......kk.......");
    }

    /** Ícone: historico. */
    private static BufferedImage pxIconeHistorico() {
        return pixelArt(
                "......kkkk......",
                "...kkkGGGGkkk...",
                "..keeeGGGGeeek..",
                "..keeeeeeeeeek..",
                "..keeeeeeeeeek..",
                "..keeveGGGGeek..",
                "..keeeeeeeeeek..",
                "..keeeeeeeeeek..",
                "..keeveGGGGeek..",
                "..keeeeeeeeeek..",
                "..keeeeeeeeeek..",
                "..keeveGGGGeek..",
                "..keeeeeeeeeek..",
                "..keeeeeeeeeek..",
                "..keeeeeeeeeek..",
                "...kkkkkkkkkk...");
    }

    /** Ícone: conta. */
    private static BufferedImage pxIconeConta() {
        return pixelArt(
                "................",
                "......kkkk......",
                ".....keeeek.....",
                "....keeeeeek....",
                "....keeeeeek....",
                "....keekekek....",
                "....keeeeeek....",
                ".....keeeek.....",
                "....kbbbbbbk....",
                "...kbbbbbbbbk...",
                "..kbbbbbbbbbbk..",
                "..kbbbbbbbbbbk..",
                "..kbbbbbbbbbbk..",
                "..kbbbbbbbbbbk..",
                "..kbbbbbbbbbbk..",
                "...kkkbbbbkkk...");
    }

    /** Ícone: apagar. */
    private static BufferedImage pxIconeApagar() {
        return pixelArt(
                "......kkkk......",
                ".....kGGGGk.....",
                "..kkkkGGGGkkkk..",
                ".kGGGGGGGGGGGGk.",
                "..kkGGGGGGGGkk..",
                "...kGGGGGGGGk...",
                "...kGGdGGdGGk...",
                "...kGGdGGdGGk...",
                "...kGGdGGdGGk...",
                "...kGGdGGdGGk...",
                "...kGGdGGdGGk...",
                "...kGGdGGdGGk...",
                "...kGGdGGdGGk...",
                "...kGGGGGGGGk...",
                "...kGGGGGGGGk...",
                "....kkkkkkkk....");
    }

    /** Ícone: sair. */
    private static BufferedImage pxIconeSair() {
        return pixelArt(
                "....kkkkkkkkk...",
                "...knnnnnnnnnk..",
                "...knnnnnnnnnk..",
                "...knnNNNNNnnk..",
                "...knnNNNNNnnk..",
                "...knnNNNNNnnk..",
                "...knnNNNNNnnk..",
                "...knnnnnnnnnk..",
                "...knnnnnnynnk..",
                "...knnNNNNNnnk..",
                "...knnNNNNNnnk..",
                "...knnNNNNNnnk..",
                "...knnNNNNNnnk..",
                "...knnnnnnnnnk..",
                "..kknnnnnnnnnkk.",
                ".kNNNNNNNNNNNNNk");
    }

    /** Ícone: historia. */
    private static BufferedImage pxIconeHistoria() {
        return pixelArt(
                "................",
                "................",
                ".kkkkkkkkkkkkkk.",
                "keeeeeeBBeeeeeek",
                "keeeeeeBBeeeeeek",
                "keGGGGeBBeGGGGek",
                "keeeeeeBBeeeeeek",
                "keGGGGeBBeGGGGek",
                "keeeeeeBBeeeeeek",
                "keGGGGeBBeGGGGek",
                "keeeeeeBBeeeeeek",
                "keGGGGeBBeGGGGek",
                "keeeeeeBBeeeeeek",
                "keeeeeeBBeeeeeek",
                ".kkkkkkBBkkkkkk.",
                "................");
    }

    /** Formatura (capelo). */
    private static BufferedImage pxCapelo() {
        return pixelArt(
                "................",
                "................",
                "................",
                ".....kkkkkk.....",
                "...kkBBBBBBkk...",
                ".kkBBBbbbbBBBkk.",
                "kBBBBBBByBBBBBBk",
                ".kkBBBBBBBBBykk.",
                "...kBBBBBBBBky..",
                "...kBbbbbbbBky..",
                "...kBbbbbbbBky..",
                "...kBBBBBBBByyy.",
                "....kBBBBBBkyyy.",
                ".....kkkkkk.....",
                "................",
                "................");
    }

    /** Tempo (ampulheta). */
    private static BufferedImage pxAmpulheta() {
        return pixelArt(
                "...kkkkkkkkkk...",
                "..knnnnnnnnnnk..",
                "..knnnnnnnnnnk..",
                "...kllllllllk...",
                "....klyyyylk....",
                ".....kyyyyk.....",
                "......kllk......",
                "......kyyk......",
                "......kyyk......",
                "......kyyk......",
                ".....kllllk.....",
                "....kyyyyyyk....",
                "...klyyyyyylk...",
                "..knnnnnnnnnnk..",
                "..knnnnnnnnnnk..",
                "...kkkkkkkkkk...");
    }

    /** Ícone: volume. */
    private static BufferedImage pxIconeVolume() {
        return pixelArt(
                "................",
                ".........k......",
                "........kGk.....",
                ".......kGGk..w..",
                "......kGGGk...w.",
                "..kkkkGGGGkw..w.",
                ".kGGGGGGGGk.w..w",
                ".kGGGGGGGGk.w..w",
                ".kGGGGGGGGk.w..w",
                ".kGGGGGGGGk.w..w",
                ".kGGGGGGGGk.w..w",
                "..kkkkGGGGkw..w.",
                "......kGGGk...w.",
                ".......kGGk..w..",
                "........kGk.....",
                ".........k......");
    }

    /** Semestre concluído (certo). */
    private static BufferedImage pxCerto() {
        return pixelArt(
                "................",
                "................",
                "................",
                "................",
                "............kk..",
                "...........kvvk.",
                "..........kvvvk.",
                "...kk....kvvvk..",
                "..kvvk..kvvvk...",
                "..kvvvkkvvvk....",
                "...kvvvvvvk.....",
                "....kvvvvk......",
                ".....kvvk.......",
                "......kk........",
                "................",
                "................");
    }

    /** Ícone do painel da partida: casinha (volta ao menu). */
    private static BufferedImage pxIconeMenu() {
        return pixelArt(
                ".......kk.......",
                "......krrk.kk...",
                ".....krrrrkRRk..",
                "....krrrrrrRRk..",
                "...krrrrrrrRRk..",
                "..krrrrrrrrRRk..",
                ".krrrrrrrrrrrrk.",
                "krrrrrrrrrrrrrrk",
                ".kkeeeeeeeeeekk.",
                "..kelleeeellek..",
                "..kellennellek..",
                "..keeeenneeeek..",
                "..keeeenyeeeek..",
                "..keeeenneeeek..",
                "..keeeenneeeek..",
                "...kkkkkkkkkk...");
    }

    /**
     * Fundo das telas (420 x 180, ampliado 4 vezes): céu com estrelas e o
     * horizonte de Marte com crateras. Mais largo que 4:3 para cobrir celulares
     * em paisagem (até ~21:9) sem distorcer. Sorteio com semente fixa: sempre igual.
     */
    private static BufferedImage fundo() {
        int largura = 420;
        int altura = 180;
        BufferedImage img = new BufferedImage(largura, altura, BufferedImage.TYPE_INT_ARGB);
        Random sorteio = new Random(2026);
        for (int y = 0; y < altura; y++) {
            float t = y / (float) altura; // céu: roxo escuro em cima, um pouco mais claro perto do horizonte
            Color ceu = new Color((int) (14 + 22 * t), (int) (8 + 10 * t), (int) (26 + 22 * t));
            for (int x = 0; x < largura; x++) {
                img.setRGB(x, y, ceu.getRGB());
            }
        }
        Color[] estrelas = { new Color(250, 248, 240), new Color(190, 235, 255), new Color(255, 220, 60) };
        for (int i = 0; i < 160; i++) {
            int x = sorteio.nextInt(largura);
            int y = sorteio.nextInt(altura - 40);
            Color cor = estrelas[sorteio.nextInt(estrelas.length)];
            img.setRGB(x, y, cor.getRGB());
            if (i % 15 == 0 && x > 0 && x < largura - 1 && y > 0) { // algumas estrelas em cruz, maiores
                img.setRGB(x - 1, y, cor.darker().getRGB());
                img.setRGB(x + 1, y, cor.darker().getRGB());
                img.setRGB(x, y - 1, cor.darker().getRGB());
                img.setRGB(x, y + 1, cor.darker().getRGB());
            }
        }
        // Marte: um disco enorme, com só o topo aparecendo embaixo da tela
        double cx = largura / 2.0;
        double cy = altura + 150;
        double raio = 182;
        Color claro = new Color(214, 120, 78);
        Color medio = new Color(196, 98, 60);
        Color escuro = new Color(160, 72, 44);
        for (int y = 0; y < altura; y++) {
            for (int x = 0; x < largura; x++) {
                double d = Math.hypot(x + 0.5 - cx, y + 0.5 - cy);
                if (d <= raio) {
                    img.setRGB(x, y, (d > raio - 2 ? claro : (raio - d > 18 ? escuro : medio)).getRGB());
                }
            }
        }
        for (int i = 0; i < 18; i++) { // crateras
            int x = 10 + sorteio.nextInt(largura - 20);
            int y = altura - 2 - sorteio.nextInt(26);
            if (Math.hypot(x - cx, y - cy) < raio - 6) {
                int tamanho = 1 + sorteio.nextInt(3);
                for (int dx = -tamanho; dx <= tamanho; dx++) {
                    img.setRGB(x + dx, y, new Color(120, 52, 34).getRGB());
                }
                img.setRGB(x, y - 1, claro.getRGB());
            }
        }
        return img;
    }

    /** Ícones do menu pelo nome. */
    private static BufferedImage icone(String nome) {
        switch (nome) {
            case "historia": return pxIconeHistoria();
            case "controles": return pxIconeControles();
            case "opcoes": return pxIconeOpcoes();
            case "ranking": return pxIconeRanking();
            case "global": return pxIconeGlobal();
            case "historico": return pxIconeHistorico();
            case "conta": return pxIconeConta();
            case "apagar": return pxIconeApagar();
            case "volume": return pxIconeVolume();
            case "menu": return pxIconeMenu();
            default: return pxIconeSair();
        }
    }

    private static void salvar(BufferedImage img, File pasta, String nome) throws IOException {
        ImageIO.write(img, "png", new File(pasta, nome));
    }

    // ------------------------------------------------------------------
    // Sons (WAV PCM 16 bits, mono)
    // ------------------------------------------------------------------

    /** Tom com frequência variando de f0 a f1 e volume caindo até zero. */
    private static short[] tom(double segundos, double f0, double f1, double volume) {
        int n = (int) (segundos * TAXA);
        short[] amostras = new short[n];
        double fase = 0;
        for (int i = 0; i < n; i++) {
            double t = (double) i / n;
            double freq = f0 + (f1 - f0) * t;
            fase += 2 * Math.PI * freq / TAXA;
            double envelope = Math.min(1, i / (TAXA * 0.005)) * (1 - t);
            amostras[i] = (short) (Math.sin(fase) * envelope * volume * Short.MAX_VALUE);
        }
        return amostras;
    }

    /** Ruído que vai ficando grave e some: som de impacto. */
    /**
     * Trilha de fundo própria (fase 7.4): 8 compassos em lá menor, 120 bpm, em
     * loop. Baixo em onda triangular e melodia suave em onda senoidal com um
     * pouco de harmônico, no clima de "fliperama espacial". Gerada aqui, sem
     * arquivo de terceiros.
     */
    private static short[] musica() {
        double batida = 0.5; // 120 bpm
        // acordes por compasso: Am, F, C, G, Am, F, G, E (fundamental em Hz)
        double[] baixo = { 110.00, 87.31, 130.81, 98.00, 110.00, 87.31, 98.00, 82.41 };
        // melodia: 4 notas (semínimas) por compasso; 0 = pausa
        double[][] melodia = {
            { 440.00, 523.25, 659.25, 523.25 }, { 440.00, 523.25, 698.46, 659.25 },
            { 523.25, 659.25, 783.99, 659.25 }, { 587.33, 493.88, 392.00, 493.88 },
            { 440.00, 523.25, 659.25, 880.00 }, { 698.46, 659.25, 523.25, 440.00 },
            { 493.88, 587.33, 783.99, 587.33 }, { 659.25, 0, 622.25, 0 } };
        int porBatida = (int) (batida * TAXA);
        short[] saida = new short[porBatida * 4 * baixo.length];
        for (int compasso = 0; compasso < baixo.length; compasso++) {
            for (int b = 0; b < 4; b++) {
                double notaMelodia = melodia[compasso][b];
                // baixo nas batidas 1 e 3, uma oitava acima nas batidas 2 e 4
                double notaBaixo = baixo[compasso] * (b % 2 == 0 ? 1 : 2);
                for (int i = 0; i < porBatida; i++) {
                    double t = (double) i / TAXA;
                    double progresso = (double) i / porBatida;
                    double envBaixo = Math.min(1, i / (TAXA * 0.01)) * Math.pow(1 - progresso, 1.5);
                    double fase = (t * notaBaixo) % 1.0;
                    double triangulo = 4 * Math.abs(fase - 0.5) - 1;
                    double amostra = 0.22 * envBaixo * triangulo;
                    if (notaMelodia > 0) {
                        double envMelodia = Math.min(1, i / (TAXA * 0.01)) * Math.pow(1 - progresso, 0.8);
                        amostra += 0.16 * envMelodia * (Math.sin(2 * Math.PI * notaMelodia * t)
                                + 0.3 * Math.sin(4 * Math.PI * notaMelodia * t));
                    }
                    saida[(compasso * 4 + b) * porBatida + i] = (short) (Math.max(-1, Math.min(1, amostra)) * 32767 * 0.8);
                }
            }
        }
        return saida;
    }

    private static short[] ruido(double segundos, double volume) {
        int n = (int) (segundos * TAXA);
        short[] amostras = new short[n];
        Random r = new Random(3);
        double filtrado = 0;
        for (int i = 0; i < n; i++) {
            double t = (double) i / n;
            double suavizacao = 0.2 + 0.75 * t;
            filtrado = filtrado * suavizacao + (r.nextDouble() * 2 - 1) * (1 - suavizacao);
            amostras[i] = (short) (Math.max(-1, Math.min(1, filtrado * 3)) * (1 - t) * volume * Short.MAX_VALUE);
        }
        return amostras;
    }

    private static short[] juntar(short[]... partes) {
        int total = 0;
        for (short[] parte : partes) {
            total += parte.length;
        }
        short[] resultado = new short[total];
        int posicao = 0;
        for (short[] parte : partes) {
            System.arraycopy(parte, 0, resultado, posicao, parte.length);
            posicao += parte.length;
        }
        return resultado;
    }

    private static void wav(File pasta, String nome, short[] amostras) throws IOException {
        int bytesDeDados = amostras.length * 2;
        ByteBuffer b = ByteBuffer.allocate(44 + bytesDeDados).order(ByteOrder.LITTLE_ENDIAN);
        b.put("RIFF".getBytes()).putInt(36 + bytesDeDados).put("WAVE".getBytes());
        b.put("fmt ".getBytes()).putInt(16).putShort((short) 1).putShort((short) 1)
         .putInt(TAXA).putInt(TAXA * 2).putShort((short) 2).putShort((short) 16);
        b.put("data".getBytes()).putInt(bytesDeDados);
        for (short amostra : amostras) {
            b.putShort(amostra);
        }
        ByteArrayOutputStream saida = new ByteArrayOutputStream();
        saida.write(b.array());
        Files.write(new File(pasta, nome).toPath(), saida.toByteArray());
    }
}
