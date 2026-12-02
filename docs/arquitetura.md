# Arquitetura — Missão Marte Unifor

> Documento da issue **MM-01 — Mapear arquitetura e comportamento atual do Missão Marte**.
> Analisa a versão original em console (Exercício 10, `fase-0-oopuro`), usada apenas como referência de estudo.

---

## 1. Como o jogo original funciona

O jogador pilota uma nave em um mapa quadrado de Marte. O objetivo é **embarcar todos os passageiros** espalhados pelo mapa e **voltar à plataforma de pouso** em `(0,0)`, desviando de asteroides (fixos) e inimigos (que se movem aleatoriamente).

### Menu principal

| Opção | Ação |
|---|---|
| 1 | Iniciar nova missão |
| 2 | Ver ranking Top 5 |
| 3 | Resetar o ranking (pede confirmação `s/n`) |
| 4 | Sair |

### Configuração da partida

1. Nome do piloto (vazio → `Piloto Anônimo`).
2. Dificuldade: `facil`, `medio` ou `dificil` (qualquer outro texto → Médio).
3. Tamanho do mapa `N` → o mapa vai de `-N` a `+N` nos dois eixos (inválido ou ≤ 0 → 5).

### Regras por dificuldade

| Dificuldade | Pontos iniciais | Passageiros | Asteroides | Inimigos | Capacidade da nave |
|---|---|---|---|---|---|
| Fácil | 30 | 4 | 1 | 1 | 5 |
| Médio | 20 | 5 | 2 | 2 | 5 |
| Difícil | 45 | 5 | 3 | 3 | 5 |

### Passageiros

| Tipo | Símbolo | Pontos ao embarcar |
|---|---|---|
| Professor | `P` | 10 |
| Engenheiro | `E` | 15 |
| Astronauta | `T` | 20 |

### Comandos

| Tecla | Efeito |
|---|---|
| `w` `s` `a` `d` | Move a nave (cima, baixo, esquerda, direita) — custa **1 ponto** |
| `c` | Embarca o passageiro da célula atual (se houver espaço) |
| `q` | Aborta a missão |

### Símbolos do mapa

`@` nave · `P` `E` `T` passageiros · `#` asteroide · `X` inimigo · `L` plataforma de pouso · `.` vazio

---

## 2. Fluxo de uma partida

```mermaid
flowchart TD
    A[Menu: opção 1] --> B[Ler nome, dificuldade e tamanho do mapa]
    B --> C[Criar missão: nave em 0,0 + passageiros, asteroides e inimigos em posições aleatórias livres]
    C --> D[Desenhar mapa e indicadores]
    D --> E{Comando}
    E -- q --> Z[Missão abortada]
    E -- inválido --> D
    E -- c --> F[Tenta embarcar: soma pontos do passageiro]
    E -- w/s/a/d --> G[Move nave dentro dos limites, -1 ponto, +1 movimento]
    F --> H[Inimigos se movem aleatoriamente]
    G --> H
    H --> I{Colidiu com asteroide ou inimigo?}
    I -- sim --> J[Perde 1 vida]
    J --> K{Vidas = 0?}
    K -- sim --> Y[Game over]
    K -- não --> L
    I -- não --> L{Pontos ≤ 0?}
    L -- sim --> X[Missão perdida]
    L -- não --> M{Todos embarcados?}
    M -- não --> D
    M -- sim --> N{Nave em 0,0?}
    N -- não --> O[Alerta: volte à plataforma] --> D
    N -- sim --> P[Vitória: estatísticas + grava no Top 5 se couber]
```

**Fim de partida:** vitória (todos embarcados + nave em `(0,0)`), game over (3 colisões), pontos zerados ou `q`.

---

## 3. Classes e responsabilidades (versão original)

| Classe | Responsabilidade |
|---|---|
| `Main` | **Quase tudo:** menu, leitura do teclado, laço da partida, regras de turno, pontuação, vitória/derrota, criação do cenário, desenho do mapa, estatísticas, ranking (regra do Top 5, leitura e gravação do JSON) |
| `Missao` | Guarda nave, passageiros, asteroides e inimigos; verifica colisão; move inimigos; embarca passageiro na posição da nave |
| `Nave` | Posição, capacidade, vidas e passageiros a bordo; movimento com limites; embarque |
| `Passageiro` | Nome, tipo, posição e pontuação (padrão 10) |
| `Professor`, `Engenheiro`, `Astronauta` | Subclasses de `Passageiro` que mudam a pontuação |
| `Asteroide` | Posição fixa e teste de colisão com a nave |
| `Inimigo` | Posição, teste de colisão e movimento aleatório |
| `Dificuldade` | Enum com os três níveis e conversão de texto |
| `Main.RankingEntry` | Classe interna com os dados de uma entrada do ranking |

### Diagrama da arquitetura atual

```mermaid
flowchart LR
    Main["Main<br/>(menu, regras, cenário,<br/>desenho, ranking, JSON)"]
    Main --> Scanner[(System.in)]
    Main --> Out[(System.out)]
    Main --> Arquivo[(ranking.json)]
    Main --> Missao
    Main --> Nave
    Main --> Dificuldade
    Main --> Professor & Engenheiro & Astronauta
    Main --> Asteroide & Inimigo
    Missao --> Nave & Passageiro & Asteroide & Inimigo
    Professor & Engenheiro & Astronauta --> Passageiro
```

Tudo passa por `Main`: não existe separação entre regra de jogo, interface e persistência.

---

## 4. Problemas de acoplamento identificados

| # | Problema | Onde | Consequência |
|---|---|---|---|
| 1 | `Main` concentra interface, regras, criação do cenário e persistência, tudo em métodos `static` | `Main.jogarPartida`, `criarNovaMissao`, `desenharMapa`, `saveRanking` | Impossível trocar o console por uma tela gráfica sem reescrever as regras; difícil testar |
| 2 | Regras de turno (movimento, pontuação, colisão, vitória) estão misturadas com `System.out.println` | `Main.jogarPartida` | Regra de negócio presa à interface |
| 3 | O domínio conhece as teclas do teclado | `Nave.moverComLimites(char direcao, ...)` recebe `'w'`, `'a'`… | Trocar teclado por toque ou setas obriga a mudar a `Nave` |
| 4 | Desenho do mapa usa `instanceof` para cada tipo de passageiro e símbolos fixos no código | `Main.desenharMapa` | Novo tipo de passageiro exige mudar o desenho (viola aberto/fechado) |
| 5 | Legenda escrita à mão, separada das entidades | `Main.desenharMapa` | Legenda pode ficar desatualizada |
| 6 | Configuração da dificuldade espalhada em dois lugares (`switch` e cadeia de `if`) | `definirPontuacaoInicial`, `criarNovaMissao` | Mudar uma dificuldade exige mexer em vários métodos |
| 7 | Código de sorteio de posição repetido três vezes | `criarNovaMissao` | Duplicação |
| 8 | `Asteroide` e `Inimigo` duplicam posição e colisão, sem tipo comum | `Asteroide`, `Inimigo`, `Missao.verificaColisao` | Novo perigo exige mudar `Missao` |
| 9 | Ranking acessado diretamente por arquivo, sem interface; regra do Top 5 e JSON dentro de `Main` | `loadRanking`, `saveRanking`, `parseRankingJson`, `isTopScore` | Não dá para trocar o arquivo por servidor (Sprint 3) nem testar sem disco |
| 10 | `Missao` expõe as listas internas mutáveis | `getPassageiros()`, `getAsteroides()`… | Qualquer classe pode alterar o estado da missão sem passar pelas regras |
| 11 | Posição da plataforma `(0,0)` repetida como número mágico | `jogarPartida`, `desenharMapa` | Mudar a base exige caçar todos os `0,0` |
| 12 | Dependências fixas de `Random`, relógio e `Scanner` | `Main` | Partidas não são reproduzíveis em teste |
| 13 | `Passageiro` guarda o tipo como texto, redundante com a subclasse | `Passageiro.tipo` | Duas fontes da mesma informação |

### Inconsistências de comportamento encontradas

| # | Observação | Como reproduzir |
|---|---|---|
| A | O laço do menu chama `hasNextLine()` **antes** de imprimir o menu e depois lê essa mesma linha como opção: a primeira entrada é consumida antes de o menu aparecer e costuma resultar em "Opção inválida" | Iniciar o jogo e observar a primeira tela |
| K | Dificuldade digitada com acento ou em maiúsculas acentuadas (`FÁCIL`) no terminal do Windows **vira Médio sem aviso**: o caractere acentuado não é lido corretamente e qualquer texto não reconhecido cai no padrão | Escolher `FÁCIL` e ver "Iniciando missão na dificuldade Médio" |
| B | A nave começa **em cima da plataforma** `(0,0)`, então o `L` não aparece no início | Iniciar uma partida |
| C | **Não há desembarque:** passageiros ficam a bordo até o fim; a vitória é "todos embarcados + voltar a (0,0)" | Embarcar todos e voltar à base |
| D | Mover contra a borda do mapa não move a nave, mas **gasta 1 ponto** | Ir até a borda e insistir na direção |
| E | Se a nave ficar na célula de um asteroide (por exemplo, usando `c` ou empurrando a borda), **perde vida a cada turno** | Colidir com um asteroide na borda e insistir |
| F | Colisão tira vida, mas **não tira pontos** | Colidir com um perigo |
| G | Inimigo e nave podem **trocar de lugar sem colisão** (a colisão só é verificada depois que ambos se movem) | Ocorre aleatoriamente |
| H | Inimigos podem andar por cima de passageiros, asteroides e da base; no desenho, um esconde o outro | Ocorre aleatoriamente |
| I | O ranking em JSON é lido "na mão" com `split(",")`: um nome de piloto com vírgula quebra a leitura | Vencer com o nome `Silva, Ana` |
| J | O comando `c` também conta como turno (inimigos se movem), mesmo sem embarcar ninguém | Pressionar `c` em célula vazia |
| L | Difícil começa com **mais pontos** (45) que Fácil (30) e Médio (20) | Comparar os pontos iniciais na tabela da seção 1 |

---

## 5. Decisões para a nova versão

A versão refatorada (pasta `parte01/`) segue o **projeto anterior da própria autora**, [`missaoMarteLivia`](https://github.com/liviafdias/missaoMarteLivia/tree/main/missaoMarteExtra/src/missao), que já tratava boa parte das inconsistências acima. O jogo original do professor permanece intacto, usado apenas como referência.

### 5.1 Menu e símbolos adotados

```text
================================================================
           MISSÃO MARTE UNIFOR - MENU PRINCIPAL
================================================================
1. Nova missão
2. Ranking
3. Apagar ranking
4. Sair
================================================================
```

| Símbolo | Elemento | | Símbolo | Elemento |
|---|---|---|---|---|
| `^` | Nave | | `P` | Professor (+10) |
| `L` | Plataforma de pouso | | `E` | Engenheiro (+15) |
| `o` | Asteroide | | `A` | Astronauta (+20) |
| `+` | Inimigo | | `.` | Espaço vazio |

Mudança em relação ao original: `@`→`^` (nave), `#`→`o` (asteroide), `X`→`+` (inimigo), `T`→`A` (astronauta).

### 5.2 Como cada inconsistência é tratada

| # | Inconsistência | Tratamento adotado |
|---|---|---|
| A | Primeira entrada descartada no menu | O menu é exibido no início de cada volta do laço, antes da leitura; Enter vazio é ignorado sem mensagem de erro |
| B | Nave começa sobre a plataforma | **Mantido de propósito:** a nave parte da base `(0,0)`, que fica reservada — nenhum passageiro, asteroide ou inimigo nasce ou para ali |
| C | Não há desembarque | **Mantido:** vitória = todos embarcados + nave de volta à plataforma (ver 5.6) |
| D | Borda do mapa gasta ponto | Movimento para fora do mapa é recusado com aviso, **não gasta ponto nem turno** |
| E | Perda de vida repetida parado sobre asteroide | Resolvido pela regra J: ficar parado (comando inválido ou `c` sem passageiro) não consome turno, então não há nova verificação de colisão |
| F | Colisão não tira pontos | **Mantido:** colisão tira apenas vida (ver 5.6) |
| G | Nave e inimigo trocam de lugar sem colisão | Inimigos passam a se reposicionar em uma casa aleatória livre; a colisão compara as posições finais |
| H | Inimigo sobre passageiro, asteroide ou base | O sorteio do inimigo é refeito (até 20 tentativas) se cair sobre passageiro, asteroide, outro inimigo ou a base; pode cair sobre a nave (colisão) |
| I | Vírgula no nome quebra o ranking | Leitor de JSON que respeita aspas + remoção de aspas e vírgulas do nome digitado |
| J | `c` sem passageiro gasta turno | Comando inválido, `c` sem passageiro ou com nave cheia **não consome turno** |
| K | `FÁCIL` virou Médio sem aviso | Dificuldade aceita `F`/`M`/`D`, `1`/`2`/`3` ou o nome com ou sem acento; texto inválido mostra erro e **pergunta de novo**; Enter usa Médio |
| L | Difícil começava com mais pontos que Fácil | Valores rebalanceados (tabela 5.3) |
| — | Tamanho de mapa inválido virava 5 sem perguntar | Tamanho entre 2 e 15; inválido pergunta de novo; Enter usa 5 |
| — | Pontuação zerada não era checada após colisão | Ordem do turno fixada: comando → movimento → inimigos → pontuação → colisão → vitória |

### 5.3 Regras alteradas intencionalmente

| Regra | Original | Nova versão |
|---|---|---|
| Fácil | 30 pts · 4 passageiros · 1 asteroide · 1 inimigo · 3 vidas | 40 pts · 3 passageiros · 3 asteroides · 1 inimigo · 5 vidas |
| Médio | 20 pts · 5 passageiros · 2 asteroides · 2 inimigos · 3 vidas | 30 pts · 4 passageiros · 5 asteroides · 2 inimigos · 3 vidas |
| Difícil | 45 pts · 5 passageiros · 3 asteroides · 3 inimigos · 3 vidas | 20 pts · 5 passageiros · 8 asteroides · 3 inimigos · 2 vidas |
| Capacidade da nave | Sempre 5 | Igual ao número de passageiros da dificuldade |
| Movimento do inimigo | Uma casa por turno | Reposiciona em casa aleatória livre do mapa |
| Mapa vencível | Não verificado | O gerador testa se uma rota base → passageiros → base cabe nos pontos (com folga de 5) |
| Lista de passageiros | Mostrava as coordenadas exatas | Mostra só quantos faltam de cada tipo (as coordenadas "entregavam" o jogo) |
| Nomes dos passageiros | Fixos (Dr. Silva, Eng. Rosa…) | Numerados por tipo (Professor 1, Engenheiro 2…), alternando P/E/A |
| Data no ranking | ISO | Exibida no padrão brasileiro `dd/MM/yyyy HH:mm` (gravada em ISO) |

Motivo do rebalanceamento: progressão coerente — quanto mais difícil, **menos pontos e vidas e mais obstáculos**.

### 5.4 Comportamentos preservados

1. Menu com 4 opções; opção inválida mostra erro e volta ao menu.
2. Nome vazio vira `Piloto Anônimo`.
3. Movimento com `w`/`a`/`s`/`d` custa 1 ponto; `c` embarca; `q` abandona.
4. Pontos por passageiro: Professor 10, Engenheiro 15, Astronauta 20 (polimorfismo).
5. Nenhuma entidade começa na mesma célula de outra.
6. Colisão com asteroide ou inimigo tira 1 vida; sem vidas, game over.
7. Pontos ≤ 0 encerram a partida com derrota.
8. Vitória exige todos os passageiros embarcados e a nave na plataforma `(0,0)`.
9. Ranking Top 5 ordenado, persistido em `ranking.json`, com nome, pontos, dificuldade, passageiros, tempo e data.
10. Apagar o ranking pede confirmação `s/n`.
11. Ao vencer, o resumo mostra movimentos e tempo de jogo.
12. Fim da entrada (Ctrl+Z / Ctrl+D) não derruba o programa.

### 5.5 Itens decididos depois da análise

| Item | Decisão |
|---|---|
| Confirmação ao apagar o ranking | **Adotada:** como no original, a opção 3 pergunta `s/n` antes de apagar |
| Tempo de jogo e movimentos | **Adotados:** ao vencer, o resumo mostra pontuação, movimentos, tempo em segundos, passageiros resgatados e recorde a bater; o ranking guarda o tempo |

### 5.6 Pontos em aberto

Sugeridos no enunciado da Fase 1 do professor, mas ausentes no original e em `missaoMarteLivia`. Ficam para decisão futura (possíveis candidatos à melhoria livre da Sprint 4):

| Item | Situação atual |
|---|---|
| Desembarque na base e indicador "entregues" | Passageiros ficam a bordo até o fim; vitória = todos embarcados + nave na plataforma |
| Colisão tirar pontos | Colisão tira apenas 1 vida |

---

## 6. Como compilar e executar o original

No PowerShell, a partir da pasta `fase-0-oopuro`:

```powershell
$files = Get-ChildItem -Recurse src -Filter *.java | ForEach-Object FullName
javac -encoding UTF-8 -d out $files
java -cp out Main
```

O arquivo `ranking.json` é criado na pasta de onde o jogo foi iniciado.

---

## 7. Arquitetura proposta

Quatro camadas, com a regra de dependência: **`domain` e `application` não importam nada de `console` nem de `infrastructure`**.

| Camada | Responsabilidade | Classes previstas (nomes do projeto `missaoMarteLivia`) |
|---|---|---|
| `domain` | Entidades e regras do negócio | `ElementoEspacial` (posição, símbolo, colisão), `Nave`, `Passageiro` + `Professor`/`Engenheiro`/`Astronauta`, `Asteroide`, `Inimigo`, `Mapa`, `Direcao`, `Pontuacao`, `Dificuldade`, `Missao` |
| `application` | Coordena a partida e os casos de uso | `Partida` (turno, vitória/derrota), `GeradorDeMissao` (cenário por dificuldade), `Comando`, `Ranking` (regra do Top 5) + interface `RepositorioRanking` |
| `console` | Entrada e saída textual | `Console` (leitura validada e desenho), `MenuPrincipal` |
| `infrastructure` | Persistência | `RankingEmArquivo` (implementa `RepositorioRanking`, lê/grava `ranking.json`) |

**O que muda em relação ao `missaoMarteLivia`:** lá, `Partida` e `MenuPrincipal` chamam o `Console` diretamente, e a leitura/gravação do arquivo fica dentro de `Ranking`. Para cumprir a regra de dependência e permitir trocar o console pelo libGDX (Sprint 2), a `Partida` passa a **devolver o resultado de cada turno** em vez de imprimir, e o ranking passa a depender de uma **interface** de repositório.

```mermaid
flowchart TD
    Main[Main: monta as dependências] --> console
    Main --> infrastructure
    console --> application
    application --> domain
    infrastructure -. implementa interface de .-> application
```

**Ideias principais:**

- **Comandos viram um tipo próprio** (`Comando`/`Direcao`) antes de chegar à regra; o domínio deixa de conhecer teclas.
- **Cada elemento do mapa informa a própria posição e o próprio símbolo**; o desenho e a legenda são montados a partir das entidades, sem `instanceof`.
- **Passageiros tratados de forma uniforme** por polimorfismo (`getPontuacao()`), sem `if` por tipo.
- **Ranking por interface**, permitindo trocar arquivo por memória (testes) ou servidor (Sprint 3).
- **`Random` injetado** na criação do cenário e nos inimigos, para testes reproduzíveis.

---

## 8. Comparação antes × depois

*(Preencher ao concluir a MM-02.)*

| Aspecto | Antes | Depois |
|---|---|---|
| ... | ... | ... |

## 9. Decisões arquiteturais

*(Preencher durante a MM-02 e a MM-03.)*

| Decisão | Motivo | Princípio relacionado (SOLID/GRASP) |
|---|---|---|
| ... | ... | ... |
