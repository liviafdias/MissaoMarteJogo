# Relatório técnico — Missão Marte Unifor: Evolução

**Disciplina:** Projeto e Arquitetura de Sistemas (T200 — UNIFOR)\
**Equipe:** Grupo02-2026-2-Composite — Lívia ([@liviafdias](https://github.com/liviafdias)), trabalho individual\
**Repositório:** pastas `parte01` a `parte04` e `docs/` · **Kanban:** [Missão Marte - Sprints](https://github.com/users/liviafdias/projects/3)

## 1. O que foi feito

O ponto de partida foi o jogo *Missão Marte* em console, em que quase tudo ficava numa única classe `Main`: menu, leitura do teclado, regras, desenho, ranking e arquivo. Ele foi evoluído em quatro etapas, cada uma numa pasta própria e sem alterar as anteriores:

| Etapa | Pasta | Resultado | Testes |
|---|---|---|---|
| Sprint 1 | `parte01` | Console refatorado em camadas, com Gradle e JUnit 5 | 64 |
| Sprint 2 | `parte02` | Jogo gráfico com libGDX (módulos `core` e `desktop`) | 65 |
| Sprint 3 | `parte03` | Servidor Spring Boot (cadastro, login, partidas e ranking) e um cliente ligado a ele | 25 + 90 |
| Sprint 4 e fase 7 | `parte04` | O mesmo jogo no desktop e no Android, mais a melhoria **Graduação em Marte** | 162 |

**A melhoria (Graduação em Marte):** o jogo passa a ter 4 semestres.
- Em cada semestre, a nave busca as 6 disciplinas (livros com valor), pegando-as **só de passar por cima**, e as leva ao Campus.
- A nave leva cada vez menos livros por vez (4, 3, 2, 2), e cada semestre traz um **vilão universitário**: a Procrastinação, que vagueia (2º); o Prazo de entrega, que persegue a nave (3º); e a Semana de provas, que marca casas atingidas no turno seguinte (4º). Um **café** devolve uma falta.
- O mapa não tem bordas (sai por um lado, entra pelo outro), e há dois modos: Clássico e Contra o tempo (combustível em segundos).
- No celular, a nave anda com um direcional de toque. O visual é **pixel art** gerado pelo projeto, com telas que explicam o jogo por ícones.

## 2. Arquitetura e principais decisões técnicas

O código de jogo está dividido em quatro camadas. A regra de dependência é que as camadas de fora conhecem as de dentro, nunca o contrário:

| Camada | Conteúdo | Depende de |
|---|---|---|
| `dominio` | `Nave`, `Mapa`, `Missao`, elementos (`Passageiro`, `Inimigo`, `Asteroide`...), `Semestre` | nada (Java puro, **sem libGDX**) |
| `aplicacao` | `Partida`, `Graduacao`, `Comando`, `Evento`, `ResultadoTurno`, `GeradorDeMissao`; interfaces `RepositorioRanking` e `ServicoOnline` | domínio |
| `infraestrutura` | `RankingEmArquivo`, `ClienteHttpDoServidor` (implementam as interfaces) | aplicação |
| `telas` | Telas libGDX, sons, imagens, toque | aplicação |

**Decisão 1: as regras recebem um `Comando` e devolvem eventos.** A tela nunca decide se houve colisão ou quantos pontos entraram. Ela envia um `Comando` à `Partida` e reage ao `ResultadoTurno`, tocando sons, mostrando mensagens e animando:

```java
public ResultadoTurno executar(Comando comando) {   // aplicacao/Partida.java
    ...
    List<Evento> eventos = new ArrayList<>();        // MOVEU, COLISAO, DESEMBARCOU, VITORIA...
```

Foi essa decisão, tomada na Sprint 1, que permitiu trocar o console pelo libGDX na Sprint 2 e o teclado pelo toque na Sprint 4 sem reescrever as regras. Teclado, botões de toque e direcional produzem o mesmo `Comando`.

**Decisão 2: um só `core` para desktop e Android.** O jogo inteiro está no módulo `core`. Cada plataforma tem só um lançador de poucas linhas:

```java
new Lwjgl3Application(new JogoMissaoMarte(), configuracao);          // desktop
initialize(new JogoMissaoMarte(SERVIDOR_DO_EMULADOR), configuracao); // Android
```

**Decisão 3: o servidor como uma "porta".** A aplicação define o que precisa do servidor na interface `ServicoOnline` (`cadastrar`, `entrar`, `registrarPartida`, `historico`, `ranking`...), e a infraestrutura implementa em `ClienteHttpDoServidor`, com `HttpURLConnection`, que existe tanto no desktop quanto no Android. As chamadas de rede rodam numa thread separada e voltam para a thread de desenho com `Gdx.app.postRunnable`. Assim o jogo não congela. Com o servidor desligado, a tela mostra "Sem conexão com o servidor" e o jogo continua funcionando como convidado.

**Decisão 4: servidor independente, com DTOs e segurança.** O servidor é um projeto Gradle separado, que não importa nada do jogo. As respostas usam DTOs (*records*), nunca as entidades do banco: por exemplo, `JogadorResposta(Long id, String nome)` não carrega o hash da senha. As senhas são guardadas com BCrypt. O token de sessão é aleatório, também guardado como hash, e é validado por um interceptador antes dos controllers. Os erros têm formato padrão, e as entradas são validadas.

**Decisão 5: a melhoria sem quebrar o que existia.** Cada vilão entrou como uma **classe nova**. A `Missao` só chama um "gancho" em cada inimigo, sem perguntar o tipo:

```java
public void moverInimigos(Random random) {          // dominio/Missao.java
    for (Inimigo inimigo : inimigos) inimigo.moverNa(this, random);
}
public class PrazoDeEntrega extends Procrastinacao { // dominio/PrazoDeEntrega.java (resumido)
    @Override public void moverNa(Missao missao, Random random) {
        if (++turno % TURNOS_POR_PASSO != 0) return;             // anda só a cada 3 turnos
        if (!missao.aproximarDaNave(this)) super.moverNa(missao, random); // sem caminho: vagueia
    }
}
```

O contrato com o servidor e com o ranking não mudou. O servidor recebe o total de pontos e uma "dificuldade equivalente" (1º semestre Fácil, 2º e 3º Médio, 4º Difícil). A coleta automática é uma opção da `Partida` ligada só pela `Graduacao`, por isso os testes dos modos antigos não mudaram.

## 3. Padrões e princípios aplicados

A lista completa, classe por classe, está na seção 17 de `docs/arquitetura.md`. Os casos mais úteis:

| Princípio / padrão | Onde aparece | Por que foi útil |
|---|---|---|
| SRP, High Cohesion | `Partida` (turno), `Missao` (tabuleiro), `Graduacao` (semestres); telas só desenham; `MensagensDoTurno` e `SonsDoTurno`; servidor em *Controller → Servico → Repositorio* | Mudar um texto não mexe na regra, e vice-versa |
| OCP, LSP, Polymorphism | `Disciplina`, `Cafe`, `Procrastinacao` e `PrazoDeEntrega` como subclasses; gancho `moverNa`; legenda montada por `getSimbolo()` | A melhoria entrou sem mudar o laço da `Missao` nem o desenho |
| DIP, Indirection, Protected Variations | `RepositorioRanking` e `ServicoOnline` (definidos na aplicação); `Comando`; `Clock` e `Random` injetados | Trocar console → libGDX → Android e testar sem rede, arquivo ou relógio real |
| Information Expert | `Missao` decide colisões e o caminho do Prazo de entrega; `Mapa` dá a volta na borda | A regra fica com quem tem os dados |
| Controller, Creator | `Partida` e `Graduacao`; a `Graduacao` cria a `Partida` de cada semestre | As telas falam com a aplicação, não com o domínio |
| Pure Fabrication | `GeradorDeMissao`, `RankingEmArquivo`, `ClienteHttpDoServidor` | Tarefas técnicas fora do domínio |

**Onde não foram seguidos por completo:** a `Missao` (395 linhas) e a `TelaPartida` (748 linhas) cresceram, e a tradução de `Evento` em texto e som usa `switch` (OCP parcial). A justificativa está na seção 17.3.

## 4. Testes realizados e resultados

| Parte | Testes | Destaques |
|---|---|---|
| `parte01` / `parte02` | 64 / 65 | Regras de turno, colisão, embarque, vitória e derrota, Top 5, entrada e sons |
| `parte03/servidor` | 25 | H2 em memória e MockMvc: senha como hash, 401, token expirado, validação (400), ranking |
| `parte03/cliente` | 90 | Cliente HTTP contra um servidor falso (`HttpServer` do JDK), sessão, endereço |
| `parte04` | **162** | Tudo isso, mais toque, direcional, semestres, vilões, café, coleta automática, combustível e borda |

**As regras não dependem da interface:** os testes de domínio e aplicação jogam partidas inteiras sem janela, terminal ou rede. Eles enviam `Comando`s e conferem o `ResultadoTurno`, com relógio (`RelogioAjustavel`) e sorteio controlados. Para provar que os testes pegam erros, regras foram alteradas de propósito: os testes falharam e voltaram a passar ao restaurá-las.

**Simulações:** um "jogador robô" que só desvia dos avisos e da casa do inimigo jogou 400 partidas por semestre: na versão final, 100%, 99%, 95% e 91% de vitórias do 1º ao 4º. Elas mudaram decisões (o inimigo que "teleportava" passou a andar uma casa por vez; o perseguidor, de 2 para 3 turnos por passo), e o `GeradorDeMissao` só aceita semestres com rota possível.

**Android:** validado no emulador Pixel 9 (API 36), com evidências em `docs/evidencias/android/`. O APK instala e abre sem erros, e a rotação não reinicia o jogo (Logcat: `resize` sem novo `create()`). A pausa e a retomada funcionam, e uma partida completa foi jogada. O login, o ranking global e o envio da partida funcionaram com o servidor do computador (`10.0.2.2`). Na versão final, o jogo também foi instalado pelo cabo USB e jogado com o direcional num **celular físico** (Samsung SM-S731B, Android 16).

## 5. Dificuldades, limitações e melhorias futuras

**Dificuldades:**
- **Java 25:** o Gradle 8 não roda nele (passou para o 9.8.0), e o libGDX trazia um LWJGL incompatível (foi forçado o 3.4.1).
- **Android Studio:** o build falhava com um JRE sem `jlink` (o Java da extensão do VS Code). A solução final foi remover o critério de Java 25 do Gradle e usar o Java completo do Android Studio (`jbr`).
- **Equilíbrio dos níveis:** inimigos aleatórios demais deixavam o jogo injusto. Foi medido com simulações e ajustado.
- **Bugs do jogo original:** foram corrigidos (por exemplo, a primeira entrada descartada e "FÁCIL" virando Médio).

**Limitações** (seção 18 de `docs/arquitetura.md`):
- O servidor confia na pontuação enviada pelo jogo e só confere se ela é plausível.
- A comunicação local usa HTTP; o banco é o H2; não há limite de tentativas de login.
- O Android foi testado no emulador e em um só celular físico, e o token fica só na memória (é preciso entrar a cada abertura).

**Melhorias futuras:** o servidor reproduzir a partida pelos comandos; HTTPS e PostgreSQL; dividir a `Missao` (`Perseguicao`, `SemanaDeProvas`) e o painel da `TelaPartida`; ranking por modo; testes em mais celulares.

## 6. Participação dos integrantes

Trabalho individual. **Lívia** foi responsável por todas as etapas: planejamento das sprints e das issues (MM-01 a MM-15) no Kanban, definição da melhoria (tema universitário, regras de progressão, modos, direcional de toque), implementação, testes, validação no emulador e no celular e documentação. Os commits seguem as fases (ex.: `fase_07.6: ...`), o que mostra a evolução no histórico.
