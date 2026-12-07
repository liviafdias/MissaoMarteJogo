import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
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

        salvar(nave(), imagens, "nave.png");
        salvar(pessoa(new Color(240, 200, 40), true, false), imagens, "professor.png");
        salvar(pessoa(new Color(90, 200, 70), false, true), imagens, "engenheiro.png");
        salvar(astronauta(), imagens, "astronauta.png");
        salvar(asteroide(), imagens, "asteroide.png");
        salvar(inimigo(), imagens, "inimigo.png");
        salvar(plataforma(), imagens, "plataforma.png");
        salvar(terreno(), imagens, "terreno.png");
        salvar(coracao(), imagens, "vida.png");
        salvar(livro(), imagens, "livro.png"); // fase 7: disciplina (o valor é escrito por cima no jogo)
        // fase 7.5: nave sem chama em 3 estados de dano + 3 quadros da chama animada
        for (int dano = 0; dano <= 2; dano++) {
            salvar(naveComDano(dano), imagens, "nave_dano" + dano + ".png");
        }
        for (int quadro = 0; quadro < 3; quadro++) {
            salvar(chama(quadro), imagens, "chama" + quadro + ".png");
        }
        // Vilões da Graduação em Marte e o café
        salvar(prazo(), imagens, "prazo.png");                   // Prazo de entrega (persegue)
        salvar(procrastinacao(), imagens, "procrastinacao.png"); // Procrastinação (vagueia)
        salvar(pendencia(), imagens, "pendencia.png");           // Pendência (obstáculo)
        salvar(cafe(), imagens, "cafe.png");                     // Café (devolve 1 falta)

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

    private static BufferedImage nave() {
        BufferedImage img = nova();
        Graphics2D g = pincel(img);
        // chama do propulsor
        g.setPaint(new GradientPaint(32, 46, new Color(255, 220, 80), 32, 62, new Color(255, 80, 0, 0)));
        g.fill(new Polygon(new int[] {24, 40, 32}, new int[] {46, 46, 62}, 3));
        // asas
        g.setColor(new Color(0, 150, 190));
        g.fill(new Polygon(new int[] {32, 56, 46, 18, 8}, new int[] {20, 48, 48, 48, 48}, 5));
        // corpo
        g.setPaint(new GradientPaint(20, 0, new Color(170, 250, 255), 44, 0, new Color(0, 190, 230)));
        Path2D corpo = new Path2D.Double();
        corpo.moveTo(32, 4);
        corpo.curveTo(44, 16, 44, 36, 40, 50);
        corpo.lineTo(24, 50);
        corpo.curveTo(20, 36, 20, 16, 32, 4);
        g.fill(corpo);
        // cabine
        g.setColor(new Color(20, 40, 80));
        g.fill(new Ellipse2D.Double(27, 18, 10, 13));
        g.setColor(new Color(255, 255, 255, 160));
        g.fill(new Ellipse2D.Double(29, 20, 4, 5));
        g.dispose();
        return img;
    }

    /**
     * Fase 7.5: a mesma nave, sem a chama (que vira animação à parte), com marcas
     * de dano: 0 = intacta, 1 = arranhada (riscos e um amassado), 2 = muito
     * danificada (rachaduras, fuligem, ponta da asa quebrada, cabine trincada).
     */
    private static BufferedImage naveComDano(int dano) {
        BufferedImage img = nova();
        Graphics2D g = pincel(img);
        // asas (com dano 2, a ponta da asa direita foi arrancada)
        g.setColor(dano >= 1 ? new Color(0, 125, 160) : new Color(0, 150, 190));
        if (dano >= 2) {
            g.fill(new Polygon(new int[] {32, 47, 44, 18, 8}, new int[] {20, 38, 48, 48, 48}, 5));
        } else {
            g.fill(new Polygon(new int[] {32, 56, 46, 18, 8}, new int[] {20, 48, 48, 48, 48}, 5));
        }
        // corpo
        Color claro = dano >= 1 ? new Color(150, 220, 230) : new Color(170, 250, 255);
        Color escuro = dano >= 1 ? new Color(0, 160, 195) : new Color(0, 190, 230);
        g.setPaint(new GradientPaint(20, 0, claro, 44, 0, escuro));
        Path2D corpo = new Path2D.Double();
        corpo.moveTo(32, 4);
        corpo.curveTo(44, 16, 44, 36, 40, 50);
        corpo.lineTo(24, 50);
        corpo.curveTo(20, 36, 20, 16, 32, 4);
        g.fill(corpo);
        // cabine
        g.setColor(new Color(20, 40, 80));
        g.fill(new Ellipse2D.Double(27, 18, 10, 13));
        g.setColor(new Color(255, 255, 255, 160));
        g.fill(new Ellipse2D.Double(29, 20, 4, 5));
        if (dano >= 1) {
            g.setStroke(new BasicStroke(1.4f));
            g.setColor(new Color(40, 50, 60, 200));
            g.drawLine(25, 34, 30, 40);   // riscos no corpo
            g.drawLine(36, 28, 39, 33);
            g.setColor(new Color(60, 70, 80, 170));
            g.fill(new Ellipse2D.Double(12, 42, 7, 5)); // amassado na asa esquerda
        }
        if (dano >= 2) {
            g.setStroke(new BasicStroke(1.6f));
            g.setColor(new Color(25, 25, 30, 230));
            g.drawPolyline(new int[] {33, 30, 34, 31}, new int[] {12, 22, 30, 44}, 4); // rachadura longa
            g.drawLine(29, 21, 35, 27);   // cabine trincada
            g.setColor(new Color(30, 30, 30, 150)); // fuligem
            g.fill(new Ellipse2D.Double(36, 38, 9, 8));
            g.fill(new Ellipse2D.Double(21, 26, 6, 6));
            g.setColor(new Color(255, 140, 40, 220)); // faísca na asa quebrada
            g.fill(new Ellipse2D.Double(44, 37, 4, 4));
        }
        g.dispose();
        return img;
    }

    /**
     * Fase 7.5: quadro da chama do propulsor, numa imagem própria (32 x 64) com a
     * base larga em cima e a ponta embaixo. O jogo a desenha logo atrás da nave,
     * girando junto com ela; 3 comprimentos alternados dão a animação.
     */
    private static BufferedImage chama(int quadro) {
        BufferedImage img = new BufferedImage(32, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = pincel(img);
        int[] comprimento = { 52, 63, 42 };
        int ponta = comprimento[quadro];
        g.setPaint(new GradientPaint(16, 0, new Color(255, 225, 80), 16, ponta, new Color(255, 60, 0, 0)));
        g.fill(new Polygon(new int[] {3, 29, 16}, new int[] {0, 0, ponta}, 3));
        g.setPaint(new GradientPaint(16, 0, new Color(255, 255, 230), 16, ponta * 2 / 3, new Color(255, 190, 60, 0)));
        g.fill(new Polygon(new int[] {9, 23, 16}, new int[] {0, 0, ponta * 2 / 3}, 3));
        g.dispose();
        return img;
    }

    /**
     * Fase 7.6: "Época de avaliação", uma caneta vermelha de correção com olhos
     * bravos, inclinada como quem vem riscar a prova.
     */
    /** "Prazo de entrega": relógio vermelho com olhos bravos e ponteiros quase na meia-noite. */
    private static BufferedImage prazo() {
        BufferedImage img = nova();
        Graphics2D g = pincel(img);
        g.setColor(new Color(120, 10, 20));
        g.fill(new Ellipse2D.Double(8, 4, 16, 14));
        g.fill(new Ellipse2D.Double(40, 4, 16, 14));
        g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(18, 52, 12, 60);
        g.drawLine(46, 52, 52, 60);
        g.setPaint(new GradientPaint(0, 8, new Color(250, 70, 60), 0, 58, new Color(160, 15, 25)));
        g.fill(new Ellipse2D.Double(6, 8, 52, 50));
        g.setColor(new Color(255, 245, 230));
        g.fill(new Ellipse2D.Double(12, 14, 40, 38));
        g.setColor(Color.BLACK);
        g.fill(new Ellipse2D.Double(21, 24, 6, 7));
        g.fill(new Ellipse2D.Double(37, 24, 6, 7));
        g.setStroke(new BasicStroke(2.5f));
        g.drawLine(18, 20, 28, 24);
        g.drawLine(46, 20, 36, 24);
        g.setColor(new Color(200, 0, 0));
        g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(32, 40, 32, 31);
        g.drawLine(32, 40, 39, 44);
        g.dispose();
        return img;
    }

    /** "Procrastinação": nuvem sonolenta, de olhos fechados, soltando "z". */
    private static BufferedImage procrastinacao() {
        BufferedImage img = nova();
        Graphics2D g = pincel(img);
        g.setColor(new Color(150, 140, 190));
        g.fill(new Ellipse2D.Double(6, 26, 26, 24));
        g.fill(new Ellipse2D.Double(18, 16, 30, 30));
        g.fill(new Ellipse2D.Double(34, 26, 24, 24));
        g.fill(new RoundRectangle2D.Double(10, 36, 46, 18, 16, 16));
        g.setColor(new Color(205, 198, 235));
        g.fill(new Ellipse2D.Double(21, 19, 22, 18));
        g.setColor(new Color(50, 40, 80));
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawArc(20, 34, 9, 6, 180, 180);
        g.drawArc(35, 34, 9, 6, 180, 180);
        g.fill(new Ellipse2D.Double(29, 42, 7, 6));
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2f));
        desenharZ(g, 46, 8, 8);
        desenharZ(g, 54, 1, 6);
        g.dispose();
        return img;
    }

    private static void desenharZ(Graphics2D g, int x, int y, int t) {
        g.drawLine(x, y, x + t, y);
        g.drawLine(x + t, y, x, y + t);
        g.drawLine(x, y + t, x + t, y + t);
    }

    /** "Pendência": pilha de formulários com um carimbo vermelho. */
    private static BufferedImage pendencia() {
        BufferedImage img = nova();
        Graphics2D g = pincel(img);
        for (int i = 3; i >= 0; i--) {
            int d = i * 3;
            g.setColor(new Color(170, 165, 150));
            g.fill(new RoundRectangle2D.Double(10 + d, 10 + d, 38, 46, 4, 4));
            g.setColor(new Color(245, 240, 225));
            g.fill(new RoundRectangle2D.Double(11 + d, 11 + d, 36, 44, 4, 4));
        }
        g.setColor(new Color(120, 120, 140));
        g.setStroke(new BasicStroke(2f));
        for (int linha = 0; linha < 5; linha++) {
            g.drawLine(16, 18 + linha * 7, 40, 18 + linha * 7);
        }
        g.rotate(Math.toRadians(-18), 30, 42);
        g.setColor(new Color(210, 20, 30, 220));
        g.setStroke(new BasicStroke(3f));
        g.drawRoundRect(14, 34, 32, 14, 4, 4);
        g.drawLine(18, 41, 42, 41);
        g.dispose();
        return img;
    }

    /** "Café": xícara fumegante. */
    private static BufferedImage cafe() {
        BufferedImage img = nova();
        Graphics2D g = pincel(img);
        g.setColor(new Color(255, 255, 255, 200));
        g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawArc(22, 6, 8, 8, 90, 180);
        g.drawArc(22, 12, 8, 8, 270, 180);
        g.drawArc(34, 4, 8, 8, 90, 180);
        g.drawArc(34, 10, 8, 8, 270, 180);
        g.setColor(new Color(210, 210, 220));
        g.fill(new Ellipse2D.Double(6, 50, 52, 10));
        g.setColor(new Color(245, 245, 250));
        g.fill(new RoundRectangle2D.Double(12, 24, 34, 30, 12, 12));
        g.setStroke(new BasicStroke(5f));
        g.drawArc(40, 30, 14, 14, -90, 180);
        g.setColor(new Color(110, 60, 30));
        g.fill(new Ellipse2D.Double(14, 24, 30, 8));
        g.setColor(new Color(40, 90, 170));
        g.fillRect(12, 40, 34, 4);
        g.dispose();
        return img;
    }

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

    private static BufferedImage plataforma() {
        BufferedImage img = nova();
        Graphics2D g = pincel(img);
        g.setColor(new Color(60, 60, 70));
        g.fill(new Ellipse2D.Double(4, 4, 56, 56));
        g.setColor(new Color(245, 150, 30));
        g.setStroke(new BasicStroke(4f));
        g.draw(new Ellipse2D.Double(7, 7, 50, 50));
        g.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(24, 18, 24, 46);
        g.drawLine(24, 46, 42, 46);
        g.dispose();
        return img;
    }

    /** Livro de capa azul com uma etiqueta clara no centro, onde o jogo escreve o valor. */
    private static BufferedImage livro() {
        BufferedImage img = nova();
        Graphics2D g = pincel(img);
        // páginas (aparecem à direita e embaixo da capa)
        g.setColor(new Color(240, 236, 220));
        g.fill(new RoundRectangle2D.Double(14, 10, 42, 48, 6, 6));
        // capa
        g.setColor(new Color(40, 95, 205));
        g.fill(new RoundRectangle2D.Double(9, 6, 42, 48, 8, 8));
        // lombada
        g.setColor(new Color(25, 60, 140));
        g.fill(new RoundRectangle2D.Double(9, 6, 9, 48, 6, 6));
        // etiqueta para o valor
        g.setColor(new Color(255, 248, 225));
        g.fill(new RoundRectangle2D.Double(21, 17, 26, 24, 6, 6));
        g.setColor(new Color(245, 150, 30));
        g.setStroke(new BasicStroke(2f));
        g.draw(new RoundRectangle2D.Double(21, 17, 26, 24, 6, 6));
        g.dispose();
        return img;
    }

    private static BufferedImage terreno() {
        BufferedImage img = nova();
        Random r = new Random(11);
        for (int y = 0; y < LADO; y++) {
            for (int x = 0; x < LADO; x++) {
                int variacao = r.nextInt(18) - 9;
                img.setRGB(x, y, new Color(clamp(92 + variacao), clamp(45 + variacao / 2), clamp(36 + variacao / 2)).getRGB());
            }
        }
        Graphics2D g = pincel(img);
        g.setColor(new Color(70, 32, 26));
        g.fill(new Ellipse2D.Double(10, 40, 9, 6));
        g.fill(new Ellipse2D.Double(44, 14, 6, 4));
        g.setColor(new Color(120, 62, 48));
        g.fill(new Ellipse2D.Double(36, 44, 5, 3));
        g.dispose();
        return img;
    }

    private static BufferedImage coracao() {
        BufferedImage img = nova();
        Graphics2D g = pincel(img);
        Path2D forma = new Path2D.Double();
        forma.moveTo(32, 56);
        forma.curveTo(4, 36, 6, 8, 24, 10);
        forma.curveTo(30, 11, 32, 16, 32, 18);
        forma.curveTo(32, 16, 34, 11, 40, 10);
        forma.curveTo(58, 8, 60, 36, 32, 56);
        g.setPaint(new GradientPaint(0, 8, new Color(255, 110, 120), 0, 56, new Color(190, 20, 40)));
        g.fill(forma);
        g.setColor(new Color(255, 255, 255, 150));
        g.fill(new Ellipse2D.Double(16, 16, 9, 7));
        g.dispose();
        return img;
    }

    private static int clamp(int valor) {
        return Math.max(0, Math.min(255, valor));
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
