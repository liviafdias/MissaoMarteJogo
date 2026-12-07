package missao.telas;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;

import missao.aplicacao.Comando;
import missao.aplicacao.EstadoPartida;
import missao.aplicacao.Evento;
import missao.aplicacao.Graduacao;
import missao.aplicacao.Partida;
import missao.aplicacao.ResultadoTurno;
import missao.dominio.Direcao;
import missao.dominio.Disciplina;
import missao.dominio.ElementoEspacial;
import missao.dominio.Mapa;
import missao.dominio.Missao;
import missao.dominio.Nave;
import missao.dominio.Semestre;

/**
 * Tela da partida. Faz três coisas, e só elas:
 *  1. lê o teclado e converte a tecla em Comando (TecladoGrafico);
 *  2. entrega o comando à Partida e reage ao ResultadoTurno com mensagens,
 *     sons e efeitos visuais (MensagensDoTurno, SonsDoTurno);
 *  3. desenha o estado da missão (mapa à esquerda, painel à direita).
 *
 * Quem decide colisão, pontos, vidas e vitória é a Partida, da camada de
 * aplicação, a mesma usada pelo console na parte01. Os efeitos (piscar em
 * vermelho, "+20" subindo, nave deslizando) são só visuais: partem dos
 * eventos que a Partida informou.
 *
 * Sprint 4 (Android):
 *  - fase 7.3: em tela de toque, um DIRECIONAL (círculo) substitui os botões
 *    de direção: segurando o dedo, a nave anda casa por casa
 *    (RepeticaoDeMovimento), parando ao bater ou ao entregar no Campus.
 *    Segurar uma tecla de direção no PC faz o mesmo. Livros e café são
 *    pegos ao passar por cima (coleta automática), então só sobra o botão Sair;
 *  - em tela de toque, o painel ganha botões; cada botão vira o
 *    MESMO Comando que a tecla correspondente (o id do botão é o nome do
 *    Comando), e a Partida continua decidindo tudo;
 *  - "Sair" (abandonar) pede um segundo toque, para um toque acidental não
 *    encerrar a missão; o botão Voltar do Android faz o mesmo;
 *  - quando o app vai para segundo plano, a partida é pausada (o tempo para
 *    de contar) e, na volta, a tela espera um toque para continuar.
 *
 * Fase 7 ("Graduação em Marte"): a partida é um semestre da Graduacao. A
 * tela mostra os livros com o valor por cima, a mochila (x/capacidade), as
 * entregas, o combustível do modo Contra o tempo e o "teleporte" da nave ao
 * atravessar a borda. Quem decide tudo continua sendo a Partida: a tela só
 * pergunta, a cada quadro, se o combustível acabou (verificarCombustivel).
 */
public class TelaPartida extends TelaBase {

    private static final float LADO_MAPA = 640;
    private static final float MAPA_X = 20;
    private static final float MAPA_Y = 40;
    private static final float PAINEL_X = 690;
    private static final int MAXIMO_DE_MENSAGENS = 3;
    private static final float DURACAO_DESLIZE = 0.12f;
    private static final float DURACAO_FLASH = 0.45f;
    private static final float DURACAO_TEXTO_GANHO = 0.9f;
    /** Id do ícone de menu do painel: abandona a missão e volta ao menu. */
    private static final String MENU = "MENU";
    private static final float LADO_DO_ICONE_MENU = 52;
    private static final float TEMPO_DO_AVISO_DE_ABANDONO = 1.5f;

    private final Graduacao graduacao;
    private final Partida partida;
    private final List<String> mensagens = new ArrayList<>();
    /** Mensagens que ainda aparecem na faixa sobre o mapa, e há quanto tempo cada uma está lá (segundos). */
    private final List<String> mensagensVisiveis = new ArrayList<>();
    private final List<Float> idadeDasMensagens = new ArrayList<>();
    /** Quanto tempo a mensagem fica na faixa. */
    private static final float DURACAO_DA_MENSAGEM = 3.5f;
    private final List<TextoFlutuante> textosFlutuantes = new ArrayList<>();
    private float atrasoParaFim = -1;

    // Estado apenas visual (não afeta as regras)
    /** Fase 7.3: direcional de toque e ritmo do "segurar para andar". */
    private final DirecionalDeToque direcional = new DirecionalDeToque(PAINEL_X + 92, 112, 86);
    private final RepeticaoDeMovimento repeticao = new RepeticaoDeMovimento();
    private int ponteiroDoDirecional = -1;
    private final Vector2 dedoNoDirecional = new Vector2();
    private Direcao direcaoDoDedo;

    private float naveVisualX;
    private float naveVisualY;
    private float rotacaoNave;
    /** Fase 7.5: animação da chama e aparência de dano. */
    private float tempoDaChama;
    private float chamaForte;
    private final int vidasIniciais;
    private float flash;

    // Estado da interface de toque e da pausa (também não afeta as regras)
    private final boolean modoToque = telaDeToque();
    /** Contagem do aviso "MISSÃO ABANDONADA" antes de voltar ao menu (-1 = não está abandonando). */
    private float abandonando = -1;
    private boolean pausada;

    public TelaPartida(JogoMissaoMarte jogo, Graduacao graduacao, Partida partida) {
        super(jogo);
        this.graduacao = graduacao;
        this.partida = partida;
        Missao missao = partida.getMissao();
        naveVisualX = missao.getNave().getX();
        naveVisualY = missao.getNave().getY();
        vidasIniciais = missao.getNave().getVidas();
        // Ícone de menu no canto do painel (computador e celular): abandona a missão.
        // O texto fica vazio: quem aparece é o ícone, desenhado por cima do botão.
        botoes.adicionar(MENU, "", LARGURA - 18 - LADO_DO_ICONE_MENU, ALTURA - 28 - LADO_DO_ICONE_MENU,
                LADO_DO_ICONE_MENU, LADO_DO_ICONE_MENU);
    }

    // ------------------------------------------------------------------
    // Pausa: chamadas pelo libGDX quando o app sai e volta do primeiro plano
    // ------------------------------------------------------------------

    @Override
    public void pause() {
        if (!partida.getEstado().terminou()) {
            partida.pausar();
            pausada = true;
        }
    }

    @Override
    public void resume() {
        // Continua pausada: o jogador decide quando voltar (toque ou tecla).
    }

    // ------------------------------------------------------------------
    // Entrada: tecla -> Comando -> Partida -> reações
    // ------------------------------------------------------------------

    @Override
    protected void tratarEntrada() {
        if (partida.getEstado().terminou()) {
            return;
        }
        // Contra o tempo: o combustível acaba mesmo sem nenhum comando (a regra está na Partida)
        if (!pausada && partida.verificarCombustivel()) {
            adicionarMensagem("Combustível esgotado!");
            recursos.tocar(Som.DERROTA);
            atrasoParaFim = 1.5f;
            return;
        }
        if (pausada) {
            if (tocou() || Gdx.input.isKeyJustPressed(Input.Keys.ANY_KEY)) {
                partida.retomar();
                pausada = false;
            }
            return;
        }
        String tocado = botaoTocado();
        if (MENU.equals(tocado) || Gdx.input.isKeyJustPressed(Input.Keys.BACK)) {
            executar(Comando.ABANDONAR);
            return;
        }
        for (int tecla : TecladoGrafico.TECLAS_DE_ACAO) {
            if (Gdx.input.isKeyJustPressed(tecla)) {
                executar(TecladoGrafico.paraComando(tecla));
                return; // um comando por quadro
            }
        }
        // Movimento: direcional de toque ou tecla de direção, segurando para repetir
        Direcao pressionada = lerDirecional();
        if (pressionada == null) {
            pressionada = teclaDeDirecaoPressionada();
        }
        Direcao passo = repeticao.atualizar(pressionada, Gdx.graphics.getDeltaTime());
        if (passo != null) {
            executar(comandoPara(passo));
        }
    }

    /**
     * Lê o dedo que está no direcional (até 5 dedos na tela). O dedo é
     * "capturado" ao tocar dentro do círculo e continua valendo se arrastar
     * para fora; soltar libera.
     */
    private Direcao lerDirecional() {
        direcaoDoDedo = null;
        if (!modoToque) {
            return null;
        }
        if (ponteiroDoDirecional >= 0 && !Gdx.input.isTouched(ponteiroDoDirecional)) {
            ponteiroDoDirecional = -1;
        }
        if (ponteiroDoDirecional < 0) {
            for (int p = 0; p < 5; p++) {
                if (Gdx.input.isTouched(p)) {
                    Vector2 ponto = viewport.unproject(new Vector2(Gdx.input.getX(p), Gdx.input.getY(p)));
                    if (direcional.contem(ponto.x, ponto.y)) {
                        ponteiroDoDirecional = p;
                        break;
                    }
                }
            }
        }
        if (ponteiroDoDirecional < 0) {
            return null;
        }
        dedoNoDirecional.set(Gdx.input.getX(ponteiroDoDirecional), Gdx.input.getY(ponteiroDoDirecional));
        viewport.unproject(dedoNoDirecional);
        direcaoDoDedo = direcional.direcaoNoPonto(dedoNoDirecional.x, dedoNoDirecional.y);
        return direcaoDoDedo;
    }

    private static Direcao teclaDeDirecaoPressionada() {
        for (int tecla : TecladoGrafico.TECLAS_DE_MOVIMENTO) {
            if (Gdx.input.isKeyPressed(tecla)) {
                return TecladoGrafico.direcaoDaTecla(tecla);
            }
        }
        return null;
    }

    private static Comando comandoPara(Direcao direcao) {
        switch (direcao) {
            case CIMA:
                return Comando.MOVER_CIMA;
            case BAIXO:
                return Comando.MOVER_BAIXO;
            case ESQUERDA:
                return Comando.MOVER_ESQUERDA;
            default:
                return Comando.MOVER_DIREITA;
        }
    }

    private void executar(Comando comando) {
        if (comando.ehMovimento()) {
            rotacaoNave = rotacaoPara(comando.getDirecao());
            chamaForte = 0.3f; // chama forte durante o passo
        }
        ResultadoTurno resultado = partida.executar(comando);
        Nave nave = partida.getMissao().getNave();
        // "Freio" do segurar para andar: para ao bater ou ao entregar no Campus
        // (livros e café são coletados sem parar)
        if (resultado.contem(Evento.COLISAO) || resultado.contem(Evento.DESEMBARCOU)
                || resultado.contem(Evento.LIMITE_DO_MAPA) || !resultado.consumiuTurno()) {
            repeticao.travar();
        }
        if (resultado.contem(Evento.ATRAVESSOU_BORDA)) {
            // "teleporte": sem deslizar pelo mapa inteiro
            naveVisualX = nave.getX();
            naveVisualY = nave.getY();
        }

        // As mensagens ficam guardadas (a tela final usa a última para explicar a derrota),
        // mas na faixa sobre o mapa só aparece o aviso de nave cheia
        for (String mensagem : MensagensDoTurno.de(resultado, nave)) {
            adicionarMensagem(mensagem);
        }
        if (resultado.contem(Evento.NAVE_CHEIA)) {
            mostrarNaFaixa("Nave cheia! Entregue no Campus para pegar mais.");
        }
        for (Som som : SonsDoTurno.de(resultado)) {
            recursos.tocar(som);
        }
        if (resultado.contem(Evento.COLISAO)) {
            jogo.vibrar(150); // fase 7.4: só vibra no Android e se a opção estiver ligada
            flash = DURACAO_FLASH;
        }
        if (resultado.contem(Evento.DESEMBARCOU)) {
            textosFlutuantes.add(new TextoFlutuante("+" + resultado.pontosDesembarcados(),
                    nave.getX(), nave.getY()));
        }
        if (partida.getEstado() == EstadoPartida.ABANDONADA) {
            abandonando = TEMPO_DO_AVISO_DE_ABANDONO; // mostra "MISSÃO ABANDONADA" e volta ao menu
        } else if (partida.getEstado().terminou()) {
            atrasoParaFim = 1.5f; // deixa o jogador ver o último quadro antes do resumo
        }
    }

    /** A imagem da nave aponta para cima; gira conforme a direção do movimento. */
    private static float rotacaoPara(Direcao direcao) {
        switch (direcao) {
            case DIREITA:
                return -90;
            case BAIXO:
                return 180;
            case ESQUERDA:
                return 90;
            default:
                return 0;
        }
    }

    /** Guarda a mensagem do turno (não aparece na partida; a tela final usa a última). */
    private void adicionarMensagem(String mensagem) {
        mensagens.add(mensagem);
        while (mensagens.size() > MAXIMO_DE_MENSAGENS) {
            mensagens.remove(0);
        }
    }

    /** Mostra um aviso na faixa sobre o mapa (some sozinho). Repetido seguido, só renova o tempo. */
    private void mostrarNaFaixa(String mensagem) {
        int ultima = mensagensVisiveis.size() - 1;
        if (ultima >= 0 && mensagensVisiveis.get(ultima).equals(mensagem)) {
            idadeDasMensagens.set(ultima, 0f);
            return;
        }
        mensagensVisiveis.add(mensagem);
        idadeDasMensagens.add(0f);
        while (mensagensVisiveis.size() > MAXIMO_DE_MENSAGENS) {
            mensagensVisiveis.remove(0);
            idadeDasMensagens.remove(0);
        }
    }

    /** Envelhece as mensagens da faixa e tira as que já ficaram o tempo delas. */
    private void envelhecerMensagens(float delta) {
        for (int i = 0; i < idadeDasMensagens.size(); i++) {
            idadeDasMensagens.set(i, idadeDasMensagens.get(i) + delta);
        }
        while (!idadeDasMensagens.isEmpty() && idadeDasMensagens.get(0) > DURACAO_DA_MENSAGEM) {
            idadeDasMensagens.remove(0);
            mensagensVisiveis.remove(0);
        }
    }

    // ------------------------------------------------------------------
    // Desenho
    // ------------------------------------------------------------------

    @Override
    protected void desenhar(SpriteBatch batch, float delta) {
        atualizarAnimacoes(delta);

        Missao missao = partida.getMissao();
        Mapa mapa = missao.getMapa();
        float lado = LADO_MAPA / (mapa.getMax() - mapa.getMin() + 1);

        batch.begin();
        desenharMapa(batch, missao, lado);
        desenharEfeitos(batch, mapa, lado);
        if (!pausada) {
            envelhecerMensagens(delta);
        }
        desenharMensagensSobreOMapa(batch);
        desenharPainel(batch, missao);
        if (abandonando >= 0) {
            desenharAvisoDeAbandono(batch);
        }
        if (pausada) {
            desenharPausa(batch);
        }
        batch.end();

        if (abandonando >= 0) {
            abandonando -= delta;
            if (abandonando < 0) {
                voltarAoMenu();
            }
            return;
        }

        if (atrasoParaFim >= 0) {
            atrasoParaFim -= delta;
            if (atrasoParaFim < 0) {
                jogo.trocarTela(new TelaFimDeJogo(jogo, graduacao, partida, new ArrayList<>(mensagens)));
            }
        }
    }

    private void atualizarAnimacoes(float delta) {
        Nave nave = partida.getMissao().getNave();
        float passo = Math.min(1f, delta / DURACAO_DESLIZE);
        naveVisualX += (nave.getX() - naveVisualX) * passo;
        naveVisualY += (nave.getY() - naveVisualY) * passo;
        flash = Math.max(0, flash - delta);
        tempoDaChama += delta;
        chamaForte = Math.max(0, chamaForte - delta);
        Iterator<TextoFlutuante> it = textosFlutuantes.iterator();
        while (it.hasNext()) {
            TextoFlutuante texto = it.next();
            texto.tempo += delta;
            if (texto.tempo > DURACAO_TEXTO_GANHO) {
                it.remove();
            }
        }
    }

    private void desenharMapa(SpriteBatch batch, Missao missao, float lado) {
        Mapa mapa = missao.getMapa();

        // moldura e terreno
        batch.setColor(Paleta.BORDA_MAPA);
        batch.draw(recursos.getPixel(), MAPA_X - 3, MAPA_Y - 3, LADO_MAPA + 6, LADO_MAPA + 6);
        batch.setColor(Color.WHITE);
        for (int x = mapa.getMin(); x <= mapa.getMax(); x++) {
            for (int y = mapa.getMin(); y <= mapa.getMax(); y++) {
                batch.draw(recursos.getTerreno(), telaX(mapa, x, lado), telaY(mapa, y, lado), lado, lado);
            }
        }
        batch.draw(recursos.getPlataforma(), telaX(mapa, Mapa.BASE_X, lado), telaY(mapa, Mapa.BASE_Y, lado), lado, lado);

        // elementos (a nave é desenhada por último, por cima, com animação)
        Nave nave = missao.getNave();
        for (ElementoEspacial elemento : missao.getElementos()) {
            if (elemento == nave) {
                continue;
            }
            Texture imagem = recursos.getImagem(elemento.getSimbolo());
            if (imagem != null) {
                batch.draw(imagem, telaX(mapa, elemento.getX(), lado), telaY(mapa, elemento.getY(), lado), lado, lado);
            }
            if (elemento instanceof Disciplina) {
                desenharValorDoLivro(batch, (Disciplina) elemento, mapa, lado);
            }
        }
        desenharAvisosDeMeteoro(batch, missao, lado);

        float nx = MAPA_X + (naveVisualX - mapa.getMin()) * lado;
        float ny = MAPA_Y + (mapa.getMax() - naveVisualY) * lado;
        desenharChama(batch, nx, ny, lado);
        // fase 7.5: a aparência muda a cada falta (intacta, arranhada, muito danificada)
        Texture imagemNave = recursos.getNaveComDano(AparenciaDaNave.nivelDeDano(nave.getVidas(), vidasIniciais));
        batch.draw(imagemNave, nx, ny, lado / 2, lado / 2, lado, lado, 1f, 1f, rotacaoNave,
                0, 0, imagemNave.getWidth(), imagemNave.getHeight(), false, false);
    }

    /**
     * Fase 7.5: chama animada atrás da nave, girando junto com ela. Forte
     * enquanto a nave anda (e logo depois); parada, só um "piloto" fraco.
     */
    private void desenharChama(SpriteBatch batch, float nx, float ny, float lado) {
        boolean andando = chamaForte > 0;
        float largura = lado * (andando ? 0.42f : 0.26f);
        float altura = lado * (andando ? 0.70f : 0.30f);
        float baseDaNave = lado * 0.27f; // distância do centro da nave até a saída do propulsor
        float cx = nx + lado / 2;
        float cy = ny + lado / 2;
        Texture quadro = recursos.getChama(AparenciaDaNave.quadroDaChama(tempoDaChama));
        Color original = new Color(batch.getColor());
        batch.setColor(1f, 1f, 1f, andando ? 1f : 0.55f);
        // a origem do giro é o centro da nave: assim a chama acompanha a direção
        batch.draw(quadro, cx - largura / 2, cy - baseDaNave - altura, largura / 2, baseDaNave + altura,
                largura, altura, 1f, 1f, rotacaoNave, 0, 0, quadro.getWidth(), quadro.getHeight(), false, false);
        batch.setColor(original);
    }

    /** Base do direcional, as 4 setas (a ativa destacada) e o "botão" que acompanha o dedo. */
    private void desenharDirecional(SpriteBatch batch) {
        float cx = direcional.getCentroX();
        float cy = direcional.getCentroY();
        float r = direcional.getRaio();
        Color original = new Color(batch.getColor());

        batch.setColor(1f, 1f, 1f, 0.14f);
        batch.draw(recursos.getCirculo(), cx - r, cy - r, 2 * r, 2 * r);
        batch.setColor(1f, 1f, 1f, 0.10f);
        batch.draw(recursos.getCirculo(), cx - r * 0.62f, cy - r * 0.62f, r * 1.24f, r * 1.24f);

        float distancia = r * 0.72f;
        float tamanho = r * 0.30f;
        desenharSeta(batch, Direcao.CIMA, cx, cy + distancia, 0, tamanho);
        desenharSeta(batch, Direcao.ESQUERDA, cx - distancia, cy, 90, tamanho);
        desenharSeta(batch, Direcao.BAIXO, cx, cy - distancia, 180, tamanho);
        desenharSeta(batch, Direcao.DIREITA, cx + distancia, cy, 270, tamanho);

        float kx = cx;
        float ky = cy;
        if (ponteiroDoDirecional >= 0) {
            float dx = dedoNoDirecional.x - cx;
            float dy = dedoNoDirecional.y - cy;
            float comprimento = (float) Math.sqrt(dx * dx + dy * dy);
            float maximo = r * 0.45f;
            if (comprimento > maximo) {
                dx = dx / comprimento * maximo;
                dy = dy / comprimento * maximo;
            }
            kx += dx;
            ky += dy;
        }
        float rb = r * 0.36f;
        batch.setColor(1f, 1f, 1f, ponteiroDoDirecional >= 0 ? 0.55f : 0.35f);
        batch.draw(recursos.getCirculo(), kx - rb, ky - rb, 2 * rb, 2 * rb);
        batch.setColor(original);
    }

    private void desenharSeta(SpriteBatch batch, Direcao direcao, float x, float y, float rotacao, float tamanho) {
        if (direcao == direcaoDoDedo) {
            batch.setColor(Paleta.TEXTO_GANHO);
        } else {
            batch.setColor(1f, 1f, 1f, 0.55f);
        }
        batch.draw(recursos.getSeta(), x - tamanho / 2, y - tamanho / 2, tamanho / 2, tamanho / 2,
                tamanho, tamanho, 1f, 1f, rotacao);
    }

    /**
     * Fase 7.6: casas que a Semana de provas vai atingir no próximo turno —
     * um círculo vermelho pulsando com um "!". Só mostra o que a Missao avisou.
     */
    private void desenharAvisosDeMeteoro(SpriteBatch batch, Missao missao, float lado) {
        if (missao.getAvisosDeMeteoro().isEmpty()) {
            return;
        }
        Mapa mapa = missao.getMapa();
        float pulso = 0.55f + 0.45f * (float) Math.abs(Math.sin(tempoDaChama * 6));
        Color original = new Color(batch.getColor());
        Texture aviso = recursos.getIcone("prova");
        for (int[] casa : missao.getAvisosDeMeteoro()) {
            batch.setColor(1f, 1f, 1f, pulso);
            batch.draw(aviso, telaX(mapa, casa[0], lado), telaY(mapa, casa[1], lado), lado, lado);
        }
        batch.setColor(original);
    }

    /** O valor da disciplina escrito na etiqueta do livro. */
    private void desenharValorDoLivro(SpriteBatch batch, Disciplina livro, Mapa mapa, float lado) {
        BitmapFont fonte = recursos.getFontePequena();
        Color original = new Color(fonte.getColor());
        fonte.setColor(Paleta.TEXTO_LIVRO);
        float x = telaX(mapa, livro.getX(), lado) + lado * 0.08f;
        float y = telaY(mapa, livro.getY(), lado) + lado * 0.5f + fonte.getCapHeight() / 2;
        fonte.draw(batch, String.valueOf(livro.getPontuacao()), x, y, lado, Align.center, false);
        fonte.setColor(original);
    }

    private void desenharEfeitos(SpriteBatch batch, Mapa mapa, float lado) {
        if (flash > 0) {
            Color c = Paleta.FLASH_COLISAO;
            batch.setColor(c.r, c.g, c.b, 0.45f * flash / DURACAO_FLASH);
            batch.draw(recursos.getPixel(), MAPA_X, MAPA_Y, LADO_MAPA, LADO_MAPA);
            batch.setColor(Color.WHITE);
        }
        BitmapFont fonte = recursos.getFonteTexto();
        for (TextoFlutuante texto : textosFlutuantes) {
            float progresso = texto.tempo / DURACAO_TEXTO_GANHO;
            Color c = Paleta.TEXTO_GANHO;
            fonte.setColor(c.r, c.g, c.b, 1f - progresso);
            fonte.draw(batch, texto.texto, telaX(mapa, texto.x, lado),
                    telaY(mapa, texto.y, lado) + lado + progresso * lado, lado, Align.center, false);
        }
        fonte.setColor(Color.WHITE);
    }

    /**
     * Faixa preta semitransparente na parte de baixo do mapa, com as últimas
     * mensagens (o mapa continua aparecendo atrás). Cada mensagem some sozinha
     * depois de alguns segundos, esmaecendo no fim.
     */
    private void desenharMensagensSobreOMapa(SpriteBatch batch) {
        if (mensagensVisiveis.isEmpty()) {
            return;
        }
        BitmapFont fonte = recursos.getFontePequena();
        float largura = LADO_MAPA - 40;
        float alturaDaLinha = 24;
        float altura = mensagensVisiveis.size() * alturaDaLinha + 16;
        float x = MAPA_X + 20;
        float y = MAPA_Y + 14;
        float maisNova = idadeDasMensagens.get(idadeDasMensagens.size() - 1);
        float transparencia = Math.min(1f, (DURACAO_DA_MENSAGEM - maisNova) / 0.6f);
        batch.setColor(0f, 0f, 0f, 0.62f * transparencia);
        batch.draw(recursos.getPixel(), x, y, largura, altura);
        Color antes = new Color(fonte.getColor());
        float linha = y + altura - 8;
        for (int i = 0; i < mensagensVisiveis.size(); i++) {
            float idade = idadeDasMensagens.get(i);
            float alfa = Math.max(0f, Math.min(1f, (DURACAO_DA_MENSAGEM - idade) / 0.6f));
            boolean ultima = i == mensagensVisiveis.size() - 1;
            fonte.setColor(ultima ? 1f : 0.8f, ultima ? 1f : 0.8f, ultima ? 1f : 0.8f, alfa);
            fonte.draw(batch, mensagensVisiveis.get(i), x + 12, linha, largura - 24, Align.center, false);
            linha -= alturaDaLinha;
        }
        fonte.setColor(antes);
        batch.setColor(Color.WHITE);
    }

    /**
     * Painel da direita (HUD): só os números do jogo, com ícones. Créditos,
     * faltas (corações), lugares da nave (livros a bordo e vagas), os 6 livros
     * da entrega (acendem ao chegar no Campus) e, no Contra o tempo, o
     * combustível com uma barra. Mensagens e dicas ficam na faixa sobre o mapa.
     */
    private void desenharPainel(SpriteBatch batch, Missao missao) {
        Nave nave = missao.getNave();
        BitmapFont texto = recursos.getFonteTexto();
        BitmapFont pequena = recursos.getFontePequena();
        float largura = LARGURA - PAINEL_X - 10;

        batch.setColor(Paleta.FUNDO_PAINEL);
        batch.draw(recursos.getPixel(), PAINEL_X - 12, 20, largura + 18, ALTURA - 40);
        batch.setColor(Color.WHITE);

        float y = ALTURA - 40;
        texto.draw(batch, graduacao.getSemestre().nome(), PAINEL_X, y);
        y -= 30;
        pequena.draw(batch, partida.getPiloto() + "  |  " + graduacao.getModo(), PAINEL_X, y);
        y -= 44;

        batch.draw(recursos.getIcone("credito"), PAINEL_X, y - 30, 34, 34);
        texto.draw(batch, String.valueOf(partida.getPontos()), PAINEL_X + 44, y - 2);
        pequena.draw(batch, "créditos", PAINEL_X + 44 + 8 + larguraDe(texto, String.valueOf(partida.getPontos())), y - 8);
        y -= 40;
        pequena.draw(batch, "Curso: " + graduacao.getPontosTotais() + " pontos  |  " + partida.getMovimentos() + " passos",
                PAINEL_X, y);
        y -= 34;

        rotulo(batch, "Faltas", y);
        y -= 24;
        for (int i = 0; i < nave.getVidasMaximas(); i++) {
            batch.setColor(i < nave.getVidas() ? Color.WHITE : APAGADO);
            batch.draw(recursos.getVida(), PAINEL_X + i * 40, y - 34, 34, 34);
        }
        batch.setColor(Color.WHITE);
        y -= 50;

        rotulo(batch, "Na nave", y);
        y -= 24;
        for (int i = 0; i < nave.getCapacidade(); i++) {
            float x = PAINEL_X + i * 44;
            batch.setColor(Paleta.BORDA_BOTAO_APAGADA);
            batch.draw(recursos.getPixel(), x, y - 38, 38, 38);
            batch.setColor(0.06f, 0.03f, 0.10f, 1f);
            batch.draw(recursos.getPixel(), x + 2, y - 36, 34, 34);
            batch.setColor(Color.WHITE);
            if (i < nave.getQuantidadeEmbarcada()) {
                batch.draw(recursos.getImagem('L'), x + 3, y - 35, 32, 32);
            }
        }
        y -= 54;

        rotulo(batch, "Entregues no Campus: " + missao.getEntregues() + "/" + Semestre.DISCIPLINAS, y);
        y -= 24;
        for (int i = 0; i < Semestre.DISCIPLINAS; i++) {
            batch.setColor(i < missao.getEntregues() ? Color.WHITE : APAGADO);
            batch.draw(recursos.getImagem('L'), PAINEL_X + i * 40, y - 34, 34, 34);
        }
        batch.setColor(Color.WHITE);
        y -= 50;

        if (partida.temCombustivel()) {
            long restante = partida.getCombustivelRestanteSegundos();
            float fracao = Math.min(1f, restante / (float) graduacao.getSemestre().combustivelSegundos());
            rotulo(batch, "Combustível", y);
            y -= 24;
            batch.draw(recursos.getIcone("combustivel"), PAINEL_X, y - 32, 32, 32);
            float barraX = PAINEL_X + 40;
            float barraLargura = largura - 100;
            batch.setColor(Paleta.BORDA_BOTAO_APAGADA);
            batch.draw(recursos.getPixel(), barraX, y - 26, barraLargura, 20);
            batch.setColor(restante <= 10 ? Paleta.FLASH_COLISAO : Paleta.BORDA_MAPA);
            batch.draw(recursos.getPixel(), barraX + 2, y - 24, (barraLargura - 4) * fracao, 16);
            batch.setColor(Color.WHITE);
            texto.setColor(restante <= 10 ? Paleta.FLASH_COLISAO : Color.WHITE);
            texto.draw(batch, restante + " s", barraX + barraLargura + 8, y - 4);
            texto.setColor(Color.WHITE);
        }

        // Ícone de menu (canto do painel): só a imagem, sem caixa de botão
        for (BotoesDeToque.Botao b : botoes.todos()) {
            batch.draw(recursos.getIcone("icone_menu"), b.x, b.y, b.largura, b.altura);
        }
        if (modoToque) {
            desenharDirecional(batch);
        }
    }

    private static final Color APAGADO = new Color(0.3f, 0.3f, 0.35f, 0.55f);

    private void rotulo(SpriteBatch batch, String texto, float y) {
        BitmapFont pequena = recursos.getFontePequena();
        Color antes = new Color(pequena.getColor());
        pequena.setColor(Paleta.BORDA_MAPA);
        pequena.draw(batch, texto, PAINEL_X, y);
        pequena.setColor(antes);
    }

    private static float larguraDe(BitmapFont fonte, String texto) {
        return new GlyphLayout(fonte, texto).width;
    }

    /** Faixa preta semitransparente no meio do mapa com "MISSÃO ABANDONADA". */
    private void desenharAvisoDeAbandono(SpriteBatch batch) {
        batch.setColor(0f, 0f, 0f, 0.7f);
        batch.draw(recursos.getPixel(), MAPA_X, MAPA_Y + LADO_MAPA / 2 - 70, LADO_MAPA, 140);
        batch.setColor(Color.WHITE);
        BitmapFont titulo = recursos.getFonteTitulo();
        Color antes = new Color(titulo.getColor());
        titulo.setColor(Color.SCARLET);
        titulo.draw(batch, "MISSÃO ABANDONADA", MAPA_X, MAPA_Y + LADO_MAPA / 2 + 36, LADO_MAPA, Align.center, false);
        titulo.setColor(antes);
        recursos.getFontePequena().draw(batch, "Voltando ao menu...", MAPA_X, MAPA_Y + LADO_MAPA / 2 - 24, LADO_MAPA,
                Align.center, false);
    }

    /**
     * Fim do abandono: o semestre conta como não concluído (a Graduacao encerra
     * o curso) e o total dos semestres já concluídos vai para o ranking e o
     * servidor, como na tela de fim de jogo. Depois, o menu.
     */
    private void voltarAoMenu() {
        graduacao.concluirSemestre(partida);
        RegistroDoCurso.registrar(jogo, graduacao, new ArrayList<>(), situacao -> { });
        jogo.trocarTela(new TelaMenu(jogo));
    }

    private void desenharPausa(SpriteBatch batch) {
        batch.setColor(0, 0, 0, 0.7f);
        batch.draw(recursos.getPixel(), esquerdaVisivel(), baseVisivel(), larguraVisivel(), alturaVisivel());
        batch.setColor(Color.WHITE);
        recursos.getFonteTitulo().draw(batch, "PAUSADO", 0, ALTURA / 2 + 60, LARGURA, Align.center, false);
        recursos.getFonteTexto().draw(batch, "O tempo de jogo está parado.", 0, ALTURA / 2 - 10, LARGURA, Align.center, false);
        recursos.getFonteTexto().draw(batch, modoToque ? "Toque na tela para continuar" : "Aperte uma tecla para continuar",
                0, ALTURA / 2 - 60, LARGURA, Align.center, false);
    }

    /** Converte a coordenada do jogo em posição na tela. O y do jogo cresce para baixo; o da tela, para cima. */
    private static float telaX(Mapa mapa, int x, float lado) {
        return MAPA_X + (x - mapa.getMin()) * lado;
    }

    private static float telaY(Mapa mapa, int y, float lado) {
        return MAPA_Y + (mapa.getMax() - y) * lado;
    }

    /** "+20" que sobe e desaparece sobre a casa do embarque. */
    private static final class TextoFlutuante {
        private final String texto;
        private final int x;
        private final int y;
        private float tempo;

        private TextoFlutuante(String texto, int x, int y) {
            this.texto = texto;
            this.x = x;
            this.y = y;
        }
    }
}
