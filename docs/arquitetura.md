# Arquitetura — Missão Marte Unifor

> Documento da issue **MM-01 — Mapear arquitetura e comportamento atual do Missão Marte**.
> Analisa a versão original em console (Exercício 10, `fase-0-oopuro`), usada apenas como referência de estudo.
> Ao longo das sprints, o documento passou a registrar também as decisões de cada fase. **Para a visão final, veja a seção 17 (SOLID e GRASP) e a seção 18 (limitações e erros).**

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
| K | `FÁCIL` virou Médio sem aviso | O console aceita `F`/`M`/`D`, `1`/`2`/`3` ou o nome com ou sem acento; texto inválido mostra erro e **pergunta de novo**; Enter usa Médio |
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
10. Apagar o ranking e sair do jogo pedem confirmação `s/n`.
11. Ao vencer, o resumo mostra movimentos e tempo de jogo.
12. Fim da entrada (Ctrl+Z / Ctrl+D) não derruba o programa.

### 5.5 Itens decididos depois da análise

| Item | Decisão |
|---|---|
| Confirmação ao apagar o ranking | **Adotada:** como no original, a opção 3 pergunta `s/n` antes de apagar |
| Confirmação ao sair do jogo | **Adotada:** a opção 4 pergunta `s/n` antes de encerrar; `n` volta ao menu (não existia no original nem em `missaoMarteLivia`) |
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

## 7. Arquitetura adotada

Quatro camadas, com a regra de dependência: **`dominio` e `aplicacao` não importam nada de `console` nem de `infraestrutura`**.

| Camada (pacote) | Responsabilidade | Classes |
|---|---|---|
| `dominio` | O mundo do jogo: entidades e regras básicas | `ElementoEspacial` (posição, símbolo, descrição, colisão), `Nave`, `Passageiro` + `Professor`/`Engenheiro`/`Astronauta`, `Asteroide`, `Inimigo`, `Mapa`, `Direcao`, `Pontuacao`, `Dificuldade`, `Missao` |
| `aplicacao` | O andamento da partida e os casos de uso | `Partida` (turno, vitória/derrota), `Comando`, `Evento`, `ResultadoTurno`, `EstadoPartida`, `GeradorDeMissao` (cenário por dificuldade); `ranking/`: `Ranking` (regra do Top 5), `EntradaRanking`, interface `RepositorioRanking` |
| `console` | A conversa com o jogador pelo terminal | `EntradaConsole` (leitura validada), `TelaConsole` (desenho e mensagens), `Teclado` (tecla → `Comando`), `JogoConsole` (laço da partida), `MenuPrincipal` |
| `infraestrutura` | Guardar dados fora do programa | `RankingEmArquivo` (implementa `RepositorioRanking`, lê/grava `ranking.json`) |

Os nomes seguem a ideia do Guião (*"separe domínio, aplicação, entrada e apresentação"*): entrada e apresentação ficam juntas no pacote `console`, e a persistência do ranking ganhou um pacote próprio. O pacote `console` mantém esse nome (a palavra é a mesma em português) porque, na Sprint 2, a interface gráfica do libGDX será **outra** camada de apresentação ao lado dele.

**O que muda em relação ao `missaoMarteLivia`:** lá, `Partida` e `MenuPrincipal` chamam o `Console` diretamente, e a leitura/gravação do arquivo fica dentro de `Ranking`. Para cumprir a regra de dependência e permitir trocar o console pelo libGDX (Sprint 2), a `Partida` passa a **devolver o resultado de cada turno** em vez de imprimir, e o ranking passa a depender de uma **interface** de repositório.

```mermaid
flowchart TD
    Main[Main: monta as dependências] --> console
    Main --> infraestrutura
    console --> aplicacao
    aplicacao --> dominio
    infraestrutura -. implementa interface de .-> aplicacao
```

**Ideias principais:**

- **Comandos viram um tipo próprio** (`Comando`/`Direcao`) antes de chegar à regra; o domínio deixa de conhecer teclas.
- **Cada elemento do mapa informa o próprio símbolo e a própria descrição**; o desenho e a legenda são montados a partir dos elementos, sem `instanceof`.
- **Passageiros tratados de forma uniforme** por polimorfismo (`getPontuacao()`), sem `if` por tipo.
- **Ranking por interface**, permitindo trocar arquivo por memória (testes) ou servidor (Sprint 3).
- **`Random` e `Clock` injetados**, para testes reproduzíveis.

---

## 8. Comparação antes × depois

| Aspecto | Antes (`fase-0-oopuro`) | Depois (`parte01`) |
|---|---|---|
| Organização | 10 classes no pacote padrão; `Main` com ~570 linhas | 4 pacotes (`dominio`, `aplicacao`, `console`, `infraestrutura`) |
| `Main` | Menu, regras, cenário, desenho, ranking e JSON | Só monta as dependências e chama o menu |
| Regras do turno | Dentro de `Main.jogarPartida`, misturadas com `println` | `Partida.executar(Comando)` devolve um `ResultadoTurno`; não imprime nada |
| Entrada do jogador | `char` chega até a `Nave` (`moverComLimites('w', ...)`) | `Teclado` converte a tecla em `Comando`; o domínio só conhece `Direcao` |
| Leitura e exibição | Espalhadas em `Main` | `EntradaConsole` lê e valida; `TelaConsole` desenha |
| Desenho do mapa | `instanceof` por tipo e símbolos fixos | Cada `ElementoEspacial` informa `getSimbolo()` e `getDescricao()`; a legenda é montada a partir da missão |
| Perigos | `Asteroide` e `Inimigo` sem tipo comum, código duplicado | Herdam de `ElementoEspacial` (posição e colisão em um só lugar) |
| Dificuldade | `switch` + cadeia de `if` em dois métodos | Valores dentro do enum `Dificuldade`; atalhos de digitação no console |
| Cenário | Três laços de sorteio repetidos em `Main` | `GeradorDeMissao`, com verificação de mapa vencível |
| Ranking | Métodos estáticos em `Main`, acesso direto ao arquivo | `Ranking` (regra) depende da interface `RepositorioRanking`; `RankingEmArquivo` implementa |
| Criação das dependências | Tudo `static` dentro de `Main` | `Main` monta os objetos e os entrega pelo construtor |
| Aleatoriedade e tempo | `new Random()` e `System.currentTimeMillis()` fixos | `Random` e `Clock` recebidos no construtor (partidas reproduzíveis em teste) |
| Estado da missão | Listas internas expostas e alteráveis | Listas somente leitura |
| Build e testes | `javac` manual, nenhum teste automatizado | Gradle Wrapper 9.8.0 (`gradlew test`, `gradlew build`) e 64 testes JUnit 5 |

## 9. Decisões arquiteturais

| Decisão | Motivo | Princípio relacionado |
|---|---|---|
| `Partida` recebe `Comando` e devolve `ResultadoTurno` com `Evento`s | A mesma regra serve ao console agora e ao libGDX/Android depois | SRP, GRASP Controller, Low Coupling |
| `Teclado` traduz teclas em `Comando` | Trocar teclado por toque não mexe na regra | GRASP Pure Fabrication, Protected Variations |
| `ElementoEspacial` abstrato com `getSimbolo()`/`getDescricao()` | Novo tipo de elemento não exige mudar o desenho | OCP, LSP, GRASP Polymorphism |
| Regras de ocupação, colisão e embarque em `Missao` | É a classe que conhece todos os elementos | GRASP Information Expert |
| `Nave.mover` valida o limite do mapa | A nave conhece a própria posição; o `Mapa` sabe seus limites | GRASP Information Expert |
| `GeradorDeMissao` cria nave, passageiros e perigos | Concentra a criação do cenário em uma classe que não existe no negócio, criada só para isso | GRASP Pure Fabrication (papel de fábrica) |
| Interface `RepositorioRanking` | O ranking pode vir de arquivo, memória (testes) ou servidor (Sprint 3) | DIP, ISP, GRASP Indirection |
| `Random` e `Clock` injetados | Testes determinísticos | DIP |
| `EntradaConsole` e `TelaConsole` separados | Cada classe tem um só motivo para mudar | SRP, GRASP High Cohesion |
| `MenuPrincipal` recebe suas dependências pelo construtor | O menu não sabe como o cenário é gerado nem como a partida é desenhada | DIP, GRASP Low Coupling |
| Atalhos `F`/`M`/`D` e `1`/`2`/`3` no console; domínio converte só o nome | Atalho de teclado é assunto da interface (no Android não haverá teclado) | SRP, regra de dependência |

## 10. Melhorias de SOLID e GRASP aplicadas após a revisão

Depois da primeira versão da `parte01`, três limitações apontadas na revisão foram corrigidas:

| # | Antes | Depois | Princípio |
|---|---|---|---|
| 1 | Uma classe `Console` lia o teclado **e** desenhava a tela (dois motivos para mudar) | `EntradaConsole` só lê e valida; `TelaConsole` só exibe. Cada uma tem um único motivo para mudar e pode ser testada separadamente (a entrada com texto simulado, a tela capturando a saída) | SRP, GRASP High Cohesion |
| 2 | `MenuPrincipal` criava `GeradorDeMissao` e `JogoConsole` com `new` | Recebe `EntradaConsole`, `TelaConsole`, `JogoConsole`, `GeradorDeMissao`, `Ranking`, `Random` e `Clock` pelo construtor; o `Main` monta tudo | DIP, GRASP Low Coupling |
| 3 | `Dificuldade.fromTexto` (domínio) aceitava atalhos de digitação `F`/`M`/`D` e `1`/`2`/`3` | `Dificuldade.porNome` aceita só o nome (com ou sem acento); os atalhos ficaram em `EntradaConsole.dificuldadeDigitada` | SRP, regra de dependência |

### Por que dividir o `Console` em `EntradaConsole` e `TelaConsole`

**Ganhos:**

- **Um motivo para mudar por classe (SRP).** Antes, o `Console` mudava tanto para alterar a validação da entrada quanto para alterar o desenho do mapa. Agora, validação mexe só na `EntradaConsole` e visual mexe só na `TelaConsole`.
- **Testabilidade.** A `EntradaConsole` pode ser testada com respostas simuladas (um `Scanner` sobre um texto), sem teclado; a `TelaConsole`, capturando o que ela imprime.
- **Legibilidade (GRASP High Cohesion).** Uma classe de ~260 linhas que misturava leitura e desenho virou duas classes menores, cada uma com um assunto.

**Custos e limites:**

- **Mais classes:** `JogoConsole` e `MenuPrincipal` passam a receber as duas.
- **Separação não é total:** a `EntradaConsole` ainda imprime as perguntas e os avisos de validação, porque perguntar faz parte de ler.
- **Num jogo pequeno, uma classe só também era aceitável:** o `Console` original não estava errado, apenas concentrava duas tarefas.

**O que essa divisão não faz:** ela não é o que permite reaproveitar código na versão gráfica. O libGDX tem a própria forma de desenhar e de ler a entrada, então substitui o pacote `console` inteiro. O reaproveitamento na Sprint 2 vem da camada de aplicação (`Partida`, `Comando`, `ResultadoTurno`).

**Resumo:** separar ler e mostrar deixou cada classe menor e testável, mas o reaproveitamento na versão gráfica vem da camada de aplicação, não dessa divisão.

Também os pacotes foram renomeados para português: `domain` → `dominio`, `application` → `aplicacao`, `infrastructure` → `infraestrutura` (`console` mantido).

O comportamento do jogo não mudou: as mesmas 2.000 partidas automáticas com sementes fixas terminaram com os mesmos resultados antes e depois das melhorias.

## 11. Limitações conhecidas

| Limitação | Como resolver | Situação |
|---|---|---|
| `GeradorDeMissao.criarPassageiro` usa `switch`: um novo tipo de passageiro exige alterar essa classe (OCP parcial) | Lista de fábricas de passageiro | **Pendente:** decidir junto com a melhoria livre da Sprint 4 |
| `Teclado` usa `switch` para traduzir teclas | Tabela tecla → comando | Mantido de propósito: ganho pequeno, e no Android o toque terá seu próprio tradutor |
| `Missao` acumula várias regras (ocupação, colisão, embarque, movimento dos inimigos, vitória) e tende a crescer | Extrair, se crescer, as regras de movimento dos inimigos e de colisão | Mantido de propósito: ainda é coesa; dividir agora complicaria sem necessidade |
| Depois de 20 sorteios sem casa livre, o inimigo pode ficar sobre outro elemento (raro: ~0,02% dos movimentos em 3.000 cenários testados) | Sortear apenas entre as casas livres | **Resolvido na fase 7 (parte04):** sem casa livre, o inimigo fica onde estava (seção 16.8) |

## 12. Build e testes (MM-03)

- **Gradle Wrapper 9.8.0** versionado (`gradlew`, `gradlew.bat`, `gradle/wrapper/`): quem clonar o repositório não precisa instalar o Gradle.
- **Java 17** como alvo de compilação (`options.release = 17`), mesmo rodando o Gradle em um JDK mais novo (o projeto foi testado com JDK 25).
- A primeira versão usava o Gradle 8.14.3, que não roda em JDK 25 (erro *"Unsupported class file major version 69"*); o wrapper foi atualizado para o 9.8.0, que suporta do JDK 17 ao 27.
- **JUnit 5** como única dependência, só para testes (BOM 5.11.4).
- **64 testes** distribuídos pelas quatro camadas; os comandos e a lista de testes estão no `parte01/README.md`.

**Como os testes provam que as regras não dependem da interface** (pergunta prevista na apresentação): `PartidaTest`, `MissaoTest` e os demais testes de `dominio` e `aplicacao` executam partidas inteiras sem terminal, sem janela e sem arquivo. Eles montam o cenário à mão, enviam `Comando`s para a `Partida` e conferem o `ResultadoTurno`. O relógio (`RelogioAjustavel`) e o sorteio (`RandomRoteirizado`) são substituídos por versões controladas, e o ranking usa um repositório em memória.

**Verificação dos testes:** para conferir que os testes detectam erros de verdade, duas regras foram alteradas de propósito (movimento custando 2 pontos; vitória sem voltar à base). Em ambos os casos, 4 testes falharam, e voltaram a passar quando a regra foi restaurada.


## 13. Sprint 2 — módulos de plataforma, telas e ciclo de vida (planejamento)

> **Situação:** MM-04 (#4) implementou a estrutura de módulos, o lançador desktop, a classe principal com o ciclo de vida e o menu. MM-05 (#5) ligou a `Partida` às telas e ao teclado: o jogo é jogável do começo ao fim. MM-06 (#6) trocou as formas por imagens, acrescentou sons, efeitos visuais e o painel com corações de vida. Imagens e sons são gerados pelo próprio projeto (`ferramentas/GeradorDeAssets.java`).

### 13.1 Estrutura em módulos

A `parte02` parte de uma cópia da `parte01` (que permanece intacta, com a versão de terminal) e é dividida em **módulos do Gradle**: pastas que funcionam como subprojetos, cada uma com o próprio `build.gradle`, declaradas no `settings.gradle` da raiz.

```text
parte02/
├── settings.gradle        declara os módulos core e desktop
├── build.gradle           configurações comuns
├── core/                  o jogo em si (igual em qualquer plataforma)
│   └── src/main/java/missao/
│       ├── dominio/       mesmo código da parte01
│       ├── aplicacao/     mesmo código da parte01
│       ├── infraestrutura/ mesmo código da parte01
│       └── telas/         telas e tradução teclado → Comando (único pacote que usa o libGDX)
└── desktop/               lançador da janela no computador
    └── src/main/java/missao/desktop/LancadorDesktop.java
```

| Módulo | Responsabilidade | Depende de |
|---|---|---|
| `core` | Regras (`dominio`, `aplicacao`) e telas do jogo; usa o libGDX, mas não sabe em que plataforma está rodando | libGDX (API comum) |
| `desktop` | Cria a janela (tamanho, título, ícone) e inicia o jogo do `core` | `core` + backend LWJGL3 do libGDX |
| `android` *(Sprint 4)* | Inicia o mesmo jogo do `core` em uma `Activity` do Android | `core` + backend Android do libGDX |

**Justificativa da divisão:**

- **Reaproveitamento entre plataformas:** na Sprint 4, o Android entra como mais um módulo que usa o `core`, sem copiar código. O Guião pede: *"adicione o módulo Android reutilizando o código compartilhado do jogo"*.
- **Padrão do libGDX:** projetos libGDX são organizados em um módulo comum e um módulo por plataforma.
- **Regras testáveis sem janela:** os testes do `dominio` e da `aplicacao` continuam rodando no `core` sem abrir janela nem depender de OpenGL, como pede a Sprint 2.
- **Regra de dependência mantida:** `dominio` e `aplicacao` não importam nada do libGDX; só o pacote `telas` conhece o libGDX.

### 13.2 Ciclo de vida da aplicação libGDX

O libGDX controla o programa e **chama os métodos do jogo** em momentos definidos. A classe principal do jogo, `JogoMissaoMarte` (no `core`), estende `Game`, que implementa `ApplicationListener`. Cada método registra a chamada no terminal com a etiqueta `CicloDeVida`, o que permite observar a ordem durante a demonstração:

| Método | Quando o libGDX chama | O que o jogo faz |
|---|---|---|
| `create()` | Uma vez, quando a aplicação abre | Carrega imagens, sons e fontes; abre a tela inicial |
| `render()` | Repetidamente, a cada quadro (cerca de 60 vezes por segundo) | Lê a entrada, atualiza o que é preciso e desenha a tela atual |
| `resize(largura, altura)` | Ao abrir e sempre que a janela muda de tamanho (ou o celular gira) | Ajusta a câmera e o layout |
| `pause()` | Quando a aplicação perde o foco: janela minimizada no desktop, app para o fundo no Android | Pausa o jogo e a música |
| `resume()` | Quando a aplicação volta | Retoma o jogo |
| `dispose()` | Uma vez, ao fechar | **Libera** imagens, sons e fontes da memória |

**Ordem observada na execução** (`gradlew desktop:run`, abrindo a janela e fechando com ESC):

```text
[CicloDeVida] create()
[CicloDeVida] TelaMenu.show()
[CicloDeVida] resize(960, 720)
[CicloDeVida] render() - primeiro quadro (depois repete ~60 vezes por segundo)
[CicloDeVida] pause()
[CicloDeVida] dispose()
[CicloDeVida] TelaMenu.hide()
```

- `TelaMenu.show()` aparece logo após o `create()`, porque o `create()` chama `setScreen(new TelaMenu(...))`.
- No desktop, ao fechar a janela, o libGDX chama `pause()` antes de `dispose()`.
- `TelaMenu.hide()` aparece depois da linha `dispose()` porque o próprio `JogoMissaoMarte.dispose()` esconde e libera a tela atual antes de liberar os recursos.

**Liberação de recursos:** texturas, sons e fontes ocupam memória fora do controle do Java (memória de vídeo e de áudio), e por isso não são limpos automaticamente. Cada recurso carregado precisa ser liberado com `dispose()`. O Guião pede *"recursos liberados corretamente"*. No código: a classe `Recursos` cria o `SpriteBatch` e as fontes uma única vez e os libera no próprio `dispose()`, chamado pelo `JogoMissaoMarte.dispose()`; ao trocar de tela, `JogoMissaoMarte.trocarTela` libera a tela anterior.

### 13.3 Papel das telas

Cada momento do jogo é uma **tela** (`Screen`) com seu próprio ciclo de vida. A classe `Game` mostra uma tela por vez e troca entre elas:

```mermaid
flowchart LR
    Menu[TelaMenu] -->|1| Config[TelaConfiguracao]
    Config -->|ENTER| Partida[TelaPartida]
    Config -->|ESC| Menu
    Partida -->|vitória, derrota ou abandono| Fim[TelaFimDeJogo]
    Fim -->|ENTER| Menu
    Menu -->|2| Ranking[TelaRanking]
    Ranking -->|ENTER| Menu
```

| Tela | O que mostra | Entrada |
|---|---|---|
| `TelaMenu` | As 4 opções; confirmação S/N para apagar o ranking e para sair | Teclas 1 a 4, ESC, S/N |
| `TelaConfiguracao` | Nome do piloto, tamanho do mapa (2 a 15) e dificuldade, em três passos | Digitação do nome (`InputAdapter.keyTyped`), setas, F/M/D, ENTER, BACKSPACE, ESC |
| `TelaPartida` | Mapa à esquerda; à direita, piloto, pontos, vidas, a bordo, restantes, movimentos, tempo, legenda e mensagens do turno | WASD ou setas, C ou espaço, Q ou ESC |
| `TelaFimDeJogo` | Resultado; na vitória, estatísticas e registro no ranking | ENTER |
| `TelaRanking` | Top 5 (mesmo `ranking.json` do console) | ENTER |

| Método da tela | Quando é chamado |
|---|---|
| `show()` | Quando a tela passa a ser exibida |
| `render(delta)` | A cada quadro, enquanto ela é a tela atual (`delta` = segundos desde o quadro anterior) |
| `resize`, `pause`, `resume` | Repassados pelo `Game` à tela atual |
| `hide()` | Quando outra tela assume |
| `dispose()` | Quando a tela não será mais usada |

**O que uma tela faz e o que ela não faz:** a tela **lê a entrada** (teclado, e toque na Sprint 4), **converte em um `Comando`**, chama `Partida.executar(comando)` e **desenha** o estado da missão e os `Evento`s do `ResultadoTurno` (sons, efeitos, mensagens). A tela **não decide** se houve colisão, quantos pontos o jogador tem ou se ele venceu: isso continua na `Partida` e na `Missao`. É o mesmo papel que o pacote `console` tem na `parte01`, agora com gráficos.

**Como isso aparece no código da `TelaPartida`:**

1. A cada quadro, verifica as teclas da partida; `TecladoGrafico.paraComando(tecla)` traduz a tecla em `Comando` (W/A/S/D e setas → movimento; C/espaço → embarcar; Q/ESC → abandonar).
2. Chama `partida.executar(comando)` e recebe o `ResultadoTurno`.
3. `MensagensDoTurno.de(resultado, nave)` transforma os eventos em textos para o painel (as mesmas mensagens do console).
4. `SonsDoTurno.de(resultado)` escolhe os sons do turno (mover, embarcar, colisão, limite, vitória, derrota) e a tela os toca; os eventos `COLISAO` e `EMBARCOU` também disparam efeitos visuais (o mapa pisca em vermelho; um "+20" sobe da casa).
5. Desenha com `SpriteBatch`: terreno em cada casa, plataforma, a imagem de cada elemento e a nave por cima, deslizando entre as casas e girando para a direção do movimento; depois, o painel com corações de vida e a legenda com as imagens.
6. Quando a `Partida` termina, espera 1,5 s e troca para a `TelaFimDeJogo`.

`TecladoGrafico`, `MensagensDoTurno` e `SonsDoTurno` não desenham nem tocam nada, por isso têm testes próprios que rodam sem janela, sem áudio e sem relógio real (`TecladoGraficoTest`, `MensagensDoTurnoTest`, `SonsDoTurnoTest`).

**Efeitos sem duplicar regras:** a tela nunca verifica se a nave está sobre um asteroide nem recalcula pontos. Ela só reage aos `Evento`s do `ResultadoTurno`: `COLISAO` → som + piscar; `EMBARCOU` → som + "+N"; `VITORIA`/`SEM_VIDAS`/`SEM_PONTOS` → som de vitória ou derrota. O deslizar e o giro da nave são apenas animação: a posição real continua sendo a da `Nave`, no domínio.

**Troca e descarte de telas:** toda troca passa por `JogoMissaoMarte.trocarTela`, que mostra a nova tela e chama `dispose()` da anterior. As telas não criam recursos gráficos próprios: usam o `SpriteBatch`, as fontes, as texturas (imagens) e os sons da classe `Recursos`, carregados uma vez e liberados no `dispose()` ao fechar o jogo. A `TelaConfiguracao`, que registra um `InputAdapter` para receber a digitação do nome, remove esse registro em `hide()`, para que as próximas telas não continuem recebendo as teclas.

**Escolha da imagem de cada elemento:** a classe `Recursos` tem uma tabela símbolo → imagem (`registrarImagem('P', "professor.png")`). A `TelaPartida` pede `recursos.getImagem(elemento.getSimbolo())`, usando o símbolo que o próprio elemento informa. Para um novo tipo de elemento, basta uma linha nessa tabela; a tela não muda. O domínio continua sem saber de arquivos de imagem.

**Origem dos recursos:** as 9 imagens (64×64) e os 6 sons (WAV) são **desenhados e sintetizados por código** em `parte02/ferramentas/GeradorDeAssets.java` (Java 2D para as imagens; ondas senoidais e ruído para os sons), com sementes fixas. Para gerá-los de novo: `java ferramentas/GeradorDeAssets.java` na pasta `parte02`. A única obra de terceiros é a fonte DejaVu, de licença livre.

### 13.4 Como o jogo reutiliza código entre desktop e Android

| Camada | Desktop | Android | Reaproveitamento |
|---|---|---|---|
| `dominio` (Nave, Missao, Passageiro...) | ✓ | ✓ | Mesmo código, no `core` (e o mesmo da `parte01`) |
| `aplicacao` (Partida, GeradorDeMissao, Ranking...) | ✓ | ✓ | Mesmo código, no `core` (e o mesmo da `parte01`) |
| `telas` (menu, partida, HUD) | ✓ | ✓ | Mesmo código, no `core`; só a forma de entrada muda (teclado ou toque), e ambas viram o mesmo `Comando` |
| Lançador | `desktop/LancadorDesktop` | `android/` (Activity) | Específico de cada plataforma, com poucas linhas |

Em resumo: **todo o jogo fica no `core`**; cada plataforma tem apenas um lançador pequeno que diz "rode o jogo do `core` aqui". Isso funciona porque, desde a Sprint 1, as regras recebem um `Comando` e devolvem um `ResultadoTurno`, sem depender de teclado, tela ou plataforma.

### 13.5 Compatibilidade com o Java 25: a versão do LWJGL

**O que é o LWJGL:** o libGDX não fala diretamente com a placa de vídeo, a janela e o som do sistema operacional. No desktop, ele usa uma biblioteca intermediária chamada **LWJGL** (*Lightweight Java Game Library*), que faz a ponte entre o Java e as bibliotecas nativas do Windows, Linux e macOS (OpenGL para gráficos, GLFW para janela e teclado, OpenAL para som). O módulo `desktop` depende dela indiretamente, por meio do `gdx-backend-lwjgl3`.

**O problema:** o libGDX 1.14.2 traz por padrão o LWJGL da linha 3.3.x, que não funciona no Java 25 ou mais novo. O gerador oficial de projetos libGDX (gdx-liftoff) passou a usar o LWJGL 3.4.1 justamente por isso, e informa que a linha 3.4.x é necessária para compilar ou rodar com Java 25+. Como o computador de desenvolvimento usa o JDK 25 (o mesmo motivo que exigiu o Gradle 9.8.0 na MM-03), sem esse ajuste a janela não abriria.

**A solução adotada:** a versão desejada fica em `parte02/gradle.properties` (`lwjgl3Version=3.4.1`), e o `desktop/build.gradle` tem uma regra que troca **todas** as partes do LWJGL trazidas pelo libGDX por essa versão:

```groovy
configurations.configureEach {
    resolutionStrategy.eachDependency { detalhe ->
        if (detalhe.requested.group == 'org.lwjgl') {
            detalhe.useVersion(versaoLwjgl)
            detalhe.because('LWJGL 3.4.x é necessário para Java 25+')
        }
    }
}
```

O `core` não é afetado: ele não usa o LWJGL, que é exclusivo do desktop (o Android usa outro backend). Além disso, a tarefa `run` passa ao Java a opção `--enable-native-access=ALL-UNNAMED` quando o JDK é 22 ou mais novo, para evitar avisos sobre o uso de bibliotecas nativas pelo LWJGL.

**Fontes:** notas de versão do gdx-liftoff 1.14.0.8 e do libGDX 1.14.1/1.14.2 (libgdx.com).

## 14. Sprint 3 — servidor Spring Boot (MM-07 e MM-08)

O servidor fica em `parte03/servidor/` e é um projeto Gradle **independente**: não importa nada do jogo. A API completa (rotas, exemplos, códigos de erro) está documentada em `parte03/servidor/README.md`; aqui ficam as decisões e o porquê.

### 14.1 O que o Guião exige × decisões do projeto

| Item | Origem |
|---|---|
| Servidor separado do cliente, com Spring Boot | Guião |
| Cadastro, login, registro de partida, histórico do jogador e ranking global | Guião (issues MM-07 e MM-08) |
| Senha guardada como hash; nada de segredos no código, no Git ou em logs | Guião |
| Usar DTOs, sem expor entidades na API; erros padronizados | Guião |
| Testes de casos válidos e inválidos | Guião |
| Banco H2 em arquivo; token opaco em vez de JWT; interceptador em vez do Spring Security completo; regras do ranking (maior pontuação por jogador, só vitórias, desempate pelo nome) | **Decisões do projeto**, explicadas abaixo; podem ser revistas |

### 14.2 Camadas do servidor

Cada pacote (`jogador`, `autenticacao`, `partida`, `ranking`) segue o mesmo caminho:

```text
requisição HTTP ──► Controller ──► Serviço ──► Repositório ──► banco H2
                    (valida DTO)   (regras)    (Spring Data JPA)
```

- **Controller:** só traduz HTTP ↔ Java. Recebe um *record* de requisição (`@Valid` dispara as validações) e devolve um *record* de resposta.
- **Serviço:** as regras (nome repetido, conferir senha, criar sessão...). É onde está o `@Transactional`.
- **Repositório:** interface; o Spring Data gera a implementação a partir do nome do método (`findByNomeIgnoreCase`).
- **Entidade** (`Jogador`, `Sessao`, `PartidaRegistrada`): a forma da tabela. **Nunca** sai na resposta; por isso o hash da senha nunca vaza.

É a mesma ideia da parte 01 (domínio que não conhece a interface): o serviço não sabe que existe HTTP, e o controller não sabe que existe banco.

### 14.3 Segurança

- **Senha → BCrypt.** É um hash lento de propósito e com "sal" aleatório: duas pessoas com a mesma senha têm hashes diferentes, e testar milhões de senhas fica caro. O BCrypt só considera 72 bytes, então a senha é limitada a 72 (acima disso, partes da senha seriam ignoradas sem aviso).
- **Login com a mesma mensagem para "nome não existe" e "senha errada"** (`Nome ou senha incorretos.`): assim ninguém descobre quais nomes estão cadastrados.
- **Token opaco, não JWT.** No login o servidor sorteia 32 bytes (`SecureRandom`) e devolve como texto. O banco guarda **só o SHA-256** do token: quem tiver acesso ao banco não consegue usar as sessões. Escolhi o token opaco porque o logout é simples (apaga a sessão e o token morre na hora) e não há chave secreta de assinatura para guardar, que é justamente o tipo de segredo que o Guião proíbe de versionar. Um JWT exigiria essa chave e não pode ser "desligado" antes de expirar.
- **Interceptador em vez do Spring Security completo.** O `InterceptadorDeAutenticacao` lê o cabeçalho `Authorization: Bearer ...`, valida a sessão e coloca o jogador na requisição antes de o controller rodar. Do Spring Security, uso só o módulo de criptografia (BCrypt). O framework completo resolveria o mesmo problema com muito mais configuração; para três rotas protegidas, o interceptador é mais fácil de ler e de explicar.
- **Logs:** os records com senha ou token sobrescrevem `toString()` para mostrar `***`.
- **Configuração por variáveis de ambiente** (`PORT`, `MISSAO_DB_URL`, `MISSAO_TOKEN_HORAS`), com valores padrão seguros; o arquivo do banco (`dados/`) está no `.gitignore`.

### 14.4 Por que o servidor não recalcula a partida

O cliente envia o **resultado** (pontuação, passageiros, movimentos, tempo, vitória). O servidor só confere se os números são plausíveis (faixas mínimas e máximas). Isso significa que um cliente adulterado poderia mandar uma pontuação falsa. Validar de verdade exigiria enviar todos os comandos e reproduzir a partida no servidor, copiando o domínio para lá. Para o escopo do trabalho, registrei como **limitação conhecida** em vez de duplicar a lógica do jogo.

### 14.5 Ranking global

- Considera a **maior pontuação de cada jogador**, para que uma pessoa não ocupe o Top 10 inteiro.
- Só **vitórias** com pontuação positiva, como no ranking local das partes 01 e 02.
- **Empate:** ordem alfabética do nome, para o resultado ser sempre o mesmo.
- A consulta ao banco busca o máximo por jogador; a ordenação e o corte em 10 ficam em `ClassificacaoDoRanking`, uma classe sem Spring que é testada sozinha.

### 14.6 Testes

Os testes da API sobem o servidor inteiro com um H2 **em memória** e usam o `MockMvc`, que simula requisições HTTP sem abrir porta de rede. O banco é limpo antes de cada teste, então a ordem de execução não importa. Os casos cobrem cadastro e login válidos e inválidos, rotas sem token, token inventado, token expirado, logout, isolamento do histórico entre jogadores e as regras do ranking.

### 14.7 Cliente: como o jogo conversa com o servidor (MM-09)

O cliente fica em `parte03/cliente/`, uma cópia da parte 02 que ganhou a parte online (a parte 02 continua intacta). A integração segue as mesmas camadas das partes anteriores:

```text
telas (libGDX)                 TelaConta, TelaRankingGlobal, TelaHistorico, TelaFimDeJogo
   │ usa
aplicacao/online               ServicoOnline (interface) · ContaOnline · ResultadoOnline ...
   ▲ implementa
infraestrutura                 ClienteHttpDoServidor (HttpURLConnection + JSON do libGDX)
```

- **`ServicoOnline` é uma interface** (uma "porta"): diz *o que* o jogo precisa do servidor (cadastrar, entrar, sair, registrar partida, histórico, ranking), sem dizer *como*. As telas não conhecem URL, JSON nem HTTP. É o mesmo princípio do `RepositorioRanking` da parte 01: a aplicação define a interface e a infraestrutura implementa (inversão de dependência, o "D" do SOLID).
- **`ClienteHttpDoServidor`** usa `HttpURLConnection`, que existe no Java do desktop **e no Android**. O `java.net.http.HttpClient`, mais moderno, não existe no Android, e o core precisa servir às duas plataformas. O JSON é montado e lido com `JsonValue`/`JsonReader`, que já vêm no libGDX, sem biblioteca nova.
- **`ContaOnline`** guarda a sessão (token e nome) **só na memória**. Fechou o jogo, o token some. Sem sessão, o jogo fica em **modo convidado** e funciona igual à parte 02.

**Por que as chamadas rodam em outra thread**

O libGDX desenha a tela em uma única thread, cerca de 60 vezes por segundo (o `render()`). Uma requisição HTTP pode levar segundos e, se rodasse dentro do `render()`, a janela congelaria. Por isso o `JogoMissaoMarte.executarOnline(...)`:

1. entrega a chamada a uma **thread de rede** separada (`ExecutorService` com uma thread);
2. quando o servidor responde, devolve o resultado com **`Gdx.app.postRunnable`**, que agenda o código para rodar na thread de desenho no começo do próximo quadro (o libGDX só permite mexer nas telas por essa thread);
3. a tela mostra "Aguarde..." ou "Buscando no servidor..." enquanto isso.

A thread de rede é *daemon* (não impede o jogo de fechar) e é encerrada no `dispose()`.

**Erros:** o cliente traduz o status HTTP em um tipo de falha (`FalhaOnline`) com a mensagem que o próprio servidor mandou ("Nome ou senha incorretos.", "Este nome de jogador já está em uso."...). Servidor desligado vira "Sem conexão com o servidor" e o jogo segue funcionando. Token recusado (expirado ou após logout) encerra a sessão local e pede novo login.

**Endereço do servidor:** fica nas **preferências do libGDX** (arquivo na pasta do usuário, fora do projeto e do Git) e pode ser trocado na tela de conta. Isso será útil no Android: no emulador, o computador é `10.0.2.2`, não `localhost`.

**Testes do cliente:** `ClienteHttpDoServidorTest` sobe um servidor HTTP falso (o `HttpServer` do JDK) e confere o que o jogo envia e como trata cada resposta, sem depender do Spring. `ContaOnlineTest`, `EnderecoDoServidorTest`, `ResultadoOnlineTest` e `CampoDeTextoTest` testam o resto sem rede.

**Decisões do projeto nesta parte:** enviar ao servidor também as derrotas (o histórico mostra todas as partidas; o ranking só conta vitórias); manter o token só na memória (mais seguro, mas exige login a cada abertura do jogo); preencher o nome do piloto com o nome da conta (dá para trocar); `HttpURLConnection` em vez de `Gdx.net`, para poder testar o cliente sem abrir o jogo.

## 15. Sprint 4 — Android (MM-10 a MM-12)

O Android fica em `parte04/`, uma cópia da `parte03/cliente` com um terceiro módulo, `android`. A `parte03` continua intacta.

### 15.1 O que mudou na estrutura

```text
parte04/
├── core/      o jogo inteiro (igual ao da parte03/cliente)
├── desktop/   LancadorDesktop: abre uma janela no computador
└── android/   AndroidLauncher: abre o jogo no celular
```

É exatamente o que a seção 13.4 previa: o módulo `android` tem **uma classe Java**, `AndroidLauncher`, que configura a tela do celular e entrega o mesmo `JogoMissaoMarte` ao libGDX. Nenhuma regra, tela ou chamada ao servidor foi copiada para o Android. A única mudança no `core` foi um construtor novo, `JogoMissaoMarte(String servidorPadrao)`, para cada lançador indicar o servidor padrão da sua plataforma.

### 15.2 Decisões da configuração Android

| Decisão | Por quê | Origem |
|---|---|---|
| Módulo Android com APK de depuração | Exigido pela fase 6 | Guião (MM-10) |
| Plugin Android (AGP) **9.3.3** | É a versão que o gerador oficial do libGDX (gdx-liftoff) usa e testa; exige Gradle 9.5+, e o projeto já usa 9.8 | Decisão do projeto |
| `compileSdk`/`targetSdk` **36** | Exigido pelas bibliotecas AndroidX que o backend Android do libGDX usa | Decisão do projeto |
| `minSdk` **26** (Android 8.0) | O core usa `java.time` (relógio, datas) e `java.nio.file` (ranking em arquivo), que existem no Android a partir do 8.0 | Decisão do projeto |
| Bibliotecas nativas extraídas para `android/libs/` | O libGDX distribui os `.so` de cada processador dentro de `.jar`; a tarefa `copiarNativosAndroid` os extrai antes do empacotamento (mesma técnica do gerador oficial) | Decisão do projeto |
| Módulo `android` só entra se houver Android SDK | Quem não tem o SDK continua compilando e rodando o desktop. É um critério de aceite da MM-10 | Decisão do projeto, para atender o Guião |
| Servidor padrão `http://10.0.2.2:8080` no Android | No emulador, `localhost` é o próprio celular virtual; `10.0.2.2` é o computador | Decisão do projeto |
| HTTP liberado **só no APK de depuração** | O Android bloqueia HTTP sem criptografia. Liberar só na depuração permite testar com o servidor local sem enfraquecer o APK de release | Decisão do projeto |
| Rotação livre (`fullUser`) e `configChanges` | Girar o aparelho não recria a Activity; o libGDX só chama `resize()` e o `FitViewport` reajusta a imagem | Decisão do projeto; a adaptação completa ao toque é a MM-11 |

### 15.3 Ciclo de vida no Android

Os mesmos métodos da seção 13.2 são chamados, agora pelo Android:

| Acontecimento no celular | Chamada no jogo |
|---|---|
| Abrir o app | `create()` → `resize(...)` → `render()` repetido |
| Girar a tela | `resize(...)` (a Activity não é recriada) |
| Apertar o botão Início ou trocar de app | `pause()` |
| Voltar ao app | `resume()` |
| Sair pelo jogo (opção Sair) | `pause()` → `dispose()` |
| O sistema encerra o app à força (pouca memória, deslizar na lista de recentes) | `pause()` já aconteceu; `dispose()` pode **não** ser chamado. Por isso o ranking local é gravado na hora em que muda, não ao fechar |

A etiqueta `CicloDeVida` aparece no **Logcat** do Android Studio, como aparecia no terminal do desktop.

### 15.4 Controles por toque, rotação e pausa (MM-11)

**Como o toque entra sem levar regras para a interface.** Cada tela monta seus botões em um `BotoesDeToque`, uma classe simples que só guarda retângulos e responde "qual botão está neste ponto?". O que o botão faz é traduzido para a **mesma ação do teclado**:

| Tela | Botão | Vira |
|---|---|---|
| Partida | Cima, Baixo, Esq, Dir, Pegar | O `Comando` correspondente (o id do botão é o próprio nome do Comando, ex.: `MOVER_CIMA`). A `Partida` executa como se fosse a tecla |
| Nova missão | Voltar, -, +, Fácil, Médio, Difícil, Avançar | O código da tecla equivalente (ESC, setas, F/M/D, ENTER), tratado pelo mesmo `tratarTecla` |
| Menu | Opções 1 a 7 | O mesmo método `escolher(n)` chamado pelas teclas 1 a 7 |

Assim existe **um só caminho de lógica** por tela. Os botões também funcionam com o clique do mouse no computador, porque o libGDX trata o clique como um toque.

**Do toque na tela ao botão:** o Android informa o toque em pixels da tela real. `TelaBase.botaoTocado()` usa `viewport.unproject(...)` para converter esse ponto nas coordenadas virtuais 960 × 720, já descontando as faixas do `FitViewport`. Por isso o mesmo botão funciona em qualquer tamanho de tela, em retrato ou paisagem.

**Alvos sem ambiguidade:** `BotoesDeToque.adicionar` **recusa** dois botões que se sobreponham, então um layout ambíguo falha imediatamente em vez de confundir o jogador. Os botões da partida têm 80 × 80 unidades virtuais com espaço entre eles. "Sair" fica em vermelho e só abandona no **segundo toque**, dentro de 2,5 segundos. O teclado continua abandonando direto com ESC/Q, como antes.

**Desktop preservado:** a cruz de botões da partida só aparece em aparelhos com tela de toque (`Input.Peripheral.MultitouchScreen`). No computador, o painel da partida continua igual ao da parte 03, com legenda e lista de teclas.

**Rotação:** a Activity não é recriada ao girar (`configChanges` no manifesto). O libGDX chama `resize()` e o `FitViewport` recalcula a área. Como o jogo foi desenhado em 4:3, em retrato sobram faixas em cima e embaixo e os botões ficam menores. Por isso a paisagem é a orientação recomendada (ver limitações na MM-12).

**Pausa e retomada:**

- `Partida.pausar()` e `retomar()`, na camada de **aplicação**, descontam do tempo de jogo o período em segundo plano. São testadas com o relógio controlado pelo teste (`PausaDaPartidaTest`), sem relógio real.
- `TelaPartida.pause()` (chamado pelo libGDX quando o app sai da tela) pausa a partida. Ao voltar, a tela mostra **PAUSADO** até um toque ou tecla, para o jogador não ser surpreendido com a partida andando.
- Um comando recebido durante a pausa retoma a partida antes de ser executado. Pontos e regras não mudam com a pausa.
- No computador, minimizar a janela também pausa (o libGDX chama `pause()` ao minimizar).

## 16. Fase 7 — Melhoria: "Graduação em Marte" (fase_07.1, MM-13)

> **Versão final (fases 07.7 e 07.8):** o curso passou de 8 para **4 semestres**, os inimigos viraram **vilões universitários** (Procrastinação, Prazo de entrega, Semana de provas), entraram o **café** e a **coleta automática**, e o visual passou a ser **pixel art**. As seções 16.1 a 16.12 ficam como **histórico** de como a melhoria foi planejada e construída; o estado final está nas seções **16.13 a 16.15**.
>
> Planejamento escrito **antes** da implementação, como pede a MM-13. A implementação é a fase_07.2 (MM-14).
> **Origem das ideias:** o desembarque e os modos com tempo foram propostos pela Lívia, junto com o tema universitário (semestres, disciplinas, Formatura), as fases 7.3 a 7.7 e as regras de progressão (6 disciplinas por semestre, capacidade diminuindo, travessia de borda grátis). A tabela de números, a separação entre pontos e combustível e a estrutura das classes foram definidas durante o planejamento técnico da fase.

### 16.1 A melhoria

O jogo passa a ser uma **campanha de 8 semestres**, com dificuldade crescente (estilo Tetris), em dois modos:

| Modo | Regra |
|---|---|
| **Clássico** | Os 8 semestres em sequência. Perde quem zera os pontos ou estoura as faltas |
| **Contra o tempo** | Os mesmos semestres, com um **combustível medido em segundos**: o objetivo do semestre precisa ser concluído antes de acabar |

**Regras comuns:**

- Cada semestre tem **6 disciplinas** (Algoritmos, Cálculo, Física, Lógica, Programação e Banco de Dados), mostradas como **livros com o valor desenhado por cima**.
- A nave tem **capacidade limitada**: leva poucos livros por vez e precisa voltar ao **Campus** (a base, em 0,0). Ao chegar lá, **desembarca** automaticamente, e o valor dos livros entra nos pontos nesse momento.
- O mapa é fixo, de −5 a 5. **Atravessar a borda** leva a nave ao lado oposto, **sem custar ponto**: o passo conta como movimento na estatística, mas é grátis.
- Cada semestre começa com **40 créditos** (pontos) e **3 faltas** (vidas). Cada movimento custa 1 ponto, e cada colisão é uma falta. O que sobra de pontos no fim do semestre soma ao **total da campanha**.
- **Antes de cada semestre**, uma tela anuncia o objetivo: disciplinas, valor dos livros, capacidade, inimigos, faltas e, no Contra o tempo, *"Há X segundos de combustível"*.
- Concluir o 8º semestre é a **Formatura**. Ao terminar (Formatura ou derrota), o **total** vai para o ranking local e para o servidor.

**Progressão** (é um dado, uma tabela, e pode ser ajustada sem mudar as regras):

| Semestre | Valor de cada livro | Capacidade | Inimigos | Combustível |
|---|---|---|---|---|
| 1º | 10 | 4 | 0 | 85 s |
| 2º | 10 | 4 | 1 | 75 s |
| 3º | 15 | 3 | 1 | 70 s |
| 4º | 15 | 3 | 2 | 65 s |
| 5º | 20 | 2 | 2 | 65 s |
| 6º | 20 | 2 | 3 | 60 s |
| 7º | 25 | 2 | 3 | 55 s |
| 8º | 25 | 2 | 4 | 50 s |

**Por que cabe no prazo:** reaproveita a `Partida`, a `Missao` e o `GeradorDeMissao`. As novidades são poucas classes de domínio e de aplicação, duas telas novas e ajustes no painel. **Comportamento observável:** a tela do semestre, a mochila "1/2", o desembarque no Campus, a nave atravessando a borda, a contagem do combustível e a tela de Formatura.

**Viabilidade dos níveis:** foi verificada por simulação, com 3.000 semestres aleatórios por capacidade e rota eficiente. A mediana fica entre 37 e 45 movimentos, e o pior caso é 61. O combustível dá pelo menos **1,5×** o tempo de um jogador "comum" (2 movimentos por segundo, com 30% de desvios). Os 40 créditos cobrem a viagem mais longa antes do primeiro desembarque.

### 16.2 Camadas e classes afetadas

| Camada | Classe | Mudança |
|---|---|---|
| Domínio | `Semestre` (nova) | Dados de um nível: número, valor do livro, capacidade, inimigos, combustível, créditos, faltas, pendências |
| Domínio | `GradeDoCurso` (nova) | A tabela dos 8 semestres |
| Domínio | `Disciplina` (nova, filha de `Passageiro`) | Nome e valor do livro |
| Domínio | `Mapa` | Opção **toroidal**: a casa vizinha da borda é a do lado oposto. Os mapas antigos continuam com borda |
| Domínio | `Nave.mover` | Informa se o passo **atravessou** a borda |
| Domínio | `Missao` | `desembarcarNaBase()`, contador de **entregues** e vitória = todas as disciplinas entregues e a nave no Campus |
| Aplicação | `Partida` | Créditos iniciais vindos do semestre; travessia grátis; desembarque ao chegar no Campus; **combustível opcional** com o relógio injetado; novo estado `DERROTA_SEM_COMBUSTIVEL` |
| Aplicação | `Evento` | Novos eventos `DESEMBARCOU`, `ATRAVESSOU_BORDA` e `SEM_COMBUSTIVEL` |
| Aplicação | `Graduacao` (nova) | A campanha: modo, semestre atual, total acumulado; decide entre próximo semestre, Formatura e fim |
| Aplicação | `ModoDeJogo` (novo) | `CLASSICO`, `CONTRA_O_TEMPO` |
| Aplicação | `GeradorDeMissao` | `gerar(Semestre)`: mapa toroidal, livros e pendências. Só aceita o sorteio se todos os livros forem alcançáveis e a rota (com capacidade e travessia) couber nos créditos e no combustível |
| Aplicação | `ResultadoOnline` / `EntradaRanking` | Total da campanha, com a dificuldade equivalente ao semestre alcançado (1º–3º Fácil, 4º–6º Médio, 7º–8º Difícil) |
| Telas | `TelaConfiguracao` | Nome do piloto + escolha do modo (sai a escolha de mapa e dificuldade) |
| Telas | `TelaObjetivoDoSemestre` (nova) | O anúncio antes de cada semestre |
| Telas | `TelaPartida` | Painel: semestre, mochila x/y, entregues x/6, combustível; livro com o valor; "teleporte" visual na travessia |
| Telas | `TelaFimDeJogo` | Semestre concluído, Formatura ou derrota com o motivo (faltas, créditos, combustível) |
| Telas | `MensagensDoTurno`, `SonsDoTurno` | Textos e sons dos eventos novos |
| Infra / servidor | — | **Sem mudança**: o formato do ranking em arquivo e a API do servidor continuam os mesmos |

### 16.3 Pontos de extensão usados

1. **Eventos do turno** (`Evento` + `ResultadoTurno`): o desembarque, a travessia e o combustível viram eventos novos. As telas só reagem com texto, som e efeito; nenhuma regra vai para a interface.
2. **Relógio injetado** (`Clock`): o combustível usa o mesmo relógio da partida. Testes com `RelogioAjustavel` controlam o tempo sem relógio real, e a pausa da #11 já desconta o tempo parado.
3. **Verificação de viabilidade do `GeradorDeMissao`**: já existia para os pontos e só ganha capacidade, travessia e tempo.
4. **Polimorfismo de `ElementoEspacial` / `Passageiro`**: a `Disciplina` informa o próprio símbolo, descrição e valor. Mapa, painel e legenda a desenham sem `if` por tipo.
5. **Dados no lugar de condições**: a progressão é uma tabela (`GradeDoCurso`), como a `Dificuldade` já era. Ajustar o equilíbrio do jogo não muda o código das regras.
6. **Portas de ranking e servidor** (`RepositorioRanking`, `ServicoOnline`): recebem o resultado como antes, sem mudança de contrato.

### 16.4 Critérios de aceite

1. É possível escolher **Clássico** ou **Contra o tempo**. Mapa e dificuldade vêm do semestre.
2. Antes de cada semestre aparece a tela de objetivo com capacidade, valor do livro, inimigos, faltas e, no Contra o tempo, *"Há X segundos de combustível"*.
3. A nave não embarca além da capacidade. Ao chegar no Campus com livros, todos desembarcam e o valor entra nos pontos.
4. O semestre termina com vitória quando as 6 disciplinas foram entregues e a nave está no Campus.
5. Atravessar a borda leva ao lado oposto, não custa ponto e conta como movimento.
6. No Contra o tempo, o combustível chegar a zero encerra a campanha com o motivo "Combustível esgotado". Com o jogo pausado, o combustível não é gasto.
7. Os pontos se acumulam entre os semestres. Ao fim (Formatura ou derrota), o total vai para o ranking local e, com a conta conectada, para o servidor.
8. Todo semestre gerado é possível: livros alcançáveis e rota estimada dentro dos créditos e do combustível.
9. Os testes anteriores das regras continuam passando, ou cada mudança está justificada (16.6).
10. O jogo continua funcionando no desktop e no Android.

### 16.5 Casos de teste (definidos antes do código)

Todos sem janela gráfica, sem rede e sem relógio real (o tempo vem de `RelogioAjustavel`).

| # | Caso | Tipo |
|---|---|---|
| CT-01 | Mapa toroidal: sair pela direita entra pela esquerda (e nas outras 3 bordas) | normal |
| CT-02 | Mapa com borda (antigo) continua bloqueando a saída | regressão |
| CT-03 | Travessia: o passo não gasta ponto, mas conta movimento e gera `ATRAVESSOU_BORDA` | normal / limite |
| CT-04 | Embarcar com a nave cheia é recusado (`NAVE_CHEIA`) | limite |
| CT-05 | Chegar no Campus com 2 livros desembarca os 2, soma o valor e esvazia a nave (`DESEMBARCOU`) | normal |
| CT-06 | Chegar no Campus sem livros não gera desembarque nem pontos | não deve ocorrer |
| CT-07 | Passar sobre o Campus durante o caminho também desembarca (e só os livros a bordo) | limite |
| CT-08 | Vitória só com as 6 entregues; 5 entregues e 1 a bordo fora do Campus não é vitória | limite |
| CT-09 | Combustível: com o relógio avançado além do limite, a partida termina em `DERROTA_SEM_COMBUSTIVEL` | normal |
| CT-10 | Combustível: o tempo pausado não é gasto; restante exato (ex.: 65 s − 20 s = 45 s) | limite |
| CT-11 | Modo Clássico não tem combustível (nunca termina por tempo) | não deve ocorrer |
| CT-12 | `Graduacao`: vencer o semestre soma os pontos ao total e avança; vencer o 8º é a Formatura | normal / limite |
| CT-13 | `Graduacao`: perder em qualquer semestre encerra com o total acumulado até ali | normal |
| CT-14 | `GradeDoCurso`: 8 semestres, 6 disciplinas cada, capacidade nunca aumenta, inimigos nunca diminuem | dados |
| CT-15 | `GeradorDeMissao.gerar(semestre)`: em 500 sorteios, todos com 6 livros alcançáveis, sem sobreposição, Campus livre e rota dentro dos créditos e do combustível | viabilidade |
| CT-16 | Dificuldade equivalente para o ranking e o servidor: 1º–3º Fácil, 4º–6º Médio, 7º–8º Difícil | normal |
| CT-17 | Mensagens e sons dos eventos novos (`MensagensDoTurno`, `SonsDoTurno`) | normal |
| CT-18 | Todos os testes anteriores (100) continuam passando, salvo os listados em 16.6 | regressão |

### 16.6 Análise de impacto

**Modo clássico e alterações intencionais.** O jogo deixa de oferecer a partida avulsa com mapa e dificuldade escolhidos: as duas opções viram semestres. É uma **alteração intencional**, pedida pela Lívia, que o Guião permite quando documentada. As regras básicas (mover, colidir, embarcar, pontos, faltas, inimigos) continuam as mesmas e testadas. Mudanças de comportamento previstas:

| Antes | Depois | Testes afetados |
|---|---|---|
| Os pontos do passageiro entram no **embarque** | Entram no **desembarque**, no Campus | Os testes que verificam pontos logo após embarcar passam a verificar no desembarque. O total final de uma vitória continua o mesmo |
| Vitória = todos a bordo e a nave na base | Todos **entregues** e a nave no Campus. Como o desembarque é automático ao chegar, quem chega com todos a bordo vence igual | Os testes de vitória continuam válidos |
| Borda bloqueia | Nos semestres, o mapa é toroidal | Os testes da borda continuam com o `Mapa` antigo, que segue existindo |

**Arquitetura.** O domínio continua sem libGDX e sem rede. As regras novas ficam no domínio e na aplicação (`Missao`, `Partida`, `Graduacao`, `GeradorDeMissao`), e as telas só mostram. O servidor e o formato do ranking não mudam.

**Riscos e como reduzir:**

| Risco | Redução |
|---|---|
| Prazo (entrega em 07/12, 18h) | A 7.2 é a única obrigatória. As fases 7.3 a 7.7 são cortáveis, da última para a primeira. Um commit por fase |
| Níveis desequilibrados | A tabela é um dado, fácil de ajustar. A viabilidade é conferida pelo gerador (CT-15) e foi simulada |
| Quebrar o Android já validado | Rodada rápida no emulador antes do commit final |
| Ranking e servidor só conhecem 3 dificuldades | Dificuldade equivalente ao semestre (CT-16), sem mudar contratos |

### 16.7 Fases da melhoria

Cada fase é um commit próprio (`fase_07.N: ...`). Só as duas primeiras têm issue no Kanban; as demais ficam registradas pelos commits.

| Fase | Conteúdo | Registro |
|---|---|---|
| fase_07.1 | Este planejamento | MM-13 |
| fase_07.2 | Núcleo: modos, semestres, desembarque, travessia, tela de objetivo, combustível, pontos acumulados, Formatura, textos do tema, livro com valor; testes CT-01 a CT-18 | MM-14 |
| fase_07.3 | Direcional de toque: segurar para andar, parando ao bater ou embarcar; segurar a tecla no PC faz o mesmo | commit |
| fase_07.4 | Menu: História, Controles e Opções (sons, vibração, música) | commit |
| fase_07.5 | Foguinho animado e nave "batida" a cada falta | commit |
| fase_07.6 | Época de avaliação (inimigos perseguidores) e Semana de provas (chuva de meteoros) | commit |
| fase_07.7 | Visual inspirado em arcade (linhas néon) e imagens do tema | commit |

### 16.8 Implementação (fase_07.2, MM-14)

**Como ficou cada camada:**

| Camada | O que foi feito |
|---|---|
| Domínio | `Mapa.toroidal(...)`, com `ajustar` e `distancia` considerando o atalho pela borda; `Nave.mover` atravessando a borda; `Nave.desembarcarTodos` e `Missao.desembarcarNaBase` com o contador de entregues; novas classes `Disciplina`, `Semestre`, `GradeDoCurso` e `ProvaSurpresa` |
| Aplicação | `Partida` com créditos e combustível vindos de fora, travessia grátis, desembarque e `verificarCombustivel()`; eventos `DESEMBARCOU`, `ATRAVESSOU_BORDA` e `SEM_COMBUSTIVEL`; estado `DERROTA_SEM_COMBUSTIVEL`; `ModoDeJogo`; `Graduacao`; `GeradorDeMissao.gerar(Semestre)`, com busca em largura para a viabilidade; `EntradaRanking.daGraduacao` e `ResultadoOnline.daGraduacao` |
| Telas | `TelaConfiguracao` (nome + modo), `TelaObjetivoDoSemestre` (nova), `TelaPartida` (livro com valor, painel do semestre, combustível, "teleporte" na borda), `TelaFimDeJogo` (semestre concluído, Formatura, motivo da derrota, curso trancado) e novos textos e sons |
| Recursos | `livro.png`, gerado pelo `GeradorDeAssets` (capa azul com etiqueta, onde o jogo escreve o valor) |

**Mudança em relação ao plano — inimigos dos semestres.** Uma simulação de partidas inteiras com um "jogador robô" mostrou que o inimigo original, que **salta para qualquer casa** a cada turno, causa reprovações por puro azar: 21% no 8º semestre, sem chance de desviar. Para atender o pedido de "nenhum nível impossível", os semestres usam a **`ProvaSurpresa`**, um inimigo que **anda uma casa por turno**. Com um jogador que desvia (evita a casa do inimigo e as vizinhas), a vitória por semestre ficou entre **99% e 100%**, e a dificuldade passou a depender da habilidade. A `Missao` não mudou de regra (polimorfismo: só o `mover` é diferente). O `Inimigo` original continua igual para as partidas antigas.

**Correção junto:** a `Missao` agora refaz o sorteio do inimigo **a partir da casa original**. Antes, cada nova tentativa partia da casa recusada, e uma prova que anda uma casa acabaria andando duas. Se não houver casa livre, o inimigo fica onde estava. Isso também resolve a limitação antiga da seção 11.

**Simulação final** (400 semestres por linha, "jogador robô" que desvia, 40 créditos):

| Semestre | 1º | 2º | 3º | 4º | 5º | 6º | 7º | 8º |
|---|---|---|---|---|---|---|---|---|
| Vitória | 100% | 100% | 100% | 100% | 99% | 99% | 99% | 99% |
| Movimentos médios | 36 | 38 | 38 | 41 | 48 | 51 | 51 | 53 |

Ninguém perdeu por falta de créditos. No Contra o tempo, os 53 movimentos do 8º semestre levam cerca de 35 s para um jogador "comum" (2 movimentos/s com 30% de desvios), dentro dos 50 s de combustível.

**Testes:** 129 no total (100 antigos e 29 novos), todos passando.

| Classe de teste | Casos |
|---|---|
| `MapaToroidalTest` | CT-01, CT-02 e a distância pela borda |
| `DesembarqueTest` | CT-03 a CT-08 |
| `CombustivelTest` | CT-09 a CT-11, com `RelogioAjustavel` (sem relógio real) |
| `GraduacaoTest` | CT-12 e CT-13, combustível por modo e trancamento (com um gerador de teste) |
| `GradeDoCursoTest` | CT-14 e CT-16 |
| `GeradorDeSemestreTest` | CT-15: 8 semestres × 60 sorteios, e um livro cercado tornando o semestre impossível |
| `MensagensDaGraduacaoTest` | CT-17 |
| `ProvaSurpresaTest` | Anda uma casa por turno; cercada, fica parada |

**Testes antigos alterados (CT-18), todos previstos em 16.6:**

| Teste | Antes | Agora | Motivo |
|---|---|---|---|
| `PartidaTest` — embarque | Pontos somavam no embarque | Somam no desembarque | Regra nova dos pontos |
| `MensagensDoTurnoTest` — embarque | "+20 pontos!" | "na nave (1/2)" | Os pontos aparecem no desembarque |
| `MensagensDoTurnoTest` — colisão | "Vidas restantes" | "Faltas restantes" | Tema da graduação |
| `SonsDoTurnoTest` — vitória | Mover, Vitória | Mover, **Embarcar**, Vitória | Chegar à base toca o som do desembarque |

Os outros 96 testes antigos continuam iguais e passando, incluindo a borda bloqueando no mapa antigo e a vitória com o mesmo total de pontos.

**Ranking e servidor:** nenhum contrato mudou. A graduação vai com a pontuação total e a dificuldade equivalente ao último semestre jogado. Como o servidor aceita no máximo 10 resgates por partida, vão as disciplinas entregues no último semestre (0 a 6). No servidor, a graduação conta como "vitória" se ao menos um semestre foi concluído, já que o total só soma semestres vencidos.

### 16.9 Direcional de toque (fase_07.3)

Pedido da Lívia: no celular, segurar uma direção para a nave andar várias casas, sem tocar uma vez por movimento.

**Como funciona:**
- No painel da partida (só em tela de toque), um **círculo** substitui os botões Cima, Baixo, Esq e Dir. **Pegar** e **Sair** continuam como botões ao lado, para não serem acionados sem querer.
- A direção vem da posição do dedo em relação ao centro do círculo. Vale o eixo dominante (4 direções, sem diagonais) e há uma **zona morta** no centro. O dedo é "capturado" ao tocar dentro do círculo e continua valendo se arrastar para fora. O desenho mostra a seta ativa e um "botão" que acompanha o dedo.
- **Segurar para andar:** o primeiro passo é imediato. Segurando, depois de 0,25 s sai um passo a cada 0,13 s, e um toque rápido dá um passo só.
- **Freio:** a repetição para quando a nave bate, quando entrega no Campus ou quando para em cima de um livro que cabe na nave (para dar tempo de apertar Pegar). Para continuar, basta soltar ou mudar de direção.
- **No computador:** segurar W/A/S/D ou as setas tem o mesmo efeito. C/espaço e Q/ESC continuam valendo só no momento em que são apertadas.

**Sem regra na interface:** cada passo vira um `Comando` entregue à `Partida`, que conta o movimento, cobra o crédito (ou não, na travessia da borda), aplica as colisões e o desembarque. O direcional só decide **quando** pedir o próximo passo. No modo Contra o tempo, andar mais rápido economiza combustível, mas cada casa continua custando o mesmo.

**Classes:**

| Classe | Papel | Depende do libGDX? |
|---|---|---|
| `RepeticaoDeMovimento` (nova) | Ritmo: primeiro passo imediato, atraso, intervalo, mudança de direção, freio | Não (testada com tempos simulados) |
| `DirecionalDeToque` (nova) | Geometria: dentro do círculo, zona morta, eixo dominante | Não |
| `TecladoGrafico` | Ganhou `direcaoDaTecla` e a separação entre teclas de movimento e de ação | Não |
| `TelaPartida` | Lê os dedos (até 5) e as teclas pressionadas, desenha o direcional e aplica o freio a partir do resultado do turno | Sim |
| `Recursos` | Texturas do círculo e da seta, geradas em tempo de execução (próprias) | Sim |

**Testes novos:** `RepeticaoDeMovimentoTest` (passo imediato, repetição, mudança de direção, freio), `DirecionalDeToqueTest` (4 direções, zona morta, arrastar para fora) e um caso novo no `TecladoGraficoTest`. Total: **137 testes**.

**Pontos de extensão usados:** o `ResultadoTurno` (o freio reage aos eventos `COLISAO` e `DESEMBARCOU`, sem a tela conhecer as regras) e a separação "tecla/toque → `Comando` → `Partida`", que vem da parte 02.

### 16.10 Menu: História, Controles e Opções (fase_07.4)

Pedido da Lívia: explicar o contexto do jogo e os controles, e permitir ligar e desligar sons, música e vibração.

| O que | Como |
|---|---|
| **Menu com 10 opções** | 1 Jogar, 2 História, 3 Controles, 4 Opções, 5 Ranking local, 6 Ranking global, 7 Meu histórico, 8 Conta online, 9 Apagar ranking, 0 Sair. Duas colunas de 5 botões; teclado e toque chegam ao mesmo método `escolher` |
| **História e Controles** | Uma só tela de leitura, `TelaDeTexto`, com dois "construtores nomeados": `historia(...)` e `controles(...)`. Os Controles mostram o toque no celular e o teclado no computador |
| **Opções** | `TelaOpcoes`, com três botões (ou as teclas 1, 2 e 3) que ligam e desligam na hora |
| **Onde ficam as opções** | `OpcoesDoJogo` (só os valores, sem libGDX, testada). O `JogoMissaoMarte` grava nas preferências do libGDX, como o endereço do servidor, e aplica nos `Recursos` |
| **Sons** | `Recursos.tocar` respeita a opção |
| **Música de fundo** | `musica.wav`, 16 s em loop, **gerada pelo `GeradorDeAssets`** (sem arquivo de terceiros): baixo em onda triangular e melodia senoidal, em lá menor, a 120 bpm. É tocada como `Music` (lida aos poucos) com volume 0,5. No Android, o próprio libGDX pausa a música quando o app vai para segundo plano |
| **Vibração** | `JogoMissaoMarte.vibrar(...)` nas colisões, só com a opção ligada. No Android exige a permissão `VIBRATE` (declarada no manifesto); no computador não faz nada |
| **Dicas de teclado** | Nas telas de Configuração, Conta, Menu e Opções, as dicas de teclado só aparecem no computador; no celular aparecem dicas de toque. Isso resolve a limitação registrada na validação da MM-12 |

**Testes:** `OpcoesDoJogoTest` (padrão tudo ligado, cada opção independente, rótulos). Total: **140 testes**. As telas são só apresentação e foram conferidas jogando.

### 16.11 Foguinho animado e nave "batida" (fase_07.5)

Pedido da Lívia: a nave com fogo no propulsor e cada vez mais "batida" a cada dano.

| O que | Como |
|---|---|
| **Imagens novas** | Geradas pelo `GeradorDeAssets` (próprias): `nave_dano0` (intacta), `nave_dano1` (arranhões e um amassado na asa), `nave_dano2` (rachaduras, fuligem, ponta da asa quebrada, cabine trincada e uma faísca), todas **sem** a chama; e `chama0` a `chama2`, três comprimentos de chama numa imagem própria |
| **Chama animada** | Desenhada **atrás** da nave e girando junto com ela (a origem do giro é o centro da nave). Alterna os 3 quadros, 14 por segundo. Forte enquanto a nave anda (e 0,3 s depois de cada passo, o que deixa a chama contínua ao segurar o direcional); parada, só uma chama fraca de "piloto" |
| **Nave danificada** | A imagem escolhida depende das faltas restantes: sem perder nenhuma, intacta; com uma só restante, muito danificada; no meio, arranhada |
| **Onde fica a decisão** | `AparenciaDaNave` (nova, sem libGDX): `nivelDeDano(vidas, vidasIniciais)` e `quadroDaChama(tempo)`. A `TelaPartida` só desenha |

**Nenhuma regra mudou:** é só apresentação. Testes novos em `AparenciaDaNaveTest` (níveis de dano com 3 e com 5 vidas, ciclo dos quadros). Total: **143 testes**.

### 16.12 Época de avaliação e Semana de provas (fase_07.6)

Pedido da Lívia (lista de propostas da fase 7): inimigos que perseguem a nave, como no Pac-Man, e uma chuva de meteoros. A adaptação ao tema UNIFOR, com os nomes "Época de avaliação" e "Semana de provas", foi definida durante o planejamento da fase.

**Regras**

| Desafio | Como funciona | A partir de |
|---|---|---|
| **Época de avaliação** (`Perseguidor`, caneta vermelha, símbolo `E`) | A cada **3 turnos** anda **1 casa** pelo caminho mais curto até a nave (busca em largura no mapa toroidal, contornando pendências e usando o atalho pela borda). Nos outros turnos fica parado | 4º semestre (1 caneta; 2 no 8º) |
| **Semana de provas** (meteoros) | No fim de cada turno, **N casas** a até 3 de distância da nave são marcadas com um **"!"** vermelho pulsando. No turno seguinte essas casas são atingidas: se a nave estiver numa delas, ganha **uma falta** | 6º semestre (1 casa por turno; 2 no 8º) |

**Proteções para o jogo ser justo** (para cumprir o pedido da Lívia de "não quero níveis impossíveis")

- Um "!" nunca cai na casa onde a nave está, no Campus, num livro ou numa pendência. Por isso parar para pegar um livro é sempre seguro, e é sempre possível escapar.
- Depois de pegar a nave, a caneta recua para pelo menos 4 casas de distância e recomeça a contagem dos 3 turnos. Isso evita perder várias faltas seguidas.
- No Campus a nave está a salvo: a caneta não entra lá.
- **No máximo uma falta por turno**, mesmo que a nave bata e seja atingida ao mesmo tempo.
- Os desafios novos são anunciados na tela do semestre, antes de decolar.

**Onde fica cada coisa** (as camadas continuam as mesmas)

| Classe | Papel |
|---|---|
| `Inimigo` | Ganhou dois "ganchos": `moverNa(missao, random)` (o padrão é andar ao acaso) e `aposColidir(missao, random)` (o padrão é não fazer nada) |
| `Perseguidor extends ProvaSurpresa` | Sobrescreve os dois ganchos: persegue a cada 3 turnos e recua depois da colisão |
| `Missao` | Calcula o caminho (`aproximarDaNave`), recua o inimigo (`realocarLongeDaNave`), cuida dos avisos (`anunciarMeteoros` e `resolverMeteoros`) e chama `aposColisao` |
| `Partida` | Define a ordem do turno: nave → inimigos → meteoros → colisão (uma falta) → novos avisos. Gera o evento `ATINGIDA_NA_SEMANA_DE_PROVAS` |
| `Semestre` / `GradeDoCurso` | Duas colunas novas, `perseguidores` e `meteoros` |
| `GeradorDeMissao` | Os primeiros inimigos do semestre são perseguidores. Também define os meteoros por turno |
| `TelaPartida` / `MensagensDoTurno` / `TelaObjetivoDoSemestre` | Só mostram: os "!" vêm de `getAvisosDeMeteoro()`, as mensagens vêm do evento e a imagem é o `perseguidor.png` (gerada pelo `GeradorDeAssets`) |

Assim, a `Missao` não precisa saber que tipo de inimigo está movendo: cada inimigo decide como anda (polimorfismo; veja SOLID/GRASP).

**Ajuste por simulação** (400 partidas por semestre, com um robô que busca o livro mais próximo)

| Semestre | Robô "cego" (ignora inimigos e "!") | Robô "realista" (desvia de "!" e da casa do inimigo) | Robô "atento" (também não fica colado em inimigos) |
|---|---|---|---|
| 4º | 95% | 96% | 88% |
| 5º | 90% | 91% | 81% |
| 6º | 46% | 83% | 93% |
| 7º | 38% | 86% | 94% |
| 8º | 10% | 68% | 90% |

- O robô "atento" perde só por créditos: cauteloso demais, ele dá voltas maiores. Um jogador humano fica entre o "realista" e o "atento".
- A primeira versão tinha a caneta andando a cada 2 turnos. Com isso o 7º e o 8º ficavam difíceis demais, e por isso a perseguição passou para **a cada 3 turnos**.
- Quem ignora os avisos perde no 6º em diante. Esse é o objetivo: os desafios exigem atenção, mas nenhum nível é impossível.
- Testei também o 8º com 1 meteoro em vez de 2. O ganho foi pequeno (de 68% para 73%), porque o que pesa mais são as 2 canetas, então mantive 2.

**Testes novos (152 no total):**

- `PerseguidorTest`: anda a cada 3 turnos pelo caminho mais curto, usa a borda, contorna pendências, não entra no Campus e recua depois de colidir.
- `SemanaDeProvasTest`: os avisos são justos, entrar num "!" é uma falta, a casa do livro e o embarque são seguros, sem meteoros não há aviso, e há uma falta só por turno.
- `GradeDoCursoTest` e `GeradorDeSemestreTest`: as colunas novas nunca diminuem, as canetas aparecem a partir do 4º e os meteoros a partir do 6º, e o gerador respeita a tabela.
- `MensagensDaGraduacaoTest`: a mensagem própria da Semana de provas.


### 16.13 Versão final das regras: 4 semestres, vilões e café (fase_07.7)

**Pedido da Lívia:** só 4 semestres, para a demonstração não ficar longa; manter as disciplinas como passageiros, os dois modos (Clássico e Contra o tempo) e o espaço da nave diminuindo como no Tetris; dar aos inimigos um significado no contexto universitário; acrescentar o café; mapa de 11 × 11 em todos os semestres; livros e café coletados só de passar por cima.

**Os vilões** (os nomes e o significado de cada um foram propostos durante o planejamento e aprovados pela Lívia):

| No jogo | Classe | Símbolo e imagem | Como age | Por que combina |
|---|---|---|---|---|
| Obstáculo parado | `Pendencia extends Asteroide` | `F`, pilha de formulários carimbados | Não se mexe; bater é uma falta | A burocracia não anda, mas atrapalha |
| Vagueia ao acaso | `Procrastinacao extends Inimigo` (antes `ProvaSurpresa`) | `Z`, nuvem sonolenta | Anda 1 casa por turno numa direção sorteada | Aparece no caminho quando você menos espera |
| Persegue a nave | `PrazoDeEntrega extends Procrastinacao` (antes `Perseguidor`) | `R`, despertador bravo | 1 casa a cada 3 turnos pelo caminho mais curto; recua depois de pegar a nave | É lento, mas nunca desiste; recuar é o prazo prorrogado |
| Casas atingidas no turno seguinte | Semana de provas (`Missao`) | disco vermelho com "!" | Igual à seção 16.12 | Você sabe onde vai cair e pode se preparar |
| Item bom | `Cafe extends ElementoEspacial` | `C`, xícara | Passar por cima devolve 1 falta (sem passar de 3); o café some | — |

**Tabela de progressão final** (`GradeDoCurso`):

| Semestre | Livro vale | Nave leva | Vilões | Café | Combustível (Contra o tempo) |
|---|---|---|---|---|---|
| 1º — Calouro | 10 | 4 | só pendências | — | 85 s |
| 2º | 15 | 3 | Procrastinação (1) | 1 | 75 s |
| 3º | 20 | 2 | Procrastinação (1) e Prazo de entrega (1) | 1 | 65 s |
| 4º — Formando | 25 | 2 | Procrastinação (2), Prazo (1) e Semana de provas (1 casa por turno) | 1 | 55 s |

A capacidade não desce para 1 no último semestre: seriam 6 idas e voltas, e os 40 créditos acabariam. Dificuldade equivalente para o ranking e o servidor: 1º Fácil, 2º e 3º Médio, 4º Difícil.

**O que mudou no código**

| Onde | Mudança |
|---|---|
| `Partida` | **Coleta automática**, ligada pela `Graduacao` (`ativarColetaAutomatica()`): ao passar por cima, a nave pega o café e o livro (se couber; senão, evento `NAVE_CHEIA`). Nos modos antigos continua desligada, então os testes antigos não mudaram. A colisão informa **qual vilão** foi (`BATEU_NA_PENDENCIA`, `PEGA_PELA_PROCRASTINACAO`, `ALCANCADA_PELO_PRAZO`) |
| `Missao` | Lista de cafés (`tomarCafeNaPosicao`) e `elementoQueColidiu()`. O café conta como casa ocupada: inimigos não entram e a Semana de provas não cai nele |
| `Nave` | `vidasMaximas` e `recuperarVida()` (o café não passa do máximo) |
| `Semestre` | Coluna nova `cafes` |
| `MensagensDoTurno` | Mensagem própria para cada vilão e para o café (a tela final usa a última para explicar a derrota) |
| Símbolos | Cada vilão ganhou um símbolo próprio. **Erro corrigido:** o perseguidor usava `E`, o mesmo símbolo do Engenheiro, e por isso trocava a imagem dele nos modos antigos |

**Simulação** (400 partidas por semestre; robô "realista", que desvia dos "!" e da casa do inimigo): **100%, 99%, 95% e 91%** de vitórias do 1º ao 4º semestre. Nenhum semestre é impossível, e o 4º continua exigindo atenção.

**Testes novos:** `ColetaECafeTest` (coleta automática, nave cheia, modos antigos sem coleta, café até o máximo, vilão de cada colisão), `CafeTest` (café protegido de inimigos e meteoros, recuperar falta, símbolos); `GradeDoCursoTest`, `GeradorDeSemestreTest`, `GraduacaoTest` e `MensagensDaGraduacaoTest` atualizados para 4 semestres. Os testes do perseguidor e da prova surpresa viraram `PrazoDeEntregaTest` e `ProcrastinacaoTest`. **Total: 162 testes.**

### 16.14 Pixel art e telas (fase_07.8)

**Pedido da Lívia:** testar um estilo pixel art; menu e tela entre semestres mais intuitivos, usando os ícones de cada objeto para explicar a jogabilidade; menu com menos caixas; HUD menos poluído; um jeito de sair da partida pelo próprio HUD.

| O que | Como ficou |
|---|---|
| **Imagens** | Todas as da Graduação são **pixel art de 16 × 16**, ampliadas **sem suavização** (`TextureFilter.Nearest`), para os pixels continuarem nítidos. Cada imagem é uma grade de letras no `GeradorDeAssets` (cada letra é uma cor), então continuam sendo **próprias do projeto**. O fundo das telas (céu estrelado e horizonte de Marte) é gerado por código, com sorteio de semente fixa |
| **Menu** | 5 botões com ícones e sem números: Jogar, História, Controles, Configurações e Sair. Uma faixa de ícones resume a jogabilidade (pegue os livros, leve ao Campus, evite os vilões, o café devolve uma falta) |
| **Configurações** (`TelaConfiguracoes`, nova) | Volume (sons, música, vibração), Conta online, Meu histórico, Ranking local, Ranking global e Apagar ranking. Cada tela aberta daqui volta para cá |
| **História** | Texto curto e os 3 passos do objetivo com ícones (`PassosDoObjetivo`) |
| **Tela do semestre** | Valor dos livros e capacidade da nave com ícones; faltas e créditos (e, no Contra o tempo, "Há X segundos de combustível"); um cartão para cada vilão, com "NOVO!" no que estreia |
| **Entre semestres** (`TelaFimDeJogo`) | Trilha do curso até o capelo da Formatura (concluído, próximo, perdido), cartões de pontos, livros, passos e tempo, e uma prévia do que estreia no próximo semestre |
| **HUD** | Só os números do jogo, com ícones: créditos, corações das faltas, lugares da nave, os 6 livros da entrega (acendem no Campus) e a barra de combustível. As mensagens saíram do painel: só o aviso de **nave cheia** aparece, numa faixa preta semitransparente sobre o mapa, que some sozinha |
| **Telas largas** | O `FitViewport` (que deixava faixas pretas nas laterais em celulares de ~20:9) foi trocado pelo `ExtendViewport`: a área de 960 × 720 continua inteira e centralizada, e a sobra dos lados mostra o fundo, gerado mais largo (420 × 180 pixels) para não distorcer o planeta. Pedido da Lívia ao testar em paisagem no Samsung |
| **Casinha** | Ícone no canto do painel: abandona a missão, mostra "MISSÃO ABANDONADA" e volta ao menu (ESC, Q e o Voltar do celular fazem o mesmo). O total dos semestres já concluídos ainda vai para o ranking e o servidor |

**Organização do código:** o registro no ranking local e o envio ao servidor saíram da `TelaFimDeJogo` para a classe `RegistroDoCurso`, usada também pelo abandono. Assim os dois caminhos registram do mesmo jeito, sem código repetido. Nenhuma regra mudou nesta fase; os 162 testes continuam passando.

**Como as telas foram conferidas:** como as telas não podem ser abertas no ambiente de geração, cada layout foi simulado antes com as mesmas imagens e coordenadas do código, e depois a Lívia conferiu no jogo e pediu os ajustes (textos encostando no botão, informações repetidas, ícone de casinha no lugar do de três barras).

### 16.15 Teste em celular físico e correção do Java (fase_07.8)

- **Aparelho:** Samsung **SM-S731B**, Android 16, instalado pelo cabo USB (depuração USB) e jogado com o direcional de toque.
- **Erro encontrado:** o build Android falhou de novo com `jlink executable ... does not exist`. **Causa:** o arquivo `gradle/gradle-daemon-jvm.properties` pedia "qualquer Java 25", e o único Java 25 encontrado era o da extensão do VS Code, que não tem `jlink`. Tentar regravar o arquivo pedindo o Java 21 falhou também, porque o projeto não tem o plugin de download de Java. **Solução:** o arquivo foi **removido** e, no Android Studio, o **Gradle JDK** passou a ser o `jbr-25` (o Java completo que vem com o Android Studio). No terminal, basta apontar `JAVA_HOME` para a pasta `jbr` do Android Studio.

---

## 17. SOLID e GRASP no projeto (visão consolidada — #15)

Esta seção reúne, em um só lugar, **onde** cada princípio aparece no código final (`parte04`, mais o servidor da `parte03`). As seções 9 e 10 mostram as decisões da parte 01. Aqui está o resultado depois das quatro sprints e da fase 7. Para cada princípio também registro **onde ele não foi seguido por completo**, porque isso também faz parte da análise.

**Quem decidiu:** a separação em camadas (domínio, aplicação, infraestrutura, telas), os DTOs no servidor e o uso de interfaces para o ranking e o servidor vêm do **Guião**. As classes concretas abaixo foram definidas sprint a sprint, e a origem de cada ideia está indicada nas seções de cada fase.

### 17.1 SOLID

| Princípio | Onde está no código | Por que ajuda |
|---|---|---|
| **S** — Responsabilidade única | `Missao` cuida do tabuleiro (ocupação, colisão, embarque, inimigos, meteoros). `Partida` cuida de um turno (comando → eventos, pontos, vitória e derrota). `Graduacao` cuida da sequência de semestres. As telas só desenham. Fora da `TelaPartida` ficaram o texto do turno (`MensagensDoTurno`), os sons (`SonsDoTurno`), a aparência da nave (`AparenciaDaNave`), a repetição do direcional (`RepeticaoDeMovimento`) e o registro no ranking e no servidor (`RegistroDoCurso`). No servidor, cada assunto tem *Controller* (HTTP), *Servico* (regra), *Repositorio* (banco) e DTOs (`...Requisicao` e `...Resposta`) | Cada classe muda por um motivo só. Mudar um texto não mexe na regra, e mudar a regra não mexe no desenho |
| **O** — Aberto/fechado | `ElementoEspacial` e `Inimigo`. A `Disciplina`, a `Pendencia`, o `Cafe` e os vilões `Procrastinacao` e `PrazoDeEntrega` entraram como **classes novas**. O mapa desenha cada elemento pela imagem do seu símbolo (`getSimbolo()`), então eles apareceram sem mudar o código de desenho. O movimento de cada inimigo é um "gancho" (`moverNa`) que a subclasse sobrescreve | Um tipo novo de inimigo ou de passageiro não exige alterar o laço da `Missao` nem o desenho do mapa |
| **L** — Substituição de Liskov | O `PrazoDeEntrega` pode estar em qualquer lugar onde se espera um `Inimigo`. A `Missao` guarda uma `List<Inimigo>` e trata todos igual, e os testes antigos de colisão continuaram passando. A `Disciplina` embarca e desembarca como qualquer `Passageiro` | As subclasses não quebram o que a classe-mãe promete (posição, colisão, símbolo) |
| **I** — Segregação de interfaces | `RepositorioRanking` tem só carregar e salvar. `ServicoOnline` tem só o que o jogo usa do servidor (cadastrar, entrar, sair, registrar partida, histórico, ranking) | Quem implementa (arquivo, HTTP, versão de teste) não é obrigado a ter métodos que não usa |
| **D** — Inversão de dependência | A aplicação **define** `RepositorioRanking` e `ServicoOnline`, e a infraestrutura **implementa** (`RankingEmArquivo`, `ClienteHttpDoServidor`). `Clock` e `Random` são recebidos pelo construtor. No servidor, o Spring injeta os repositórios nos serviços pelo construtor | As regras não dependem de arquivo, rede nem relógio real. Por isso os testes usam `RelogioAjustavel`, sorteio controlado e repositório em memória |

### 17.2 GRASP

| Padrão | Onde está no código | Por que ajuda |
|---|---|---|
| **Information Expert** (especialista na informação) | A `Missao` conhece todos os elementos, então é ela que decide colisão, casa livre, caminho do perseguidor e onde caem os meteoros. O `Mapa` sabe dar a volta na borda (`ajustar`) e medir a distância com atalho (`distancia`). O `Semestre` sabe a própria dificuldade equivalente. O `ModoDeJogo` sabe quanto combustível dar (`combustivelDe`). A `GradeDoCurso` sabe a tabela de progressão | A regra fica com quem tem os dados, sem precisar perguntar a outras classes |
| **Creator** (criador) | A `Graduacao` cria a `Partida` de cada semestre (`iniciarSemestre`), porque tem o semestre, o modo, o piloto e os pontos acumulados. O `GeradorDeMissao` cria a `Missao` e os elementos | Quem tem os dados para criar é quem cria |
| **Controller** (controlador) | `Partida` recebe os `Comando`s do turno. `Graduacao` controla o curso (iniciar, concluir, trancar). No servidor, os `...Controller` recebem as requisições | As telas não falam direto com o domínio: falam com um controlador da aplicação |
| **Low Coupling** (baixo acoplamento) | O domínio e a aplicação não importam o libGDX. As telas não conhecem HTTP nem JSON. O servidor é um projeto separado, que não importa nada do jogo | Trocar a plataforma (desktop → Android) ou o servidor não mexe nas regras. Os mesmos testes servem às duas plataformas |
| **High Cohesion** (alta coesão) | `Recursos` (só imagens, sons e fontes), `Paleta` (só cores), `OpcoesDoJogo` (só preferências), `DirecionalDeToque` (só o círculo de toque), `TecladoGrafico` (só a tradução de teclas) | Classes pequenas, cada uma com um assunto |
| **Polymorphism** (polimorfismo) | `Inimigo.moverNa` e `aposColidir`: a Procrastinação vagueia ao acaso, e o Prazo de entrega persegue e recua. `ElementoEspacial.getSimbolo` e `getDescricao`. `ModoDeJogo` (Clássico e Contra o tempo) | Em vez de `if (inimigo é perseguidor) ...`, cada tipo decide o próprio comportamento |
| **Pure Fabrication** (invenção pura) | `GeradorDeMissao`, `Ranking`, `RankingEmArquivo`, `ClienteHttpDoServidor`, `MensagensDoTurno`, `SonsDoTurno`, `AparenciaDaNave`, `TecladoGrafico`, `RegistroDoCurso`, `PassosDoObjetivo`. Nenhuma delas existe no "mundo do jogo"; foram criadas para manter as outras coesas | Tiram do domínio as tarefas técnicas (sortear, gravar, traduzir, enviar) |
| **Indirection** (indireção) | `Comando` e `Evento` entre as telas e as regras. `ServicoOnline` e `RepositorioRanking` entre a aplicação e a infraestrutura. `JogoMissaoMarte.executarOnline` entre as telas e a thread de rede | Um intermediário evita que dois lados se conheçam diretamente |
| **Protected Variations** (variações protegidas) | Teclado, botões de toque e direcional geram o mesmo `Comando`, então a `Partida` não mudou quando o Android e o joystick chegaram. O `ServicoOnline` protege o jogo de mudanças no HTTP. O `Clock` protege as regras do relógio real | Os pontos que mais mudam (entrada, plataforma, rede, tempo) ficam atrás de uma interface estável |

### 17.3 Onde os princípios não foram seguidos por completo

| Ponto | O que acontece | Por que ficou assim |
|---|---|---|
| **`Missao` cresceu** (395 linhas) | Com a fase 7 ela ganhou o desembarque, o caminho do Prazo de entrega, os meteoros e o café. Ainda é coesa (tudo é "regra do tabuleiro"), mas está no limite do SRP | Dividir, por exemplo numa classe `SemanaDeProvas` e numa `Perseguicao`, seria o próximo passo. Não fiz por causa do prazo e para não arriscar regras que já estão testadas |
| **`TelaPartida` é grande** (748 linhas) | Desenha o mapa, o painel, os efeitos, o direcional, a faixa de avisos, o abandono e a pausa | As decisões já saíram dela (mensagens, sons, aparência, repetição). O que sobrou é desenho. Dá para separar o painel numa classe própria |
| **`switch` sobre `Evento`** em `MensagensDoTurno` e `SonsDoTurno` | Um evento novo exige um `case` novo (OCP parcial) | O `Evento` é um conjunto fechado e pequeno. O `switch` deixa claro o texto e o som de cada evento, e os testes pegam um evento esquecido |
| **`instanceof` em `Partida.tipoDeColisao`** | Para saber qual vilão causou a colisão, a `Partida` testa a classe (polimorfismo parcial) | São três casos fixos e só servem para a mensagem e o som. Um método `eventoDeColisao()` em cada elemento evitaria o `instanceof`, mas colocaria um `Evento` (da aplicação) dentro do domínio |
| **`GeradorDeMissao.criarPassageiro` usa `switch`** | O modo original (passageiros por dificuldade) ainda escolhe o tipo por índice | Ficou de fora porque a Graduação usa só `Disciplina` |
| **`PrazoDeEntrega extends Procrastinacao`** | Herança para reaproveitar o passo ao acaso como plano B | É simples e passa no teste de Liskov. Uma "estratégia de movimento" (composição) seria mais flexível se surgirem mais tipos de inimigo |

---

## 18. Limitações e erros (visão consolidada — #15)

### 18.1 Limitações do produto final

| Área | Limitação | Como resolver |
|---|---|---|
| Servidor | O servidor confia na pontuação enviada pelo jogo e só confere se ela é plausível. Um cliente adulterado poderia mandar pontos falsos | O servidor receber os comandos e reproduzir a partida |
| Servidor | Usa HTTP sem criptografia (só no ambiente local e no APK de depuração) | HTTPS em produção |
| Servidor | Banco H2 embutido; não há limite de tentativas de login | PostgreSQL (trocando só a URL e o driver) e um limite de tentativas |
| Servidor | A senha vai até 72 caracteres (limite do BCrypt) | Já é validado e informado ao jogador |
| Android | Testado no emulador (Pixel 9, API 36) e num celular físico (Samsung SM-S731B, Android 16); outros tamanhos de tela e fabricantes não foram testados | Testar em mais aparelhos |
| Android | Em retrato a imagem fica menor (o jogo foi desenhado em 4:3); paisagem é a orientação recomendada | Um layout próprio para retrato |
| Android | O APK é só de depuração, e é preciso entrar na conta a cada abertura (o token fica só na memória, por segurança) | APK de release com chave própria, fora do Git |
| Jogo | O 4º semestre é o mais exigente: um robô que só desvia dos avisos e da casa do inimigo vence 91% (seção 16.13) | Ajustar a tabela da `GradeDoCurso`, se a dificuldade incomodar |
| Código | `Missao` e `TelaPartida` grandes; `switch` sobre `Evento` (seção 17.3) | Extrair classes, como descrito |

### 18.2 Erros encontrados durante o projeto e como foram resolvidos

| Quando | Erro | Causa | Solução |
|---|---|---|---|
| Análise do original (MM-01) | Vários defeitos no jogo de console: primeira entrada descartada, `FÁCIL` virando Médio, entre outros | Leitura do teclado e regras misturadas no `Main` | Corrigidos na nova versão (tabela da seção 5) |
| Sprint 1 (MM-03) | *"Unsupported class file major version 69"* | O Gradle 8.14.3 não roda em JDK 25 | Gradle 9.8.0 |
| Sprint 1 (revisão) | Uma classe `Console` lia e desenhava; o `MenuPrincipal` criava as dependências; o domínio aceitava atalhos de teclado | Responsabilidades misturadas | Seção 10: `EntradaConsole` e `TelaConsole`, injeção pelo construtor, atalhos movidos para a entrada |
| Sprint 2 | O desktop não abria em Java 25 | O libGDX 1.14.2 traz o LWJGL 3.3.x, incompatível com o Java 25 | Forçar o LWJGL 3.4.1 (seção 13.5) |
| Sprint 4 | `jlink executable ... does not exist` ao compilar o módulo Android | O Gradle escolheu um JRE (sem `jlink`) para o daemon | *Gradle JVM criteria* = 21 (README da `parte04`) |
| Sprint 4 | Dicas de teclado apareciam no celular | As telas não sabiam a plataforma | Dicas de toque no celular (fase 7.4) |
| Fase 7.2 | Inimigo podia ficar sobre outro elemento, e uma prova surpresa podia andar 2 casas | Novo sorteio partia da casa recusada; havia um limite de 20 tentativas | O sorteio refaz a partir da casa original; sem casa livre, o inimigo fica parado (seção 16.8) |
| Fase 7.2 | O resultado dependia de sorte (21% de derrota no 8º semestre) | Inimigos que "teleportavam" para qualquer casa | Inimigos que andam uma casa (`ProvaSurpresa`, hoje `Procrastinacao`), conferido por simulação |
| Fase 7.6 | 7º e 8º semestres difíceis demais (33% a 43% de vitória) | A caneta andava a cada 2 turnos | A cada 3 turnos, com 1 caneta no 7º |
| Fase 7.7 | Nos modos antigos, o Engenheiro aparecia com a imagem do perseguidor | Os dois usavam o símbolo `E`, e a imagem do perseguidor substituía a dele | Cada vilão ganhou um símbolo próprio (`R`, `Z`, `F`, `C`) |
| Fase 7.8 | Texto da História passando por baixo do botão Voltar; informações repetidas nas telas (percebido pela Lívia ao testar) | Textos longos demais para a tela de 960 × 720 | Textos encurtados e telas reorganizadas (seção 16.14) |
| Fase 7.8 | `jlink executable ... does not exist` ao instalar no celular | `gradle-daemon-jvm.properties` pedia Java 25, e o Gradle escolheu o Java da extensão do VS Code, sem `jlink` | Arquivo removido; Gradle JDK = `jbr-25` do Android Studio (seção 16.15) |

**Erros no processo de desenvolvimento**, registrados por transparência:

- **README desatualizado.** O README citava 129 testes depois de o total mudar; foi corrigido (hoje são 162).
- **Testes com a expectativa errada (corrigidos antes da entrega).**
  - O teste da repetição do direcional esperava 6 passos, e o certo eram 7.
  - O cenário do teste de meteoros usava o sentido errado do eixo y (no domínio, "cima" diminui o y).
- **Estimativa de dificuldade otimista.** A primeira estimativa para o 8º semestre era de 78% de vitórias. Ao refazer a simulação, o resultado foi 68%, e os documentos foram corrigidos.

**Como os erros foram evitados ou pegos:**

- **Testes automáticos:** 162 no fim do projeto, todos sem janela nem rede.
- **Simulações de milhares de partidas** para conferir que os níveis eram possíveis.
- **Gerador que recusa semestres impossíveis** (a busca de rota do `GeradorDeMissao`).
- **Validação manual no emulador**, registrada em evidências (MM-12).
