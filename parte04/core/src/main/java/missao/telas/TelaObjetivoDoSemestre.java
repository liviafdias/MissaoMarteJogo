package missao.telas;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;

import missao.aplicacao.Graduacao;
import missao.aplicacao.ModoDeJogo;
import missao.dominio.GradeDoCurso;
import missao.dominio.Semestre;

/**
 * Anúncio do semestre: antes de cada nível, mostra com os ícones do jogo o
 * valor dos livros e quantos cabem na nave, as faltas, os créditos e o
 * combustível, e um cartão para cada coisa que aparece no caminho, com
 * "NOVO!" no que estreia neste semestre. (O objetivo geral, em três passos,
 * fica na tela da História.)
 *
 * Só mostra dados do Semestre e da Graduacao; não decide nada.
 */
public class TelaObjetivoDoSemestre extends TelaBase {

    private static final float LARGURA_CARTAO = 172;
    private static final float ALTURA_CARTAO = 176;
    private static final float ESPACO_CARTAO = 10;

    private final Graduacao graduacao;

    public TelaObjetivoDoSemestre(JogoMissaoMarte jogo, Graduacao graduacao) {
        super(jogo);
        this.graduacao = graduacao;
    }

    @Override
    protected void tratarEntrada() {
        botoes.limpar();
        botoes.adicionar("trancar", "Trancar o curso", 170, 30, 300, 64);
        botoes.adicionar("decolar", "Decolar", 490, 30, 300, 64, true);
        String tocado = botaoTocado();
        if (apertou(Input.Keys.ENTER, Input.Keys.NUMPAD_ENTER, Input.Keys.SPACE) || "decolar".equals(tocado)) {
            jogo.trocarTela(new TelaPartida(jogo, graduacao, graduacao.iniciarSemestre()));
        } else if (apertou(Input.Keys.ESCAPE) || "trancar".equals(tocado)) {
            graduacao.trancar();
            jogo.trocarTela(new TelaFimDeJogo(jogo, graduacao));
        }
    }

    @Override
    protected void desenhar(SpriteBatch batch, float delta) {
        Semestre semestre = graduacao.getSemestre();
        BitmapFont pequena = recursos.getFontePequena();
        batch.begin();
        recursos.getFonteTitulo().draw(batch, semestre.nome().toUpperCase(), 0, ALTURA - 40, LARGURA, Align.center, false);
        pequena.draw(batch, "Modo " + graduacao.getModo() + "  |  Piloto: " + graduacao.getPiloto()
                + "  |  Pontos acumulados: " + graduacao.getPontosTotais(), 0, ALTURA - 100, LARGURA, Align.center, false);

        desenharLivros(batch, semestre);
        desenharRecursos(batch, semestre);
        desenharCartoes(batch, semestre);

        desenharBotoes(batch);
        batch.end();
    }

    /** Valor dos livros, quantos cabem na nave e onde entregar, com os ícones. */
    private void desenharLivros(SpriteBatch batch, Semestre semestre) {
        float y = ALTURA - 150;
        float lado = 40;
        batch.draw(recursos.getImagem('L'), 70, y - lado, lado, lado);
        texto(batch, Semestre.DISCIPLINAS + " livros, " + semestre.valorDoLivro() + " pontos cada", 118, y - 10, 200,
                Color.WHITE);
        for (int i = 0; i < semestre.capacidade(); i++) {
            batch.draw(recursos.getImagem('L'), 360 + i * 22, y - lado + 4, 32, 32);
        }
        float depoisDosLivros = 360 + (semestre.capacidade() - 1) * 22 + 40;
        texto(batch, "cabem " + semestre.capacidade() + " por vez", depoisDosLivros, y - 10, 160, Color.WHITE);
        batch.draw(recursos.getPlataforma(), 680, y - lado, lado, lado);
        texto(batch, "entregue no Campus", 728, y - 10, 180, Color.WHITE);
    }

    /** Faltas (corações), créditos (moeda) e, no Contra o tempo, combustível (galão). */
    private void desenharRecursos(SpriteBatch batch, Semestre semestre) {
        float y = 506;
        float lado = 28;
        boolean contraOTempo = graduacao.getModo() == ModoDeJogo.CONTRA_O_TEMPO;
        // No Clássico não há combustível: as duas informações ficam centralizadas
        float deslocamento = contraOTempo ? 0 : 140;
        for (int i = 0; i < Semestre.FALTAS; i++) {
            batch.draw(recursos.getVida(), 60 + deslocamento + i * (lado + 2), y - lado, lado, lado);
        }
        texto(batch, Semestre.FALTAS + " faltas por semestre", 156 + deslocamento, y - 6, 180, Color.WHITE);

        batch.draw(recursos.getIcone("credito"), 350 + deslocamento, y - lado, lado, lado);
        texto(batch, Semestre.CREDITOS_INICIAIS + " créditos: 1 por passo", 386 + deslocamento, y - 6, 220, Color.WHITE);

        if (contraOTempo) {
            batch.draw(recursos.getIcone("combustivel"), 620, y - lado, lado, lado);
            texto(batch, "Há " + semestre.combustivelSegundos() + " segundos de combustível", 656, y - 6, 290,
                    Paleta.BORDA_MAPA);
        }
    }

    /** Um cartão para cada coisa do caminho; "NOVO!" no que estreia neste semestre. */
    private void desenharCartoes(SpriteBatch batch, Semestre semestre) {
        Semestre anterior = semestre.numero() > 1 ? GradeDoCurso.semestre(semestre.numero() - 1) : null;
        int procrastinacoes = semestre.inimigos() - semestre.perseguidores();
        int procrastinacoesAntes = anterior == null ? 0 : anterior.inimigos() - anterior.perseguidores();

        java.util.List<Object[]> cartoes = new java.util.ArrayList<>();
        cartoes.add(new Object[] { recursos.getImagem('F'), "Pendência",
            "Parada no caminho. Bater é 1 falta.", anterior == null });
        if (procrastinacoes > 0) {
            cartoes.add(new Object[] { recursos.getImagem('Z'), "Procrastinação x" + procrastinacoes,
                "Vagueia sem rumo. Encostar é 1 falta.", procrastinacoesAntes == 0 });
        }
        if (semestre.perseguidores() > 0) {
            cartoes.add(new Object[] { recursos.getImagem('R'), "Prazo de entrega",
                "Persegue a nave: 1 casa a cada 3 turnos.", anterior == null || anterior.perseguidores() == 0 });
        }
        if (semestre.meteoros() > 0) {
            cartoes.add(new Object[] { recursos.getIcone("prova"), "Semana de provas",
                "Casa marcada é atingida no turno seguinte!", anterior == null || anterior.meteoros() == 0 });
        }
        if (semestre.cafes() > 0) {
            cartoes.add(new Object[] { recursos.getImagem('C'), "Café",
                "Passe por cima: devolve 1 falta.", anterior == null || anterior.cafes() == 0 });
        }

        float topo = 420;
        float larguraTotal = cartoes.size() * LARGURA_CARTAO + (cartoes.size() - 1) * ESPACO_CARTAO;
        float x = (LARGURA - larguraTotal) / 2;
        texto(batch, semestre.numero() == 1 ? "No caminho (no 1º semestre, só pendências: aproveite para treinar!)"
                : "No caminho", 0, topo + 26, LARGURA, Paleta.BORDA_MAPA);
        for (Object[] cartao : cartoes) {
            desenharCartao(batch, x, topo, (Texture) cartao[0], (String) cartao[1], (String) cartao[2], (Boolean) cartao[3]);
            x += LARGURA_CARTAO + ESPACO_CARTAO;
        }
    }

    private void desenharCartao(SpriteBatch batch, float x, float topo, Texture icone, String nome, String descricao,
                                boolean novo) {
        float y = topo - ALTURA_CARTAO;
        batch.setColor(novo ? Paleta.BORDA_MAPA : Paleta.BORDA_BOTAO_APAGADA);
        batch.draw(recursos.getPixel(), x, y, LARGURA_CARTAO, ALTURA_CARTAO);
        batch.setColor(Paleta.FUNDO_PAINEL);
        batch.draw(recursos.getPixel(), x + 2, y + 2, LARGURA_CARTAO - 4, ALTURA_CARTAO - 4);
        batch.setColor(Color.WHITE);
        float lado = 64;
        batch.draw(icone, x + (LARGURA_CARTAO - lado) / 2, topo - 12 - lado, lado, lado);
        if (novo) {
            texto(batch, "NOVO!", x + LARGURA_CARTAO - 64, topo - 8, 56, Paleta.TEXTO_GANHO);
        }
        texto(batch, nome, x + 6, topo - 86, LARGURA_CARTAO - 12, Color.WHITE);
        texto(batch, descricao, x + 6, topo - 110, LARGURA_CARTAO - 12, Color.LIGHT_GRAY);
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
