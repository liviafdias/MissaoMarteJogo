# Parte 01 — Console refatorado

Versão em console do Missão Marte Unifor, reorganizada em camadas, com build e testes pelo Gradle (Sprint 1, issues MM-02 e MM-03).
Baseada no projeto anterior da autora, [`missaoMarteLivia`](https://github.com/liviafdias/missaoMarteLivia).

## Requisitos

- JDK 17 a 27 (faixa suportada pelo Gradle 9.8.0 usado pelo projeto; testado com JDK 25)
- Internet na primeira execução: o Gradle Wrapper baixa o próprio Gradle e o JUnit

Não é preciso instalar o Gradle: o projeto traz o **Gradle Wrapper** (`gradlew.bat` no Windows, `gradlew` no Linux/macOS), que baixa a versão certa automaticamente.

## Comandos (PowerShell, dentro de `parte01`)

| Comando | O que faz |
|---|---|
| `.\gradlew.bat test` | Compila e roda os testes automatizados (JUnit 5) |
| `.\gradlew.bat build` | Compila, roda os testes e gera o `.jar` |
| `.\gradlew.bat jar` | Só gera o `.jar` executável em `build\libs\` |
| `java -jar build\libs\missao-marte-console.jar` | **Joga** (forma recomendada) |
| `.\gradlew.bat run -q --console=plain` | Joga pelo Gradle (alternativa; os acentos podem aparecer errados) |
| `.\gradlew.bat clean` | Apaga a pasta `build` |

Depois do `test` ou do `build`, o relatório dos testes fica em `build\reports\tests\test\index.html` (abra no navegador).

O arquivo `ranking.json` é criado na pasta de onde o jogo é executado.

## Configuração do Gradle (`build.gradle`)

| Item | Para que serve |
|---|---|
| Plugin `java` | Compila o código de `src/main/java` e os testes de `src/test/java` |
| Plugin `application` | Cria a tarefa `run` e define `missao.Main` como ponto de entrada |
| `options.release = 17` | Gera código compatível com Java 17, mesmo com um JDK mais novo |
| `options.encoding = 'UTF-8'` | Lê os acentos do código-fonte corretamente |
| `standardInput = System.in` | Permite digitar no jogo pelo `gradlew run` |
| Manifesto do `jar` | Permite rodar com `java -jar` |
| `useJUnitPlatform()` | Executa os testes com o JUnit 5 |

**Dependências** (só para testes, baixadas do Maven Central):

| Dependência | Para que serve |
|---|---|
| `org.junit:junit-bom:5.11.4` | Fixa a mesma versão para todos os módulos do JUnit |
| `org.junit.jupiter:junit-jupiter` | API dos testes (`@Test`, `assertEquals`...) e motor de execução |
| `org.junit.platform:junit-platform-launcher` | Lançador que o Gradle usa para rodar os testes |

O jogo em si não tem nenhuma dependência externa.

## Testes

64 testes em `src/test/java`, espelhando os pacotes do código:

| Classe de teste | O que verifica |
|---|---|
| `dominio/NaveTest` | Posição inicial na base, movimento, limite do mapa, capacidade, vidas |
| `dominio/PassageiroTest` | Pontuação, símbolo e descrição de cada tipo |
| `dominio/MapaTest` | Limites, base, tamanho válido, sorteio dentro do mapa |
| `dominio/DificuldadeTest` | Conversão pelo nome e progressão das dificuldades |
| `dominio/MissaoTest` | Base reservada, colisões, embarque, condição de vitória, movimento dos inimigos |
| `aplicacao/PartidaTest` | Regras do turno: pontos, movimentos, borda, embarque, colisão, derrotas, vitória, abandono, tempo, indicadores |
| `aplicacao/GeradorDeMissaoTest` | Quantidades por dificuldade, capacidade, nenhuma sobreposição, sementes reproduzíveis |
| `aplicacao/ranking/RankingTest` | Ordenação, Top 5, pontuação mínima, gravação e limpeza (com repositório em memória) |
| `infraestrutura/RankingEmArquivoTest` | Gravação e leitura do JSON, nomes com vírgula/aspas, formato antigo, arquivo inválido |
| `console/EntradaConsoleTest` | Atalhos da dificuldade, validações, confirmação, fim da entrada |
| `console/TecladoTest` | Tecla → comando |
| `console/TelaConsoleTest` | Legenda montada pelos elementos e desenho da plataforma |

Os testes de regra não abrem terminal, não dependem do relógio real e não sorteiam ao acaso: usam cenários montados à mão, um relógio controlado (`apoio/RelogioAjustavel`), um `Random` com valores definidos (`apoio/RandomRoteirizado`) e um ranking em memória (`RepositorioRankingEmMemoria`).

## Estrutura

```text
src/main/java/missao/
├── Main.java                   monta as dependências e inicia o menu
├── dominio/                    o mundo do jogo (sem console nem arquivo)
│   ├── ElementoEspacial.java   base: posição, colisão, símbolo e descrição
│   ├── Nave, Passageiro, Professor, Engenheiro, Astronauta, Asteroide, Inimigo
│   ├── Mapa, Direcao, Pontuacao, Dificuldade
│   └── Missao.java             ocupação, colisão, embarque e vitória
├── aplicacao/                  andamento da partida e casos de uso
│   ├── Partida.java            executa um Comando e devolve um ResultadoTurno
│   ├── Comando, Evento, EstadoPartida, ResultadoTurno
│   ├── GeradorDeMissao.java    cenário por dificuldade (com mapa vencível)
│   └── ranking/                Ranking (regra do Top 5), EntradaRanking, RepositorioRanking (interface)
├── console/                    conversa com o jogador pelo terminal
│   ├── EntradaConsole.java     leitura validada do teclado
│   ├── TelaConsole.java        menu, mapa, status, ranking e mensagens
│   ├── Teclado.java            tecla -> Comando
│   ├── JogoConsole.java        laço da partida
│   └── MenuPrincipal.java      menu (recebe as dependências pelo construtor)
└── infraestrutura/
    └── RankingEmArquivo.java   implementa RepositorioRanking em ranking.json
```

Regra de dependência: `dominio` não importa nenhuma outra camada; `aplicacao` importa apenas `dominio`.

## Controles

| Tecla | Ação |
|---|---|
| `w` `a` `s` `d` | Mover a nave (1 ponto por movimento) |
| `c` | Embarcar o passageiro da casa atual |
| `q` | Abandonar a missão |

| Símbolo | Elemento | | Símbolo | Elemento |
|---|---|---|---|---|
| `^` | Nave | | `P` | Professor (+10) |
| `L` | Plataforma de pouso | | `E` | Engenheiro (+15) |
| `o` | Asteroide | | `A` | Astronauta (+20) |
| `+` | Inimigo | | `.` | Vazio |

| Nível | Pontos | Asteroides | Passageiros | Inimigos | Vidas |
|---|---|---|---|---|---|
| Fácil | 40 | 3 | 3 | 1 | 5 |
| Médio | 30 | 5 | 4 | 2 | 3 |
| Difícil | 20 | 8 | 5 | 3 | 2 |
