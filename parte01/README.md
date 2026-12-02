# Parte 01 — Console refatorado

Versão em console do Missão Marte Unifor, reorganizada em camadas (Sprint 1, issue MM-02).
Baseada no projeto anterior da autora, [`missaoMarteLivia`](https://github.com/liviafdias/missaoMarteLivia).

## Requisitos

- JDK 17 ou superior

## Compilar e executar (PowerShell, dentro de `parte01`)

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src\main\java).FullName
java -cp out missao.Main
```

O arquivo `ranking.json` é criado na pasta de onde o jogo é executado.

> A compilação e os testes passarão a ser feitos pelo Gradle na issue MM-03.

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
