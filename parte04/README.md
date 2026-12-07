# Parte 04 — Android (libGDX)

O mesmo jogo da `parte03/cliente`, agora também no **Android** (Sprint 4, issues MM-10 a MM-12).
A `parte03` continua intacta; esta pasta começou como uma cópia dela e ganhou o módulo `android`.

> **Situação atual: fase 6 completa — MM-10 (módulo Android), MM-11 (controles por toque, rotação e pausa) e MM-12 (validação e limitações).**

**Como o código é reaproveitado:** o módulo `android` tem **uma classe** (`AndroidLauncher`), que faz no celular o mesmo papel do `LancadorDesktop` no computador: configura a tela e entrega o jogo do `core` ao libGDX. Domínio, aplicação, telas, ranking e comunicação com o servidor são os **mesmos arquivos** nas duas plataformas.

## O que é o libGDX

Uma biblioteca Java para jogos que roda o mesmo código em desktop, Android, iOS e navegador. Ela abre a janela, desenha imagens e textos, toca sons e lê teclado/toque. O jogo diz **o que** desenhar; o libGDX cuida de **como** fazer isso em cada plataforma.

## Requisitos

| Para | Precisa de |
|---|---|
| Desktop | JDK 17 a 27 (testado com JDK 25) e internet na primeira execução |
| Android | Também o **Android Studio** com o **Android SDK 36** (Android 16) e um **emulador** (ou celular com depuração USB) |

| Configuração Android | Valor |
|---|---|
| Plugin Android (AGP) | 9.3.3 (a versão usada pelo gerador oficial do libGDX) |
| Gradle | 9.8.0 (o AGP 9.3 exige 9.5 ou mais novo) |
| `compileSdk` / `targetSdk` | 36 |
| `minSdk` | 26 (Android 8.0): tem `java.time` e `java.nio.file`, usados pelo core |
| Java | 17 (fontes e bytecode) |
| Arquiteturas | `armeabi-v7a`, `arm64-v8a`, `x86`, `x86_64` (celulares e emuladores) |

**Sem o Android SDK, o desktop continua funcionando:** o `settings.gradle` só inclui o módulo `android` se encontrar o SDK (no `local.properties` criado pelo Android Studio ou nas variáveis `ANDROID_HOME`/`ANDROID_SDK_ROOT`). Caso contrário, mostra um aviso e segue só com `core` e `desktop`.

## Comandos (PowerShell, dentro de `parte04`)

| Comando | O que faz |
|---|---|
| `.\gradlew.bat desktop:run` | **Abre o jogo** em uma janela |
| `.\gradlew.bat core:test` | Roda os 152 testes (regras, semestres, combustível, perseguidores, meteoros, toque, mensagens, sons e comunicação com o servidor), sem abrir janela |
| `.\gradlew.bat android:assembleDebug` | **Gera o APK de depuração** em `android\build\outputs\apk\debug\android-debug.apk` |
| `.\gradlew.bat android:installDebug` | Gera e instala o APK no emulador/celular conectado |
| `.\gradlew.bat build` | Compila todos os módulos e roda os testes |
| `.\gradlew.bat clean` | Apaga as pastas `build` |
| `java ferramentas/GeradorDeAssets.java` | Gera de novo as imagens e os sons em `assets/` |

Ao rodar `desktop:run`, o terminal mostra as chamadas do **ciclo de vida** com a etiqueta `CicloDeVida`: `create()`, `resize(...)`, `TelaMenu.show()` e o primeiro `render()`. Minimizar a janela gera `pause()`; restaurar gera `resume()`; fechar (ESC ou opção 7) gera `dispose()`.

## Rodando no Android

1. Abra a pasta `parte04` no Android Studio (**File > Open**). Na primeira vez ele sincroniza o Gradle e cria o `local.properties` com o caminho do SDK (esse arquivo é da sua máquina e fica fora do Git).
2. Crie um emulador em **Device Manager** (por exemplo, um Pixel com Android 16 / API 36, imagem x86_64) e ligue-o.
3. Escolha a configuração **android** na barra de cima e clique em **Run** (▶), ou rode `.\gradlew.bat android:installDebug` com o emulador ligado.

**Servidor no emulador:** dentro do emulador, `localhost` é o próprio celular virtual. O computador é visto como **`10.0.2.2`**, por isso o Android usa `http://10.0.2.2:8080` como servidor padrão. Num celular de verdade (mesma rede Wi-Fi), troque o endereço na tela **Conta online** pelo IP do computador (ex.: `http://192.168.0.10:8080`).

**HTTP só na depuração:** o Android bloqueia HTTP sem criptografia por padrão. O arquivo `android/debug/AndroidManifest.xml` libera HTTP **apenas no APK de depuração**, para falar com o servidor local de testes. O APK de release continua bloqueando, e em produção o servidor usaria HTTPS.

### Controles por toque (MM-11)

| Tela | No celular (toque) | No computador |
|---|---|---|
| Menu | Botões das 10 opções; Sim/Não nas confirmações | Número da opção (0 = Sair), ou clique |
| Nova missão | Nome pelo teclado virtual (abre sozinho); botões Voltar, -, +, Fácil/Médio/Difícil, Avançar, Decolar | Teclado como antes, ou clique |
| Partida | **Direcional** no painel (fase 7.3): segure o dedo numa direção e a nave anda casa por casa; ela para ao bater, ao chegar num livro (se couber) ou ao entregar no Campus, e para continuar basta soltar e tocar de novo. Ao lado: **Pegar** (embarcar) e **Sair** (abandonar; pede um 2º toque) | WASD/setas (segurar também repete), C/espaço, ESC/Q |
| Conta online | Tocar num campo abre o teclado virtual; botões Entrar, Criar conta, Sair da conta, Voltar | TAB/setas/ENTER, ou clique |
| Rankings, histórico, fim de jogo | Botão Voltar ao menu (e Tentar de novo, quando o servidor falha) | ENTER/ESC, ou clique |

- **Botão Voltar do Android** = ESC (volta ao menu). Na partida, funciona como o botão Sair, com confirmação.
- **Retrato e paisagem:** o `FitViewport` sempre mostra a área inteira do jogo (960 × 720), com faixas escuras nas sobras. **Paisagem é a orientação recomendada**: em retrato tudo cabe, mas a imagem e os botões ficam menores.
- **Pausa:** se o app for para segundo plano no meio da partida (botão Início, ligação), o tempo de jogo para de contar. Na volta, aparece **PAUSADO** e a partida continua com um toque.

### Validação no Android (MM-12)

**Ambiente testado:** emulador **Pixel 9, Android 16 (API 36)**, no Android Studio Rabbit 2 (2026.2.2 Patch 3), Windows. O APK de depuração foi gerado, instalado e aberto sem erros.

As capturas de tela do teste ficam em `docs/evidencias/android/`. A tabela abaixo resume o que elas mostram. Nenhuma captura mostra senha ou token: o token nunca é exibido nem registrado no Logcat.

| O que foi verificado | Resultado |
|---|---|
| Instalação e abertura do APK | ✅ Instala e abre no menu principal, sem erros |
| Menu por toque (paisagem) | ✅ As 7 opções aparecem como botões, sem sobreposição; a tela indica o modo convidado |
| Partida em paisagem | ✅ Mapa, painel e cruz de botões (Cima, Baixo, Esq, Dir, Pegar, Sair) visíveis, sem sobreposição |
| Partida em retrato | ✅ Tudo cabe na tela, com faixas em cima e embaixo; imagem e botões ficam menores (paisagem recomendada) |
| Rotação | ✅ O Logcat mostra `resize` alternando entre 1080 × 2424 e 2424 × 1080 **sem** novo `create()`: girar não reinicia o jogo |
| Pausa e retomada | ✅ A tela **PAUSADO** aparece ao voltar ao app; o Logcat registra `pause()` e, na volta, `resume()` |
| Partida completa no emulador | ✅ Missão concluída (57 pontos, 28 movimentos, 25 s, 4 resgatados), com novo recorde e entrada no Top 5 local |
| Controles por toque | ✅ Conferidos no teste manual com o roteiro da MM-11 (menu, nova missão, cruz da partida, botão Voltar). *Na fase 7.3, a cruz foi trocada pelo direcional (ver a seção 16.9 do `arquitetura.md`)* |
| Login no servidor | ✅ "Conectado como Livia" no servidor do computador, pelo endereço `http://10.0.2.2:8080` |
| Ranking global | ✅ Lido do servidor; o jogador conectado aparece marcado com "<- você" |
| Envio de partida ao servidor pelo Android | ✅ Com a conta conectada, o fim da partida mostra "Partida salva no servidor (Livia)" |

### Limitações conhecidas

| Limitação | Detalhe |
|---|---|
| **Não testado em celular físico** | Só no emulador (Pixel 9, API 36). Tamanhos de tela, desempenho e teclados virtuais de outros fabricantes não foram verificados |
| **Retrato com imagem menor** | O jogo foi desenhado em 4:3 (960 × 720). Em retrato tudo cabe, mas a imagem e os botões ficam menores. **Paisagem é a orientação recomendada** |
| **APK só de depuração** | Assinado com a chave de depuração do Android Studio, que serve apenas para testes. Publicar exigiria um APK de release com uma chave própria, que nunca iria para o Git (o `.gitignore` já bloqueia `*.jks` e `*.keystore`) |
| **Servidor por HTTP** | Liberado só no APK de depuração, para o servidor local. Em produção seria obrigatório HTTPS |
| **Endereço do servidor** | No emulador o padrão `http://10.0.2.2:8080` funciona. Num celular físico é preciso digitar o IP do computador na tela Conta online, e os dois precisam estar na mesma rede |
| **Login a cada abertura** | O token fica só na memória (por segurança). Se o Android encerrar o app, é preciso entrar de novo. O ranking local não se perde, porque é gravado na hora em que muda |
| **Versão mínima** | Android 8.0 (API 26) ou mais novo |
| ~~Dicas de teclado no celular~~ | **Resolvida na fase 7.4:** no celular, as telas mostram só dicas de toque |
| **8º semestre exigente** | Com 2 canetas perseguindo e 2 casas "!" por turno, um robô que só desvia dos avisos vence 68% das vezes, e um mais atento vence 90% (simulação na seção 16.12 de `docs/arquitetura.md`). É difícil de propósito, mas possível |
| **Teclado virtual** | Para digitar o nome e os dados da conta é usado o teclado do sistema. O texto aparece no campo do jogo, e não numa caixa nativa do Android |

### Problemas conhecidos e soluções

| Erro | Causa | Solução |
|---|---|---|
| `jlink executable ... does not exist` ao compilar o módulo android | O Android Studio criou `gradle/gradle-daemon-jvm.properties` pedindo "qualquer Java 25", e o Gradle escolheu um **JRE** (o Java embutido na extensão Java do VS Code), que não tem a ferramenta `jlink` exigida pelo plugin Android | Em **File > Settings > Build, Execution, Deployment > Build Tools > Gradle**, mudar **Gradle JVM criteria > Version** para **21** e sincronizar. O Gradle usa um JDK 21 instalado ou baixa um automaticamente. O arquivo `gradle/gradle-daemon-jvm.properties` (gerado pelo Gradle, sem segredos) vai para o Git, para todos usarem o mesmo Java |
| Sugestão de atualizar o plugin Android (*AGP Upgrade Assistant*) | O Android Studio oferece versões mais novas | Não é necessário; a versão 9.3.3 é a testada com o libGDX |

## Como jogar (Graduação em Marte — fase 7)

A Unifor abriu um campus em Marte, e a piloto-estudante precisa concluir os **8 semestres** do curso: buscar as **6 disciplinas** (livros) espalhadas pelo mapa e levá-las ao **Campus** (a base, em 0,0).

1. No menu, aperte **1** (Jogar). Digite o nome e aperte **ENTER**.
2. Escolha o modo: **Clássico** (C) ou **Contra o tempo** (T). **ENTER** começa o 1º semestre.
3. A tela do semestre mostra o objetivo: valor dos livros, quantos cabem na nave, inimigos, faltas e, no Contra o tempo, *"Há X segundos de combustível"*.
4. Mova a nave com **W/A/S/D** ou **setas**. Embarque o livro com **C** ou **espaço**. Abandone com **Q** ou **ESC**.
5. Leve os livros ao Campus: ao chegar, eles **desembarcam sozinhos** e o valor entra nos pontos. Quando a nave estiver cheia, volte para entregar.
6. A nave **atravessa as bordas**: sai por um lado e entra pelo outro, sem gastar ponto.
7. Cada movimento custa 1 crédito (o semestre começa com 40). Cada colisão com uma pendência ou uma prova surpresa é uma **falta** (3 por semestre).
   - **Época de avaliação** (do 4º semestre em diante): canetas vermelhas que **perseguem** a nave, andando uma casa a cada 3 turnos. Depois de pegar a nave, elas recuam. No Campus você está a salvo.
   - **Semana de provas** (do 6º semestre em diante): casas marcadas com um **"!"** vermelho são atingidas no turno seguinte. Saia delas! O "!" nunca cai na casa onde a nave está, nem em livros, por isso parar para pegar um livro é seguro.
8. Entregou as 6, o semestre está concluído e os pontos somam ao total. Concluiu o 8º: **Formatura!** No fim (Formatura ou derrota), o total vai para o ranking local e, com a conta conectada, para o servidor.

| Semestre | Livro vale | Nave leva | Inimigos (dos quais perseguem) | Casas "!" por turno | Combustível (Contra o tempo) |
|---|---|---|---|---|---|
| 1º / 2º | 10 | 4 | 0 / 1 | 0 | 85 s / 75 s |
| 3º / 4º | 15 | 3 | 1 / 2 (1) | 0 | 70 s / 65 s |
| 5º / 6º | 20 | 2 | 2 (1) / 3 (1) | 0 / 1 | 65 s / 60 s |
| 7º / 8º | 25 | 2 | 3 (1) / 4 (2) | 1 / 2 | 55 s / 50 s |

No menu: **1** jogar; **2** história; **3** controles; **4** opções (sons, música de fundo e vibração); **5** ranking local; **6** ranking global; **7** meu histórico; **8** conta online; **9** apaga o ranking local (pede confirmação S/N); **0** ou **ESC** sai (pede confirmação S/N).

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
parte04/
├── settings.gradle            declara os módulos (android só se houver Android SDK)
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
├── desktop/                   MÓDULO DESKTOP: só abre a janela
│   └── src/main/java/missao/desktop/LancadorDesktop.java
└── android/                   MÓDULO ANDROID: só abre o jogo no celular
    ├── build.gradle           plugin Android, SDKs e extração das bibliotecas nativas
    ├── AndroidManifest.xml    permissão de internet, rotação, ícone
    ├── debug/AndroidManifest.xml  libera HTTP só no APK de depuração
    ├── res/                   nome do app, tema e ícone (feito a partir de nave.png)
    └── src/main/java/missao/android/AndroidLauncher.java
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
| `android` | `gdx-backend-android` | Liga o libGDX ao Android (tela, toque, áudio, arquivos) |
| `android` | `gdx-platform` e `gdx-freetype-platform` (`natives-<arquitetura>`) | Bibliotecas nativas (.so) para cada processador; a tarefa `copiarNativosAndroid` extrai para `android/libs/` |
| `android` | `desugar_jdk_libs` | Permite usar APIs novas do Java em versões antigas do Android |

**Ajuste para Java 25:** o libGDX 1.14.2 traz o LWJGL 3.3.x, que não roda no Java 25 ou mais novo. O `desktop/build.gradle` força o LWJGL 3.4.1 (definido em `gradle.properties`).

## Origem dos recursos

| Recurso | Origem | Licença |
|---|---|---|
| `assets/imagens/*.png` (nave, professor, engenheiro, astronauta, asteroide, inimigo, plataforma, terreno, vida; na fase 7: livro, nave_dano0 a 2, chama0 a 2, perseguidor) | **Gerados pelo projeto** em `ferramentas/GeradorDeAssets.java` (desenho com Java 2D) | Próprios |
| `assets/sons/*.wav` (mover, embarcar, colisão, limite, vitória, derrota; na fase 7.4: música de fundo) | **Gerados pelo projeto** em `ferramentas/GeradorDeAssets.java` (síntese de ondas e ruído) | Próprios |
| `android/res/drawable-*/ic_launcher.png` (ícone do app) | **Gerado pelo projeto** a partir de `assets/imagens/nave.png` | Próprio |
| `assets/fontes/DejaVuSans.ttf` e `DejaVuSans-Bold.ttf` | [DejaVu Fonts](https://dejavu-fonts.github.io/) | Bitstream Vera (livre), ver `LICENCA-DejaVu.txt` |
