# Parte 02 — Versão gráfica (libGDX)

Versão gráfica do Missão Marte Unifor para desktop, feita com **libGDX** (Sprint 2, issues MM-04 a MM-06).
Reaproveita as camadas `dominio`, `aplicacao` e `infraestrutura` da `parte01` (que continua intacta, com a versão de terminal).

> **Situação atual: Sprint 2 concluída (#4, #5, #6).** Jogo gráfico completo: imagens, sons, efeitos visuais e painel com vidas.

## O que é o libGDX

Uma biblioteca Java para jogos que roda o mesmo código em desktop, Android, iOS e navegador. Ela abre a janela, desenha imagens e textos, toca sons e lê teclado/toque. O jogo diz **o que** desenhar; o libGDX cuida de **como** fazer isso em cada plataforma.

## Requisitos

- JDK 17 a 27 (testado com JDK 25)
- Internet na primeira execução (o Gradle baixa o libGDX e as bibliotecas nativas)

## Comandos (PowerShell, dentro de `parte02`)

| Comando | O que faz |
|---|---|
| `.\gradlew.bat desktop:run` | **Abre o jogo** em uma janela |
| `.\gradlew.bat core:test` | Roda os 65 testes (regras, teclas, mensagens e sons), sem abrir janela |
| `.\gradlew.bat build` | Compila os dois módulos e roda os testes |
| `.\gradlew.bat clean` | Apaga as pastas `build` |
| `java ferramentas/GeradorDeAssets.java` | Gera de novo as imagens e os sons em `assets/` |

Ao rodar `desktop:run`, o terminal mostra as chamadas do **ciclo de vida** com a etiqueta `CicloDeVida`: `create()`, `resize(...)`, `TelaMenu.show()` e o primeiro `render()`. Minimizar a janela gera `pause()`; restaurar gera `resume()`; fechar (ESC ou opção 4) gera `dispose()`.

## Como jogar

1. No menu, aperte **1** (Nova missão).
2. Digite o nome e aperte **ENTER**; escolha o tamanho do mapa com as **setas** e aperte **ENTER**; escolha a dificuldade com as **setas** (ou **F**, **M**, **D**) e aperte **ENTER** para decolar.
3. Mova a nave com **W/A/S/D** ou **setas**; embarque com **C** ou **espaço**; abandone com **Q** ou **ESC**.
4. Resgate todos os passageiros e volte à plataforma **L**.

No menu: **2** mostra o ranking; **3** apaga o ranking (pede confirmação S/N); **4** ou **ESC** sai (pede confirmação S/N).

## Estrutura

```text
parte02/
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
│       ├── infraestrutura/    mesmo código da parte01
│       └── telas/             único pacote que usa o libGDX
│           ├── JogoMissaoMarte.java   classe principal (ciclo de vida, ranking, gerador)
│           ├── Recursos.java          SpriteBatch, fontes, imagens e sons, liberados no dispose()
│           ├── TelaBase.java          base das telas (área virtual 960 x 720)
│           ├── TelaMenu.java          menu com confirmações S/N
│           ├── TelaConfiguracao.java  nome, tamanho do mapa e dificuldade
│           ├── TelaPartida.java       mapa com imagens + painel; tecla -> Comando -> Partida -> efeitos
│           ├── TelaFimDeJogo.java     resultado, estatísticas e registro no ranking
│           ├── TelaRanking.java       Top 5
│           ├── TecladoGrafico.java    tecla -> Comando
│           ├── MensagensDoTurno.java  eventos do turno -> textos
│           ├── SonsDoTurno.java       eventos do turno -> sons
│           ├── Som.java               os 6 efeitos sonoros
│           └── Paleta.java            cores da interface
└── desktop/                   MÓDULO DESKTOP: só abre a janela
    └── src/main/java/missao/desktop/LancadorDesktop.java
```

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
