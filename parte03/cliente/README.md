# Parte 03 — Cliente online (libGDX + servidor)

Versão gráfica da parte 02 ligada ao servidor da `parte03/servidor` (Sprint 3, issue MM-09).
A `parte02` continua intacta; esta pasta começou como uma cópia dela.

**O que a parte 03 acrescenta**

- **Conta online** (menu, opção 5): criar conta, entrar e sair. O endereço do servidor pode ser trocado na própria tela.
- **Envio automático** de cada partida terminada (vitória ou derrota) quando há alguém conectado.
- **Ranking global** (opção 3) e **Meu histórico** (opção 4), lidos do servidor.
- **Modo convidado:** sem conta, o jogo funciona igual à parte 02 e as partidas ficam só no ranking local.
- As chamadas ao servidor rodam em **outra thread**: a janela nunca congela esperando a rede.

## O que é o libGDX

Uma biblioteca Java para jogos que roda o mesmo código em desktop, Android, iOS e navegador. Ela abre a janela, desenha imagens e textos, toca sons e lê teclado/toque. O jogo diz **o que** desenhar; o libGDX cuida de **como** fazer isso em cada plataforma.

## Requisitos

- JDK 17 a 27 (testado com JDK 25)
- Internet na primeira execução (o Gradle baixa o libGDX e as bibliotecas nativas)

## Comandos (PowerShell, dentro de `parte03\cliente`)

| Comando | O que faz |
|---|---|
| `.\gradlew.bat desktop:run` | **Abre o jogo** em uma janela |
| `.\gradlew.bat core:test` | Roda os 90 testes (regras, teclas, mensagens, sons e comunicação com o servidor), sem abrir janela |
| `.\gradlew.bat build` | Compila os dois módulos e roda os testes |
| `.\gradlew.bat clean` | Apaga as pastas `build` |
| `java ferramentas/GeradorDeAssets.java` | Gera de novo as imagens e os sons em `assets/` |

Ao rodar `desktop:run`, o terminal mostra as chamadas do **ciclo de vida** com a etiqueta `CicloDeVida`: `create()`, `resize(...)`, `TelaMenu.show()` e o primeiro `render()`. Minimizar a janela gera `pause()`; restaurar gera `resume()`; fechar (ESC ou opção 7) gera `dispose()`.

## Como jogar

1. No menu, aperte **1** (Nova missão).
2. Digite o nome e aperte **ENTER**; escolha o tamanho do mapa com as **setas** e aperte **ENTER**; escolha a dificuldade com as **setas** (ou **F**, **M**, **D**) e aperte **ENTER** para decolar.
3. Mova a nave com **W/A/S/D** ou **setas**; embarque com **C** ou **espaço**; abandone com **Q** ou **ESC**.
4. Resgate todos os passageiros e volte à plataforma **L**.

No menu: **2** ranking local; **3** ranking global; **4** meu histórico; **5** conta online; **6** apaga o ranking local (pede confirmação S/N); **7** ou **ESC** sai (pede confirmação S/N).

## Jogando online

1. Inicie o servidor em outro terminal: `cd parte03\servidor` e `.\gradlew.bat bootRun`.
2. Abra o jogo (`.\gradlew.bat desktop:run`) e aperte **5** (Conta online).
3. Confira o **Servidor** (padrão `http://localhost:8080`), digite **Nome** e **Senha**. Use **TAB** ou as **setas** para trocar de campo.
4. Selecione **Criar conta** (primeira vez) ou **Entrar** e aperte **ENTER**.
5. Jogue normalmente: no fim da partida aparece "Partida salva no servidor".

**Onde fica cada informação**

| Informação | Onde fica |
|---|---|
| Endereço do servidor | Preferências do libGDX (no Windows, `%USERPROFILE%\.prefs\missao-marte-unifor`), fora do projeto. Primeira vez: variável `MISSAO_SERVIDOR` ou `http://localhost:8080` |
| Token da sessão | **Só na memória**, enquanto o jogo está aberto. Não é gravado em arquivo nem aparece em logs |
| Senha | Só é enviada no login/cadastro; o campo é apagado logo depois de entrar |

Se o servidor estiver desligado, o jogo mostra "Sem conexão com o servidor" e continua funcionando no modo convidado. Se o token expirar, o jogo pede para entrar de novo.


## Estrutura

```text
parte03/cliente/
├── settings.gradle            declara os módulos core e desktop
├── build.gradle               configurações comuns (Java 17, UTF-8)
├── gradle.properties          versões: libGDX 1.14.2, LWJGL 3.4.1, JUnit 5.11.4
├── assets/                    recursos compartilhados pelas plataformas
│   ├── fontes/                DejaVu Sans + licença
│   ├── imagens/               9 PNG gerados pelo projeto
│   └── sons/                  6 WAV gerados pelo projeto
├── ferramentas/
│   └── GeradorDeAssets.java   desenha as imagens e sintetiza os sons
├── core/                      MÓDULO CORE: o jogo, igual em qualquer plataforma
│   └── src/main/java/missao/
│       ├── dominio/           mesmo código da parte01 (não usa libGDX)
│       ├── aplicacao/         mesmo código da parte01 (não usa libGDX)
│       │   └── online/        NOVO: ServicoOnline (porta), ContaOnline, endereço e os dados trocados
│       ├── infraestrutura/    ranking em arquivo + NOVO ClienteHttpDoServidor (HTTP + JSON)
│       └── telas/             único pacote que usa o libGDX
│           ├── JogoMissaoMarte.java   classe principal (ciclo de vida, ranking, conta, thread de rede)
│           ├── Recursos.java          SpriteBatch, fontes, imagens e sons, liberados no dispose()
│           ├── TelaBase.java          base das telas (área virtual 960 x 720)
│           ├── TelaMenu.java          menu com confirmações S/N
│           ├── TelaConfiguracao.java  nome, tamanho do mapa e dificuldade
│           ├── TelaPartida.java       mapa com imagens + painel; tecla -> Comando -> Partida -> efeitos
│           ├── TelaFimDeJogo.java     resultado, ranking local e envio ao servidor
│           ├── TelaRanking.java       Top 5 local
│           ├── TelaConta.java         NOVO: entrar, criar conta, sair, endereço do servidor
│           ├── TelaConsultaOnline.java NOVO: base de telas que buscam listas no servidor
│           ├── TelaRankingGlobal.java NOVO: Top 10 do servidor
│           ├── TelaHistorico.java     NOVO: partidas do jogador conectado
│           ├── CampoDeTexto.java      NOVO: campo digitável (senha com asteriscos)
│           ├── TecladoGrafico.java    tecla -> Comando
│           ├── MensagensDoTurno.java  eventos do turno -> textos
│           ├── SonsDoTurno.java       eventos do turno -> sons
│           ├── Som.java               os 6 efeitos sonoros
│           └── Paleta.java            cores da interface
└── desktop/                   MÓDULO DESKTOP: só abre a janela
    └── src/main/java/missao/desktop/LancadorDesktop.java
```

## Testes da comunicação

`ClienteHttpDoServidorTest` sobe um **servidor HTTP falso** (o `HttpServer` que vem no JDK) e confere o que o jogo envia (método, caminho, cabeçalho `Authorization` e JSON) e como ele trata cada resposta: sucesso, 400, 401, 409, 500, resposta que não é JSON e servidor desligado. Assim os testes do cliente não dependem do Spring estar rodando.

## Dependências

| Módulo | Dependência | Para que serve |
|---|---|---|
| `core` | `gdx` | API do libGDX (telas, desenho, entrada) |
| `core` | `gdx-freetype` | Gera fontes com acentos a partir do arquivo `.ttf` |
| `desktop` | `gdx-backend-lwjgl3` | Abre a janela e liga o libGDX ao sistema operacional |
| `desktop` | `gdx-platform` e `gdx-freetype-platform` (`natives-desktop`) | Bibliotecas nativas de gráficos e de fontes para desktop |

**Ajuste para Java 25:** o libGDX 1.14.2 traz o LWJGL 3.3.x, que não roda no Java 25 ou mais novo. O `desktop/build.gradle` força o LWJGL 3.4.1 (definido em `gradle.properties`).

## Origem dos recursos

| Recurso | Origem | Licença |
|---|---|---|
| `assets/imagens/*.png` (nave, professor, engenheiro, astronauta, asteroide, inimigo, plataforma, terreno, vida) | **Gerados pelo projeto** em `ferramentas/GeradorDeAssets.java` (desenho com Java 2D) | Próprios |
| `assets/sons/*.wav` (mover, embarcar, colisão, limite, vitória, derrota) | **Gerados pelo projeto** em `ferramentas/GeradorDeAssets.java` (síntese de ondas e ruído) | Próprios |
| `assets/fontes/DejaVuSans.ttf` e `DejaVuSans-Bold.ttf` | [DejaVu Fonts](https://dejavu-fonts.github.io/) | Bitstream Vera (livre), ver `LICENCA-DejaVu.txt` |
