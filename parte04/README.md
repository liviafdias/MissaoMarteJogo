# Parte 04 — Android (libGDX)

O mesmo jogo da `parte03/cliente`, agora também no **Android** (Sprint 4, issues MM-10 a MM-12).
A `parte03` continua intacta; esta pasta começou como uma cópia dela e ganhou o módulo `android`.

> **Situação atual: versão final.** Sprint 4 completa (MM-10 módulo Android, MM-11 controles por toque, MM-12 validação) e a melhoria **Graduação em Marte** (fase 7, MM-13 a MM-15): 4 semestres, vilões universitários, café, coleta automática e visual em pixel art. Testado no emulador e num celular Samsung.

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
| `.\gradlew.bat core:test` | Roda os 162 testes (regras, semestres, vilões, café, coleta automática, combustível, toque, mensagens, sons e comunicação com o servidor), sem abrir janela |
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
| Menu | 5 botões com ícones (Jogar, História, Controles, Configurações, Sair); Sim/Não ao sair | Clique, ENTER (jogar) e ESC (sair) |
| Configurações | Volume, Conta online, Meu histórico, Ranking local, Ranking global, Apagar ranking | Clique; ESC volta ao menu |
| Nova graduação | Nome pelo teclado virtual (abre sozinho); toque no cartão do modo (Clássico ou Contra o tempo); Voltar e Começar | Teclado, C/T ou setas para o modo, ENTER, ou clique |
| Partida | **Direcional** no painel: segure o dedo numa direção e a nave anda casa por casa; ela para ao bater ou ao entregar no Campus. Livros e café são pegos **ao passar por cima**. A **casinha** no canto do painel abandona a missão e volta ao menu | WASD/setas (segurar também repete), ESC/Q ou a casinha |
| Conta online | Tocar num campo abre o teclado virtual; botões Entrar, Criar conta, Sair da conta, Voltar | TAB/setas/ENTER, ou clique |
| Rankings, histórico, fim de jogo | Botão Voltar ao menu (e Tentar de novo, quando o servidor falha) | ENTER/ESC, ou clique |

- **Botão Voltar do Android** = ESC (volta ao menu). Na partida, funciona como a casinha: abandona a missão e volta ao menu.
- **Retrato e paisagem:** o `ExtendViewport` sempre mostra a área inteira do jogo (960 × 720) e, em telas mais largas (celulares em paisagem, ~20:9), **estende a área visível para os lados** em vez de deixar faixas: o conteúdo fica centralizado e o fundo estrelado com Marte cobre a tela inteira. **Paisagem é a orientação recomendada**: em retrato tudo cabe, mas a imagem e os botões ficam menores.
- **Pausa:** se o app for para segundo plano no meio da partida (botão Início, ligação), o tempo de jogo para de contar. Na volta, aparece **PAUSADO** e a partida continua com um toque.

### Validação no Android (MM-12)

**Ambiente testado:** emulador **Pixel 9, Android 16 (API 36)**, no Android Studio Rabbit 2 (2026.2.2 Patch 3), Windows. O APK de depuração foi gerado, instalado e aberto sem erros.

As capturas de tela do teste ficam em `docs/evidencias/android/`. A tabela abaixo resume o que elas mostram. Nenhuma captura mostra senha ou token: o token nunca é exibido nem registrado no Logcat.

| O que foi verificado | Resultado |
|---|---|
| Instalação e abertura do APK | ✅ Instala e abre no menu principal, sem erros |
| Menu por toque (paisagem) | ✅ As 7 opções aparecem como botões, sem sobreposição; a tela indica o modo convidado |
| Partida em paisagem | ✅ Mapa, painel e cruz de botões (Cima, Baixo, Esq, Dir, Pegar, Sair) visíveis, sem sobreposição. *Depois a cruz virou o direcional (fase 7.3), Pegar virou coleta automática e Sair virou a casinha (fase 7.8)* |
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
| **Poucos aparelhos testados** | Emulador (Pixel 9, API 36) e um celular físico (**Samsung SM-S731B, Android 16**), onde o jogo foi instalado pelo cabo e jogado com o direcional de toque. Outros tamanhos de tela e fabricantes não foram verificados |
| **Retrato com imagem menor** | O jogo foi desenhado em 4:3 (960 × 720). Em retrato tudo cabe, mas a imagem e os botões ficam menores. **Paisagem é a orientação recomendada** |
| **APK só de depuração** | Assinado com a chave de depuração do Android Studio, que serve apenas para testes. Publicar exigiria um APK de release com uma chave própria, que nunca iria para o Git (o `.gitignore` já bloqueia `*.jks` e `*.keystore`) |
| **Servidor por HTTP** | Liberado só no APK de depuração, para o servidor local. Em produção seria obrigatório HTTPS |
| **Endereço do servidor** | No emulador o padrão `http://10.0.2.2:8080` funciona. Num celular físico é preciso digitar o IP do computador na tela Conta online, e os dois precisam estar na mesma rede |
| **Login a cada abertura** | O token fica só na memória (por segurança). Se o Android encerrar o app, é preciso entrar de novo. O ranking local não se perde, porque é gravado na hora em que muda |
| **Versão mínima** | Android 8.0 (API 26) ou mais novo |
| ~~Dicas de teclado no celular~~ | **Resolvida na fase 7.4:** no celular, as telas mostram só dicas de toque |
| **4º semestre exigente** | Com duas Procrastinações, o Prazo de entrega e a Semana de provas, um robô que só desvia dos avisos e da casa do inimigo vence 91% das vezes (simulação na seção 16.13 de `docs/arquitetura.md`). É o mais difícil de propósito, mas possível |
| **Teclado virtual** | Para digitar o nome e os dados da conta é usado o teclado do sistema. O texto aparece no campo do jogo, e não numa caixa nativa do Android |

### Problemas conhecidos e soluções

| Erro | Causa | Solução |
|---|---|---|
| `jlink executable ... does not exist` ao compilar o módulo android | O Gradle escolheu um **JRE** (o Java embutido na extensão Java do VS Code), que não tem a ferramenta `jlink` exigida pelo plugin Android. Isso acontecia porque o arquivo `gradle/gradle-daemon-jvm.properties`, criado pelo Android Studio, pedia "qualquer Java 25" | O arquivo foi **removido** do projeto. No Android Studio, em **File > Settings > Build, Execution, Deployment > Build Tools > Gradle**, escolha em **Gradle JDK** o `jbr` (o Java completo que vem com o Android Studio) e sincronize. No terminal, antes do Gradle: `$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"` |
| Instalar num celular físico | — | Ative **Opções do desenvolvedor > Depuração USB**, ligue o cabo, aceite "Permitir depuração USB?" e rode `.\gradlew.bat android:installDebug` (ou **Run ▶** no Android Studio com o celular selecionado) |
| Sugestão de atualizar o plugin Android (*AGP Upgrade Assistant*) | O Android Studio oferece versões mais novas | Não é necessário; a versão 9.3.3 é a testada com o libGDX |

## Como jogar (Graduação em Marte — fase 7)

A Unifor abriu um campus em Marte, e a piloto-estudante precisa concluir os **4 semestres** do curso: buscar as **6 disciplinas** (livros) espalhadas pelo mapa e levá-las ao **Campus** (a plataforma no centro do mapa).

1. No menu, escolha **Jogar**. Digite o nome e aperte **ENTER**.
2. Escolha o modo tocando no cartão (ou **C**/**T**): **Clássico** ou **Contra o tempo**. **Começar** abre o 1º semestre.
3. A tela do semestre mostra, com ícones, o valor dos livros, quantos cabem na nave, as faltas, os créditos, os vilões do semestre (com "NOVO!" no que estreia) e, no Contra o tempo, *"Há X segundos de combustível"*.
4. Mova a nave com o **direcional** (celular) ou **W/A/S/D**/**setas** (computador). **Passe por cima** dos livros para pegá-los. Se a nave estiver cheia, aparece "Nave cheia! Entregue no Campus para pegar mais.".
5. Ao chegar no Campus, os livros **desembarcam sozinhos** e o valor entra nos pontos.
6. A nave **atravessa as bordas**: sai por um lado e entra pelo outro, sem gastar crédito.
7. Cada movimento custa 1 crédito (o semestre começa com 40). Cada batida num vilão é uma **falta** (3 por semestre):

| Vilão | Aparece | Como age |
|---|---|---|
| **Pendência** (formulários carimbados) | todos os semestres | Parada no caminho |
| **Procrastinação** (nuvem sonolenta) | do 2º em diante | Vagueia uma casa por turno, sem rumo |
| **Prazo de entrega** (despertador) | do 3º em diante | Persegue a nave, uma casa a cada 3 turnos; depois de pegá-la, recua. No Campus você está a salvo |
| **Semana de provas** (disco vermelho com "!") | 4º | Casas marcadas são atingidas no turno seguinte. Nunca cai na casa da nave, num livro, no café ou no Campus |
| **Café** (item bom) | do 2º em diante | Passe por cima: devolve 1 falta (sem passar de 3) |

8. Entregou as 6, o semestre está concluído e os pontos somam ao total. Concluiu o 4º: **Formatura!** No fim (Formatura, derrota ou abandono pela casinha), o total vai para o ranking local e, com a conta conectada, para o servidor.

| Semestre | Livro vale | Nave leva | Vilões | Café | Combustível (Contra o tempo) |
|---|---|---|---|---|---|
| 1º — Calouro | 10 | 4 | só pendências | — | 85 s |
| 2º | 15 | 3 | Procrastinação (1) | 1 | 75 s |
| 3º | 20 | 2 | Procrastinação (1) e Prazo de entrega (1) | 1 | 65 s |
| 4º — Formando | 25 | 2 | Procrastinação (2), Prazo (1) e Semana de provas | 1 | 55 s |

**Menu:** Jogar, História (a história e o objetivo com ícones), Controles, **Configurações** (Volume, Conta online, Meu histórico, Ranking local, Ranking global, Apagar ranking) e Sair (pede confirmação).

## Jogando online

1. Inicie o servidor em outro terminal: `cd parte03\servidor` e `.\gradlew.bat bootRun`.
2. Abra o jogo (`.\gradlew.bat desktop:run`) e vá em **Configurações > Conta online**.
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
│   ├── imagens/               PNG gerados pelo projeto (pixel art da Graduação + modos antigos)
│   └── sons/                  WAV gerados pelo projeto (efeitos e música de fundo)
├── ferramentas/
│   └── GeradorDeAssets.java   desenha as imagens e sintetiza os sons
├── core/                      MÓDULO CORE: o jogo, igual em qualquer plataforma
│   └── src/main/java/missao/
│       ├── dominio/           regras (não usa libGDX); fase 7: Semestre, GradeDoCurso, Disciplina,
│       │                      Pendencia, Procrastinacao, PrazoDeEntrega, Cafe, mapa sem bordas
│       ├── aplicacao/         Partida, Graduacao, ModoDeJogo, GeradorDeMissao (não usa libGDX)
│       │   └── online/        NOVO: ServicoOnline (porta), ContaOnline, endereço e os dados trocados
│       ├── infraestrutura/    ranking em arquivo + NOVO ClienteHttpDoServidor (HTTP + JSON)
│       └── telas/             único pacote que usa o libGDX
│           ├── JogoMissaoMarte.java   classe principal (ciclo de vida, ranking, conta, thread de rede)
│           ├── Recursos.java          SpriteBatch, fontes, imagens e sons, liberados no dispose()
│           ├── TelaBase.java          base das telas (área virtual 960 x 720)
│           ├── TelaMenu.java          Jogar, História, Controles, Configurações, Sair
│           ├── TelaConfiguracoes.java volume, conta, histórico, rankings, apagar ranking
│           ├── TelaConfiguracao.java  nome do piloto e modo de jogo (nova graduação)
│           ├── TelaObjetivoDoSemestre.java  o semestre com ícones: livros, faltas, vilões
│           ├── TelaPartida.java       mapa + HUD com ícones; tecla/direcional -> Comando -> Partida
│           ├── TelaFimDeJogo.java     trilha do curso, resumo do semestre, Formatura ou derrota
│           ├── RegistroDoCurso.java   ranking local e envio ao servidor (fim e abandono)
│           ├── TelaDeTexto.java       História (com PassosDoObjetivo) e Controles
│           ├── TelaOpcoes.java        Volume: sons, música e vibração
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
| `assets/imagens/*.png` da Graduação em Marte (nave e dano, chama, livro, vilões, café, Campus, terreno, coração, ícones do menu e do painel, fundo) | **Gerados pelo projeto** em `ferramentas/GeradorDeAssets.java`: **pixel art de 16 × 16**, cada imagem desenhada como uma grade de letras (uma cor por letra); o fundo é gerado por código | Próprios |
| `assets/imagens/*.png` dos modos antigos (professor, engenheiro, astronauta, asteroide, inimigo) | **Gerados pelo projeto** no mesmo arquivo (desenho com Java 2D) | Próprios |
| `assets/sons/*.wav` (mover, embarcar, colisão, limite, vitória, derrota; na fase 7.4: música de fundo) | **Gerados pelo projeto** em `ferramentas/GeradorDeAssets.java` (síntese de ondas e ruído) | Próprios |
| `android/res/drawable-*/ic_launcher.png` (ícone do app) | **Gerado pelo projeto** a partir de `assets/imagens/nave.png` | Próprio |
| `assets/fontes/DejaVuSans.ttf` e `DejaVuSans-Bold.ttf` | [DejaVu Fonts](https://dejavu-fonts.github.io/) | Bitstream Vera (livre), ver `LICENCA-DejaVu.txt` |
