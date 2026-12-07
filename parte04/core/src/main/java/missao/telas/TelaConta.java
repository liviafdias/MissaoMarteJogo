package missao.telas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;

import missao.aplicacao.online.ContaOnline;
import missao.aplicacao.online.EnderecoDoServidor;
import missao.aplicacao.online.FalhaOnline;
import missao.aplicacao.online.SessaoOnline;

/**
 * Conta online: entrar, criar conta ou sair.
 *
 * Desconectado, mostra um formulário com três campos (servidor, nome, senha)
 * e dois botões (Entrar, Criar conta). TAB ou as setas mudam o item
 * selecionado; ENTER passa para o próximo campo ou aciona o botão.
 *
 * Enquanto espera o servidor, a tela ignora o teclado e mostra "Aguarde...";
 * a resposta chega pelo JogoMissaoMarte.executarOnline, sem travar o desenho.
 *
 * Sprint 4: tocar num campo o seleciona e abre o teclado virtual; Entrar,
 * Criar conta, Sair da conta e Voltar são botões de toque (ou clique).
 */
public class TelaConta extends TelaBase {

    private static final int CAMPO_SERVIDOR = 0;
    private static final int CAMPO_NOME = 1;
    private static final int CAMPO_SENHA = 2;
    private static final int BOTAO_ENTRAR = 3;
    private static final int BOTAO_CRIAR = 4;
    private static final int TOTAL_DE_ITENS = 5;

    private final CampoDeTexto[] campos = {
        new CampoDeTexto("Servidor", 60, CampoDeTexto::caractereDeEndereco, false),
        new CampoDeTexto("Nome", 20, CampoDeTexto::caractereDeNome, false),
        new CampoDeTexto("Senha", 72, CampoDeTexto::caractereDeSenha, true),
    };

    private int selecionado = CAMPO_NOME;
    /** Áreas dos campos de texto (tocáveis, mas desenhadas como campos, não como botões). */
    private final BotoesDeToque areasDosCampos = new BotoesDeToque();
    private boolean aguardando;
    private String aviso = "";
    private Color corDoAviso = Color.WHITE;
    private float tempo;

    private final InputAdapter teclado = new InputAdapter() {
        @Override
        public boolean keyTyped(char caractere) {
            if (aguardando || conta().conectado() || selecionado > CAMPO_SENHA) {
                return false;
            }
            return campos[selecionado].digitar(caractere);
        }

        @Override
        public boolean keyDown(int tecla) {
            if (aguardando) {
                return true;
            }
            if (tecla == Input.Keys.ESCAPE || tecla == Input.Keys.BACK) {
                jogo.trocarTela(new TelaConfiguracoes(jogo));
                return true;
            }
            return conta().conectado() ? teclaConectado(tecla) : teclaFormulario(tecla);
        }
    };

    public TelaConta(JogoMissaoMarte jogo) {
        super(jogo);
        campos[CAMPO_SERVIDOR].definir(jogo.getEnderecoDoServidor());
        for (int i = 0; i <= CAMPO_SENHA; i++) {
            areasDosCampos.adicionar(String.valueOf(i), "", 190, yDoCampo(i) - 40, 580, 85);
        }
    }

    private static float yDoCampo(int campo) {
        return ALTURA - 200 - campo * 90;
    }

    private ContaOnline conta() {
        return jogo.getConta();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(teclado);
        Gdx.input.setOnscreenKeyboardVisible(!conta().conectado()); // teclado virtual no Android
    }

    @Override
    public void hide() {
        Gdx.input.setOnscreenKeyboardVisible(false);
        Gdx.input.setInputProcessor(null);
    }

    private boolean teclaConectado(int tecla) {
        if (tecla == Input.Keys.ENTER || tecla == Input.Keys.NUMPAD_ENTER) {
            sair();
        }
        return true;
    }

    private boolean teclaFormulario(int tecla) {
        switch (tecla) {
            case Input.Keys.TAB:
            case Input.Keys.DOWN:
                selecionado = (selecionado + 1) % TOTAL_DE_ITENS;
                return true;
            case Input.Keys.UP:
                selecionado = (selecionado + TOTAL_DE_ITENS - 1) % TOTAL_DE_ITENS;
                return true;
            case Input.Keys.BACKSPACE:
                if (selecionado <= CAMPO_SENHA) {
                    campos[selecionado].apagarUltimo();
                }
                return true;
            case Input.Keys.ENTER:
            case Input.Keys.NUMPAD_ENTER:
                if (selecionado == BOTAO_ENTRAR) {
                    enviar(false);
                } else if (selecionado == BOTAO_CRIAR) {
                    enviar(true);
                } else {
                    selecionado++;
                }
                return true;
            default:
                return false;
        }
    }

    /** Entra (ou cria a conta e já entra), sem travar a tela. */
    private void enviar(boolean criarConta) {
        String endereco;
        try {
            endereco = EnderecoDoServidor.normalizar(campos[CAMPO_SERVIDOR].getTexto());
        } catch (IllegalArgumentException e) {
            mostrarErro(e.getMessage());
            selecionado = CAMPO_SERVIDOR;
            return;
        }
        String nome = campos[CAMPO_NOME].getTexto().trim();
        String senha = campos[CAMPO_SENHA].getTexto();
        if (nome.isEmpty() || senha.isEmpty()) {
            mostrarErro("Preencha o nome e a senha.");
            selecionado = nome.isEmpty() ? CAMPO_NOME : CAMPO_SENHA;
            return;
        }

        jogo.usarServidor(endereco);
        campos[CAMPO_SERVIDOR].definir(endereco);
        aguardando = true;
        aviso = criarConta ? "Criando a conta... aguarde." : "Entrando... aguarde.";
        corDoAviso = Color.WHITE;

        jogo.executarOnline(servico -> {
            if (criarConta) {
                servico.cadastrar(nome, senha);
            }
            return servico.entrar(nome, senha);
        }, this::conectou, this::falhou);
    }

    private void conectou(SessaoOnline sessao) {
        aguardando = false;
        conta().iniciar(sessao);
        campos[CAMPO_SENHA].limpar(); // a senha não fica guardada na tela
        Gdx.input.setOnscreenKeyboardVisible(false);
        aviso = "Bem-vindo(a), " + sessao.nome() + "! Suas partidas serão salvas online.";
        corDoAviso = Paleta.TEXTO_GANHO;
    }

    private void falhou(FalhaOnline falha) {
        aguardando = false;
        mostrarErro(falha.getMessage());
    }

    private void sair() {
        String token = conta().getToken();
        aguardando = true;
        aviso = "Saindo... aguarde.";
        corDoAviso = Color.WHITE;
        jogo.executarOnline(servico -> {
            servico.sair(token);
            return Boolean.TRUE;
        }, ok -> saiu("Você saiu da conta. Modo convidado ativo."),
           falha -> saiu("Sessão encerrada neste aparelho (" + falha.getMessage() + ")"));
    }

    private void saiu(String mensagem) {
        aguardando = false;
        conta().encerrar(); // mesmo se o servidor não respondeu, o jogo esquece o token
        selecionado = CAMPO_NOME;
        Gdx.input.setOnscreenKeyboardVisible(true);
        aviso = mensagem;
        corDoAviso = Color.WHITE;
    }

    private void mostrarErro(String mensagem) {
        aviso = mensagem;
        corDoAviso = Color.SALMON;
    }

    private void montarBotoes() {
        botoes.limpar();
        botoes.adicionar("voltar", "Voltar", 380, 20, 200, 60);
        if (conta().conectado()) {
            botoes.adicionar("sair", "Sair da conta", 330, 300, 300, 64, true);
        } else {
            botoes.adicionar("entrar", "Entrar", 230, 205, 220, 64, true);
            botoes.adicionar("criar", "Criar conta", 510, 205, 220, 64);
        }
    }

    @Override
    protected void tratarEntrada() {
        // O teclado chega pelo InputAdapter; aqui só os toques.
        montarBotoes();
        if (aguardando) {
            return;
        }
        String botao = botaoTocado();
        if ("voltar".equals(botao)) {
            jogo.trocarTela(new TelaConfiguracoes(jogo));
        } else if ("sair".equals(botao)) {
            sair();
        } else if ("entrar".equals(botao)) {
            selecionado = BOTAO_ENTRAR;
            enviar(false);
        } else if ("criar".equals(botao)) {
            selecionado = BOTAO_CRIAR;
            enviar(true);
        } else if (botao == null && !conta().conectado()) {
            String campo = tocadoEm(areasDosCampos);
            if (campo != null) {
                selecionado = Integer.parseInt(campo);
                Gdx.input.setOnscreenKeyboardVisible(true);
            }
        }
    }

    @Override
    protected void desenhar(SpriteBatch batch, float delta) {
        tempo += delta;
        boolean cursorVisivel = ((int) (tempo * 2)) % 2 == 0;

        batch.begin();
        recursos.getFonteTitulo().draw(batch, "CONTA ONLINE", 0, ALTURA - 90, LARGURA, Align.center, false);

        if (conta().conectado()) {
            recursos.getFonteTexto().draw(batch, "Conectado como " + conta().getNome(),
                    0, ALTURA - 240, LARGURA, Align.center, false);
            recursos.getFontePequena().draw(batch, "Servidor: " + jogo.getEnderecoDoServidor(),
                    0, ALTURA - 290, LARGURA, Align.center, false);
            if (!telaDeToque()) {
                recursos.getFontePequena().draw(batch, "(ou aperte ENTER)", 0, 285, LARGURA, Align.center, false);
            }
        } else {
            float y = ALTURA - 200;
            for (int i = 0; i <= CAMPO_SENHA; i++) {
                boolean ativo = selecionado == i;
                String valor = campos[i].paraExibir() + (ativo && cursorVisivel && !aguardando ? "_" : "");
                recursos.getFontePequena().draw(batch, campos[i].getRotulo() + ":", 200, y + 30);
                recursos.getFonteTexto().draw(batch, (ativo ? "> " : "  ") + valor, 200, y);
                y -= 90;
            }
            // marca o botão selecionado pelo teclado (TAB/setas)
            if (selecionado == BOTAO_ENTRAR || selecionado == BOTAO_CRIAR) {
                float xMarca = selecionado == BOTAO_ENTRAR ? 230 : 510;
                batch.setColor(Color.WHITE);
                batch.draw(recursos.getPixel(), xMarca, 197, 220, 4);
            }
        }
        desenharBotoes(batch);

        Color corOriginal = new Color(recursos.getFonteTexto().getColor());
        recursos.getFonteTexto().setColor(corDoAviso);
        recursos.getFonteTexto().draw(batch, aviso, 40, 150, LARGURA - 80, Align.center, true);
        recursos.getFonteTexto().setColor(corOriginal);

        String ajuda;
        if (telaDeToque()) { // no celular, sem dicas de teclado
            ajuda = conta().conectado() ? "" : "Toque num campo para digitar";
        } else {
            ajuda = conta().conectado()
                    ? "ESC volta às configurações"
                    : "Clique num campo ou use TAB/setas  |  ENTER confirma  |  ESC volta";
        }
        recursos.getFontePequena().draw(batch, ajuda, 0, ALTURA - 142, LARGURA, Align.center, false);
        batch.end();
    }

}
