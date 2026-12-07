package missao.telas;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;

import missao.aplicacao.EstadoPartida;
import missao.aplicacao.Graduacao;
import missao.aplicacao.Partida;
import missao.dominio.GradeDoCurso;
import missao.dominio.Semestre;

/**
 * Fim de um semestre ou do curso ("Graduação em Marte").
 *
 * Três situações, decididas pela Graduacao (a tela só mostra):
 *  - semestre concluído: resumo do semestre e prévia do próximo;
 *  - Formatura (último semestre concluído) ou fim do curso (derrota ou trancamento):
 *    mostra o total, registra no ranking local e, com a conta conectada,
 *    envia ao servidor sem travar a tela.
 *
 * Pixel art: a trilha do curso (um quadro por semestre até o capelo da
 * Formatura) mostra onde a piloto está; cartões com ícones mostram pontos,
 * livros, movimentos e tempo do semestre.
 */
public class TelaFimDeJogo extends TelaBase {

    private static final float LADO_DO_QUADRO = 64;
    private static final float ESPACO_DA_TRILHA = 150;

    private final Graduacao graduacao;
    private final String titulo;
    private final Color corDoTitulo;
    /** Explicação curta abaixo do título (motivo da derrota ou parabéns). */
    private final String subtitulo;
    /** O semestre que acabou de ser jogado (0 quando o curso foi trancado entre semestres). */
    private final int semestreJogado;
    private final boolean perdeuOSemestre;
    /** Resultado do semestre jogado, ou null quando o curso foi trancado entre semestres. */
    private final Partida partida;
    private final List<String> avisos = new ArrayList<>();
    private String situacaoOnline = "";
    private float tempo;

    /** Fim da partida de um semestre. */
    public TelaFimDeJogo(JogoMissaoMarte jogo, Graduacao graduacao, Partida partida, List<String> ultimasMensagens) {
        super(jogo);
        this.graduacao = graduacao;
        this.partida = partida;
        this.semestreJogado = graduacao.getSemestre().numero();

        String nomeDoSemestre = graduacao.getSemestre().nome();
        graduacao.concluirSemestre(partida);
        EstadoPartida estado = partida.getEstado();
        perdeuOSemestre = estado != EstadoPartida.VITORIA;

        if (graduacao.getSituacao() == Graduacao.Situacao.FORMADA) {
            titulo = "FORMATURA!";
            corDoTitulo = Color.GOLD;
            subtitulo = "Parabéns, " + graduacao.getPiloto() + "! Você concluiu os "
                    + GradeDoCurso.quantidadeDeSemestres() + " semestres da Graduação em Marte.";
            encerrarCurso();
        } else if (!perdeuOSemestre) {
            titulo = nomeDoSemestre.toUpperCase() + " CONCLUÍDO!";
            corDoTitulo = Color.LIME;
            subtitulo = "Muito bem, " + graduacao.getPiloto() + "! As " + Semestre.DISCIPLINAS
                    + " disciplinas chegaram ao Campus.";
        } else {
            titulo = motivo(estado);
            corDoTitulo = Color.SCARLET;
            String ultima = ultimasMensagens.isEmpty() ? "" : ultimasMensagens.get(ultimasMensagens.size() - 1) + " ";
            subtitulo = ultima + "Os pontos do " + nomeDoSemestre + " não entram no total.";
            encerrarCurso();
        }
    }

    /** Curso trancado entre semestres (sem partida em andamento). */
    public TelaFimDeJogo(JogoMissaoMarte jogo, Graduacao graduacao) {
        super(jogo);
        this.graduacao = graduacao;
        this.partida = null;
        this.semestreJogado = 0;
        this.perdeuOSemestre = false;
        titulo = "CURSO TRANCADO";
        corDoTitulo = Color.SCARLET;
        subtitulo = "Você trancou o curso antes do " + graduacao.getSemestre().nome() + ".";
        encerrarCurso();
    }

    private static String motivo(EstadoPartida estado) {
        switch (estado) {
            case DERROTA_SEM_VIDAS:
                return "REPROVADO POR FALTAS";
            case DERROTA_SEM_PONTOS:
                return "SEM CRÉDITOS";
            case DERROTA_SEM_COMBUSTIVEL:
                return "COMBUSTÍVEL ESGOTADO";
            default:
                return "CURSO TRANCADO";
        }
    }

    /** Ranking local e envio ao servidor (Formatura ou fim do curso). */
    private void encerrarCurso() {
        RegistroDoCurso.registrar(jogo, graduacao, avisos, situacao -> situacaoOnline = situacao);
    }

    @Override
    protected void tratarEntrada() {
        botoes.limpar();
        String rotulo = graduacao.terminou() ? "Voltar ao menu" : "Próximo semestre";
        botoes.adicionar("seguir", rotulo, 330, 24, 300, 64, true);
        if (apertou(Input.Keys.ENTER, Input.Keys.NUMPAD_ENTER, Input.Keys.ESCAPE, Input.Keys.SPACE)
                || "seguir".equals(botaoTocado())) {
            if (graduacao.terminou()) {
                jogo.trocarTela(new TelaMenu(jogo));
            } else {
                jogo.trocarTela(new TelaObjetivoDoSemestre(jogo, graduacao));
            }
        }
    }

    @Override
    protected void desenhar(SpriteBatch batch, float delta) {
        tempo += delta;
        batch.begin();
        BitmapFont tituloFonte = recursos.getFonteTitulo();
        Color corOriginal = new Color(tituloFonte.getColor());
        tituloFonte.setColor(corDoTitulo);
        tituloFonte.draw(batch, titulo, 0, ALTURA - 40, LARGURA, Align.center, false);
        tituloFonte.setColor(corOriginal);
        texto(batch, subtitulo, 60, ALTURA - 104, LARGURA - 120, Color.WHITE);

        desenharTrilha(batch, 520);
        if (partida != null) {
            desenharCartoes(batch, 418);
        }
        desenharTotal(batch, 300);
        if (graduacao.terminou()) {
            float y = 250;
            for (String aviso : avisos) {
                texto(batch, aviso, 40, y, LARGURA - 80, Paleta.TEXTO_GANHO);
                y -= 24;
            }
            texto(batch, situacaoOnline, 40, y - 6, LARGURA - 80, Color.LIGHT_GRAY);
        } else {
            desenharProximo(batch, 250);
        }
        desenharBotoes(batch);
        batch.end();
    }

    /** Um quadro por semestre (concluído, perdido, próximo ou futuro) e o capelo da Formatura no fim. */
    private void desenharTrilha(SpriteBatch batch, float centroY) {
        int total = GradeDoCurso.quantidadeDeSemestres();
        float primeiroX = LARGURA / 2 - ESPACO_DA_TRILHA * total / 2f;
        int concluidos = graduacao.getSemestresConcluidos();
        // linha que liga os quadros: verde até onde a piloto chegou
        float fimVerde = primeiroX + ESPACO_DA_TRILHA * Math.max(0, concluidos);
        batch.setColor(Paleta.BORDA_BOTAO_APAGADA);
        batch.draw(recursos.getPixel(), primeiroX, centroY - 3, ESPACO_DA_TRILHA * total, 6);
        batch.setColor(Paleta.TEXTO_GANHO);
        batch.draw(recursos.getPixel(), primeiroX, centroY - 3, fimVerde - primeiroX, 6);
        batch.setColor(Color.WHITE);

        float pulso = 0.6f + 0.4f * (float) Math.abs(Math.sin(tempo * 4));
        for (int n = 1; n <= total + 1; n++) {
            float cx = primeiroX + ESPACO_DA_TRILHA * (n - 1);
            boolean formatura = n == total + 1;
            boolean concluido = formatura ? graduacao.getSituacao() == Graduacao.Situacao.FORMADA : n <= concluidos;
            boolean perdido = n == semestreJogado && perdeuOSemestre;
            boolean proximo = !graduacao.terminou() && n == graduacao.getSemestre().numero();
            Color borda = concluido ? (formatura ? Color.GOLD : Paleta.TEXTO_GANHO)
                    : perdido ? Color.SCARLET : proximo ? Paleta.BORDA_MAPA : Paleta.BORDA_BOTAO_APAGADA;
            float x = cx - LADO_DO_QUADRO / 2;
            float y = centroY - LADO_DO_QUADRO / 2;
            batch.setColor(borda);
            batch.draw(recursos.getPixel(), x - 3, y - 3, LADO_DO_QUADRO + 6, LADO_DO_QUADRO + 6);
            batch.setColor(Paleta.FUNDO_PAINEL);
            batch.draw(recursos.getPixel(), x, y, LADO_DO_QUADRO, LADO_DO_QUADRO);
            float transparencia = concluido ? 1f : proximo ? pulso : 0.35f;
            batch.setColor(1f, 1f, 1f, transparencia);
            Texture icone = formatura ? recursos.getIcone("capelo") : recursos.getImagem('L');
            batch.draw(icone, x + 8, y + 8, LADO_DO_QUADRO - 16, LADO_DO_QUADRO - 16);
            batch.setColor(Color.WHITE);
            if (concluido && !formatura) {
                batch.draw(recursos.getIcone("certo"), x + LADO_DO_QUADRO - 26, y - 6, 32, 32);
            }
            if (perdido) {
                batch.draw(recursos.getVida(), x + LADO_DO_QUADRO - 26, y - 6, 32, 32);
            }
            String rotulo = formatura ? "Formatura" : n + "º";
            texto(batch, rotulo, cx - 60, y - 12, 120, concluido || proximo ? Color.WHITE : Color.LIGHT_GRAY);
        }
    }

    /** Quatro cartões com ícone: pontos, livros entregues, movimentos e tempo do semestre jogado. */
    private void desenharCartoes(SpriteBatch batch, float topo) {
        Texture[] icones = { recursos.getIcone("credito"), recursos.getImagem('L'), recursos.getImagem('^'),
            recursos.getIcone("ampulheta") };
        String[] valores = { (perdeuOSemestre ? "" : "+") + partida.getPontos(),
            partida.getPassageirosResgatados() + "/" + Semestre.DISCIPLINAS,
            String.valueOf(partida.getMovimentos()), partida.getTempoDeJogoSegundos() + " s" };
        String[] rotulos = { perdeuOSemestre ? "não contam" : "pontos ganhos", "livros entregues",
            "movimentos", "tempo de jogo" };
        float largura = 196;
        float altura = 80;
        float espaco = 14;
        float x = (LARGURA - (4 * largura + 3 * espaco)) / 2;
        BitmapFont grande = recursos.getFonteTexto();
        for (int i = 0; i < 4; i++) {
            batch.setColor(Paleta.BORDA_BOTAO_APAGADA);
            batch.draw(recursos.getPixel(), x, topo - altura, largura, altura);
            batch.setColor(Paleta.FUNDO_PAINEL);
            batch.draw(recursos.getPixel(), x + 2, topo - altura + 2, largura - 4, altura - 4);
            batch.setColor(Color.WHITE);
            batch.draw(icones[i], x + 12, topo - altura / 2 - 22, 44, 44);
            grande.draw(batch, valores[i], x + 66, topo - 14);
            texto(batch, rotulos[i], x + 60, topo - 50, largura - 66, Color.LIGHT_GRAY);
            x += largura + espaco;
        }
    }

    /** Total do curso com a moeda e, no fim do curso, quantos semestres foram concluídos. */
    private void desenharTotal(SpriteBatch batch, float y) {
        String total = "Total do curso: " + graduacao.getPontosTotais() + " pontos";
        if (graduacao.terminou()) {
            total += "   |   " + graduacao.getSemestresConcluidos() + " de " + GradeDoCurso.quantidadeDeSemestres()
                    + " semestres   |   " + graduacao.getModo();
        }
        BitmapFont fonte = recursos.getFonteTexto();
        GlyphLayout medida = new GlyphLayout(fonte, total);
        float x = (LARGURA - medida.width - 40) / 2; // moeda colada ao texto, o conjunto centralizado
        batch.draw(recursos.getIcone("credito"), x, y - 28, 32, 32);
        fonte.draw(batch, total, x + 40, y);
    }

    /** Prévia do próximo semestre: o que estreia nele, com os ícones. */
    private void desenharProximo(SpriteBatch batch, float y) {
        Semestre proximo = graduacao.getSemestre();
        Semestre anterior = GradeDoCurso.semestre(proximo.numero() - 1);
        List<Texture> novidades = new ArrayList<>();
        List<String> nomes = new ArrayList<>();
        if (proximo.inimigos() - proximo.perseguidores() > 0 && anterior.inimigos() - anterior.perseguidores() == 0) {
            novidades.add(recursos.getImagem('Z'));
            nomes.add("Procrastinação");
        }
        if (proximo.perseguidores() > 0 && anterior.perseguidores() == 0) {
            novidades.add(recursos.getImagem('R'));
            nomes.add("Prazo de entrega");
        }
        if (proximo.meteoros() > 0 && anterior.meteoros() == 0) {
            novidades.add(recursos.getIcone("prova"));
            nomes.add("Semana de provas");
        }
        if (proximo.cafes() > 0 && anterior.cafes() == 0) {
            novidades.add(recursos.getImagem('C'));
            nomes.add("Café");
        }
        texto(batch, "Próximo: " + proximo.nome() + " | livros valem " + proximo.valorDoLivro()
                + " e a nave leva " + proximo.capacidade() + " por vez", 40, y, LARGURA - 80, Paleta.BORDA_MAPA);
        if (novidades.isEmpty()) {
            return;
        }
        float lado = 40;
        String rotulo = "Novidade: " + String.join(", ", nomes);
        float largura = novidades.size() * (lado + 8);
        float x = (LARGURA - largura) / 2;
        for (Texture icone : novidades) {
            batch.draw(icone, x, y - 30 - lado, lado, lado);
            x += lado + 8;
        }
        texto(batch, rotulo, 40, y - 30 - lado - 8, LARGURA - 80, Color.WHITE);
    }

    /** Texto pequeno, centralizado na largura dada, quebrando linhas, na cor pedida. */
    private void texto(SpriteBatch batch, String texto, float x, float y, float largura, Color cor) {
        BitmapFont fonte = recursos.getFontePequena();
        Color antes = new Color(fonte.getColor());
        fonte.setColor(cor);
        fonte.draw(batch, texto, x, y, largura, Align.center, true);
        fonte.setColor(antes);
    }
}
