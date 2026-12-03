# Parte 02 — Versão gráfica (libGDX)

Versão gráfica do Missão Marte Unifor para desktop, feita com **libGDX** (Sprint 2, issues MM-04 a MM-06).
Reaproveita as camadas `dominio`, `aplicacao` e `infraestrutura` da `parte01` (que continua intacta, com a versão de terminal).

> **Situação atual: MM-04.** A janela abre com o menu; a partida gráfica entra na MM-05.

## O que é o libGDX

Uma biblioteca Java para jogos que roda o mesmo código em desktop, Android, iOS e navegador. Ela abre a janela, desenha imagens e textos, toca sons e lê teclado/toque. O jogo diz **o que** desenhar; o libGDX cuida de **como** fazer isso em cada plataforma.

## Requisitos

- JDK 17 a 27 (testado com JDK 25)
- Internet na primeira execução (o Gradle baixa o libGDX e as bibliotecas nativas)

## Comandos (PowerShell, dentro de `parte02`)

| Comando | O que faz |
|---|---|
| `.\gradlew.bat desktop:run` | **Abre o jogo** em uma janela |
| `.\gradlew.bat core:test` | Roda os testes das regras (sem abrir janela) |
| `.\gradlew.bat build` | Compila os dois módulos e roda os testes |
| `.\gradlew.bat clean` | Apaga as pastas `build` |

Ao rodar `desktop:run`, o terminal mostra as chamadas do **ciclo de vida** com a etiqueta `CicloDeVida`: `create()`, `resize(...)`, `TelaMenu.show()` e o primeiro `render()`. Minimizar a janela gera `pause()`; restaurar gera `resume()`; fechar (ESC ou opção 4) gera `dispose()`.

## Estrutura

```text
parte02/
├── settings.gradle            declara os módulos core e desktop
├── build.gradle               configurações comuns (Java 17, UTF-8)
├── gradle.properties          versões: libGDX 1.14.2, LWJGL 3.4.1, JUnit 5.11.4
├── assets/                    imagens, sons e fontes (compartilhados pelas plataformas)
│   └── fontes/                DejaVu Sans + licença
├── core/                      MÓDULO CORE: o jogo, igual em qualquer plataforma
│   └── src/main/java/missao/
│       ├── dominio/           mesmo código da parte01 (não usa libGDX)
│       ├── aplicacao/         mesmo código da parte01 (não usa libGDX)
│       ├── infraestrutura/    mesmo código da parte01
│       └── telas/             único pacote que usa o libGDX
│           ├── JogoMissaoMarte.java   classe principal (ciclo de vida)
│           ├── Recursos.java          SpriteBatch e fontes, liberados no dispose()
│           ├── TelaBase.java          base das telas (área virtual 960 x 720)
│           └── TelaMenu.java          menu principal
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
| `assets/fontes/DejaVuSans.ttf` e `DejaVuSans-Bold.ttf` | [DejaVu Fonts](https://dejavu-fonts.github.io/) | Bitstream Vera (livre), ver `LICENCA-DejaVu.txt` |
