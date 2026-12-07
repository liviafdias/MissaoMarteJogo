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
| Sprint 4 e fase 7 | `parte04` | O mesmo jogo no desktop e no Android, mais a melhoria **Graduação em Marte** | 152 |

**A melhoria (Graduação em Marte):** o jogo passa a ter 8 semestres.
- Em cada semestre, a nave busca as 6 disciplinas (livros com valor) e as leva ao Campus.
- A nave leva cada vez menos livros por vez, e os inimigos aumentam.
- Do 4º semestre em diante aparecem canetas vermelhas que perseguem a nave. Do 6º em diante, casas marcadas com "!" são atingidas no turno seguinte.
- O mapa não tem bordas: a nave sai por um lado e entra pelo outro.
- Há dois modos: Clássico e Contra o tempo (combustível em segundos).
- No celular, a nave anda com um direcional de toque.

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

**Decisão 3: o servidor como uma "porta".** A aplicação define o que precisa do servidor, e a infraestrutura implementa com `HttpURLConnection`, que existe tanto no desktop quanto no Android:

```java
public interface ServicoOnline {            // aplicacao/online
    SessaoOnline entrar(String nome, String senha);
    void registrarPartida(String token, ResultadoOnline resultado);
    List<PosicaoOnline> ranking();  ...
}
```

As chamadas de rede rodam numa thread separada e voltam para a thread de desenho com `Gdx.app.postRunnable`. Assim o jogo não congela. Com o servidor desligado, a tela mostra "Sem conexão com o servidor" e o jogo continua funcionando como convidado.

**Decisão 4: servidor independente, com DTOs e segurança.** O servidor é um projeto Gradle separado, que não importa nada do jogo. As respostas usam DTOs (*records*), nunca as entidades do banco: por exemplo, `JogadorResposta(Long id, String nome)` não carrega o hash da senha. As senhas são guardadas com BCrypt. O token de sessão é aleatório, também guardado como hash, e é validado por um interceptador antes dos controllers. Os erros têm formato padrão, e as entradas são validadas.

**Decisão 5: a melhoria sem quebrar o que existia.** O inimigo que persegue entrou como uma **classe nova**. A `Missao` só chama um "gancho" em cada inimigo, sem perguntar o tipo:

```java
public void moverInimigos(Random random) {          // dominio/Missao.java
    for (Inimigo inimigo : inimigos) inimigo.moverNa(this, random);
}
public class Perseguidor extends ProvaSurpresa {     // dominio/Perseguidor.java
    @Override public void moverNa(Missao missao, Random random) {
        turno++;
        if (turno % TURNOS_POR_PASSO != 0) {
            return;                                   // anda só a cada 3 turnos
        }
        if (!missao.aproximarDaNave(this)) {          // sem caminho: anda ao acaso
            super.moverNa(missao, random);
        }
    }
}
```

O contrato com o servidor e com o ranking não mudou. O servidor recebe o total de pontos e uma "dificuldade equivalente" (semestres 1–3 Fácil, 4–6 Médio, 7–8 Difícil).

## 3. Padrões e princípios aplicados

A lista completa, classe por classe, está na seção 17 de `docs/arquitetura.md`. Os casos mais úteis:

| Princípio / padrão | Onde aparece | Por que foi útil |
|---|---|---|
| SRP, High Cohesion | `Partida` (turno), `Missao` (tabuleiro), `Graduacao` (semestres); telas só desenham; `MensagensDoTurno` e `SonsDoTurno`; servidor em *Controller → Servico → Repositorio* | Mudar um texto não mexe na regra, e vice-versa |
| OCP, LSP, Polymorphism | `Disciplina` e `Perseguidor` como subclasses; gancho `moverNa`; legenda montada por `getSimbolo()` | A melhoria entrou sem mudar o laço da `Missao` nem o desenho |
| DIP, Indirection, Protected Variations | `RepositorioRanking` e `ServicoOnline` (definidos na aplicação); `Comando`; `Clock` e `Random` injetados | Trocar console → libGDX → Android e testar sem rede, arquivo ou relógio real |
| Information Expert | `Missao` decide colisões e o caminho do perseguidor; `Mapa` dá a volta na borda | A regra fica com quem tem os dados |
| Controller, Creator | `Partida` e `Graduacao`; a `Graduacao` cria a `Partida` de cada semestre | As telas falam com a aplicação, não com o domínio |
| Pure Fabrication | `GeradorDeMissao`, `RankingEmArquivo`, `ClienteHttpDoServidor` | Tarefas técnicas fora do domínio |

**Onde não foram seguidos por completo:** a `Missao` (364 linhas) e a `TelaPartida` (665 linhas) cresceram, e a tradução de `Evento` em texto e som usa `switch` (OCP parcial). A justificativa está na seção 17.3.

## 4. Testes realizados e resultados

| Parte | Testes | Destaques |
|---|---|---|
| `parte01` / `parte02` | 64 / 65 | Regras de turno, colisão, embarque, vitória e derrota, Top 5, entrada e sons |
| `parte03/servidor` | 25 | H2 em memória e MockMvc: senha como hash, 401, token expirado, validação (400), ranking |
| `parte03/cliente` | 90 | Cliente HTTP contra um servidor falso (`HttpServer` do JDK), sessão, endereço |
| `parte04` | **152** | Tudo isso, mais toque, direcional, semestres, combustível, borda, perseguidor e meteoros |

**As regras não dependem da interface:** os testes de domínio e aplicação jogam partidas inteiras sem janela, terminal ou rede. Eles enviam `Comando`s e conferem o `ResultadoTurno`, com relógio (`RelogioAjustavel`) e sorteio controlados. Para provar que os testes pegam erros, regras foram alteradas de propósito: os testes falharam e voltaram a passar ao restaurá-las.

**Simulações:** um "jogador robô" jogou 400 partidas por semestre.
- Semestres 1 a 5: de 91% a 100% de vitórias. 8º semestre: 68% para o robô que só desvia dos avisos, 90% para o atento.
- As simulações mudaram duas decisões: o inimigo que "teleportava" virou um que anda uma casa por vez, e o perseguidor passou de 2 para 3 turnos por passo.
- O `GeradorDeMissao` também só aceita um semestre que tenha rota possível.

**Android:** validado no emulador Pixel 9 (API 36), com evidências em `docs/evidencias/android/`. O APK instala e abre sem erros, e a rotação não reinicia o jogo (Logcat: `resize` sem novo `create()`). A pausa e a retomada funcionam, e uma partida completa foi jogada. O login, o ranking global e o envio da partida funcionaram com o servidor do computador (`10.0.2.2`).

## 5. Dificuldades, limitações e melhorias futuras

**Dificuldades:**
- **Java 25:** o Gradle 8 não roda nele (passou para o 9.8.0), e o libGDX trazia um LWJGL incompatível (foi forçado o 3.4.1).
- **Android Studio:** o build falhava com um JRE sem `jlink`. A solução foi ajustar o *Gradle JVM* para 21.
- **Equilíbrio dos níveis:** inimigos aleatórios demais deixavam o jogo injusto. Foi medido com simulações e ajustado.
- **Bugs do jogo original:** foram corrigidos (por exemplo, a primeira entrada descartada e "FÁCIL" virando Médio).

**Limitações** (seção 18 de `docs/arquitetura.md`):
- O servidor confia na pontuação enviada pelo jogo e só confere se ela é plausível.
- A comunicação local usa HTTP; o banco é o H2; não há limite de tentativas de login.
- O Android foi testado só no emulador, e o token fica só na memória (é preciso entrar a cada abertura).

**Melhorias futuras:** o servidor reproduzir a partida pelos comandos; HTTPS e PostgreSQL; dividir a `Missao` (`Perseguicao`, `SemanaDeProvas`) e o painel da `TelaPartida`; ranking por modo; testes em celulares físicos.

## 6. Participação dos integrantes

Trabalho individual. **Lívia** foi responsável por todas as etapas: planejamento das sprints e das issues (MM-01 a MM-15) no Kanban, definição da melhoria (tema universitário, regras de progressão, modos, direcional de toque), implementação, testes, validação no emulador e documentação. Os commits seguem as issues e as fases (por exemplo, `fase_07.6: ...`), o que permite acompanhar a evolução pelo histórico do repositório.
