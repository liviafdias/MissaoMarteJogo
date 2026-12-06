package missao.telas;

import java.util.List;
import java.util.function.Function;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;

import missao.aplicacao.online.FalhaOnline;
import missao.aplicacao.online.ServicoOnline;

/**
 * Base das telas que buscam uma lista no servidor (ranking global e histórico).
 *
 * Ao abrir, dispara a busca sem travar o desenho e passa por três estados:
 * carregando, pronta ou com erro. R tenta de novo; ENTER/ESC volta ao menu.
 */
abstract class TelaConsultaOnline<T> extends TelaBase {

    private enum Estado { CARREGANDO, PRONTA, ERRO }

    private final String titulo;
    private Estado estado;
    private List<T> itens = List.of();
    private String mensagem = "";

    protected TelaConsultaOnline(JogoMissaoMarte jogo, String titulo) {
        super(jogo);
        this.titulo = titulo;
    }

    @Override
    public void show() {
        carregar();
    }

    /** Mensagem que impede a busca (ex.: precisa estar conectado), ou null para buscar. */
    protected String impedimento() {
        return null;
    }

    /** A chamada ao servidor, feita fora da thread de desenho. */
    protected abstract Function<ServicoOnline, List<T>> busca();

    /** Texto quando a lista vem vazia. */
    protected abstract String textoListaVazia();

    /** Desenha os itens a partir da altura y (topo da lista). */
    protected abstract void desenharItens(SpriteBatch batch, List<T> itens, float y);

    private void carregar() {
        String motivo = impedimento();
        if (motivo != null) {
            estado = Estado.ERRO;
            mensagem = motivo;
            return;
        }
        estado = Estado.CARREGANDO;
        jogo.executarOnline(busca(), lista -> {
            itens = lista;
            estado = Estado.PRONTA;
        }, this::falhou);
    }

    private void falhou(FalhaOnline falha) {
        estado = Estado.ERRO;
        mensagem = jogo.getConta().mensagemPara(falha);
    }

    @Override
    protected void tratarEntrada() {
        botoes.limpar();
        if (estado == Estado.ERRO) {
            botoes.adicionar("tentar", "Tentar de novo", 170, 20, 300, 64, true);
            botoes.adicionar("voltar", "Voltar ao menu", 490, 20, 300, 64);
        } else {
            botoes.adicionar("voltar", "Voltar ao menu", 330, 20, 300, 64);
        }
        String tocado = botaoTocado();
        if (apertou(Input.Keys.ENTER, Input.Keys.NUMPAD_ENTER, Input.Keys.ESCAPE, Input.Keys.SPACE)
                || "voltar".equals(tocado)) {
            jogo.trocarTela(new TelaMenu(jogo));
        } else if (estado == Estado.ERRO && (apertou(Input.Keys.R) || "tentar".equals(tocado))) {
            carregar();
        }
    }

    @Override
    protected void desenhar(SpriteBatch batch, float delta) {
        batch.begin();
        recursos.getFonteTitulo().draw(batch, titulo, 0, ALTURA - 90, LARGURA, Align.center, false);
        switch (estado) {
            case CARREGANDO:
                recursos.getFonteTexto().draw(batch, "Buscando no servidor...", 0, ALTURA / 2, LARGURA, Align.center, false);
                break;
            case ERRO:
                recursos.getFonteTexto().draw(batch, mensagem, 60, ALTURA / 2 + 20, LARGURA - 120, Align.center, true);
                break;
            default:
                if (itens.isEmpty()) {
                    recursos.getFonteTexto().draw(batch, textoListaVazia(), 0, ALTURA / 2, LARGURA, Align.center, false);
                } else {
                    desenharItens(batch, itens, ALTURA - 170);
                }
        }
        desenharBotoes(batch);
        batch.end();
    }
}
