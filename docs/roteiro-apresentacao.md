# Roteiro da apresentação — Missão Marte Unifor: Evolução

**Duração:** 10 a 15 minutos · **Apresentadora:** Lívia

## Antes de começar (preparar 10 minutos antes)

| O que | Como |
|---|---|
| Servidor no ar | `cd parte03\servidor` e `.\gradlew.bat bootRun` (esperar "Started") |
| Jogo no computador | `cd parte04` e `.\gradlew.bat desktop:run` |
| Conta de teste | Já criada (em **Configurações > Conta online**), com um nome e uma senha de teste. **Nunca** usar senha real |
| Celular | App instalado, em **paisagem**, bateria carregada |
| Plano B do celular | Emulador do Android Studio aberto (Pixel 9) |
| Abas abertas | Repositório no GitHub, Kanban (GitHub Project), `docs/arquitetura.md` (seções 17 e 18) |
| Terminal extra | Pronto para rodar `.\gradlew.bat core:test` |

> **Wi-Fi da faculdade:** redes de campus costumam bloquear a comunicação entre aparelhos. Por isso a parte online é mostrada **no computador** (jogo e servidor na mesma máquina), e o celular mostra o **jogo e o toque**. Se precisar do online no celular, use o emulador (endereço `10.0.2.2`).

## Roteiro

| Tempo | Parte | O que mostrar | O que dizer (resumo) |
|---|---|---|---|
| 0:00–1:00 | **1. Abertura** | README no GitHub | "Evoluí o Missão Marte em etapas: console em camadas, jogo gráfico com libGDX, servidor Spring Boot, Android e uma melhoria própria, a Graduação em Marte. Cada etapa está numa pasta, sem alterar as anteriores." |
| 1:00–3:00 | **2. Arquitetura** | Tabela de camadas (`docs/arquitetura.md`, seção 7) | "As regras ficam em `dominio` e `aplicacao`, sem libGDX. A tela manda um `Comando` para a `Partida` e reage ao `ResultadoTurno`. Foi isso que deixou trocar console por libGDX e teclado por toque sem mexer nas regras." Citar 2 ou 3 princípios da seção 17 (polimorfismo dos vilões, inversão de dependência no `ServicoOnline`) |
| 3:00–6:30 | **3. Demonstração: a melhoria** | Jogo no computador | Menu com ícones → **História** (3 passos) → **Jogar**, nome e modo → tela do 1º semestre com os cartões → jogar o 1º semestre (pegar livros passando por cima, entregar no Campus, borda grátis) → tela entre semestres (trilha do curso, prévia do vilão novo) → 2º semestre (Procrastinação e café) |
| 6:30–8:30 | **4. Servidor e integração** | Jogo + navegador | Terminar a graduação (ou abandonar pela **casinha**) com a conta conectada → "Resultado salvo no servidor" → **Configurações > Ranking global** e **Meu histórico**. Explicar: senha com hash BCrypt, token validado pelo interceptador, DTOs. Desligar o servidor e mostrar "Sem conexão com o servidor" com o jogo seguindo como convidado |
| 8:30–10:30 | **5. Android** | Celular (ou emulador) | Mesmo jogo, mesmo `core`. **Direcional de toque** (segurar para andar), casinha para sair, girar o aparelho sem reiniciar, pausa ao sair do app |
| 10:30–12:00 | **6. Testes** | Terminal | `.\gradlew.bat core:test` (162 testes, sem janela nem rede). Mostrar um teste de regra (ex.: `ColetaECafeTest`) e contar das simulações que garantem que nenhum semestre é impossível |
| 12:00–13:30 | **7. Gestão e fechamento** | Kanban e seção 18 | Issues MM-01 a MM-15 com histórico real; commits por fase. Limitações e o que faria com mais tempo |
| 13:30–15:00 | Perguntas | — | Ver respostas abaixo |

**Se o tempo apertar:** encurte a parte 3 (jogue só o 1º semestre) e pule a parte 6, citando só o número de testes.

## Respostas para as perguntas do Guião

**1. Como as responsabilidades mudaram entre a versão console e a versão gráfica?**
No original, a classe `Main` fazia tudo. Na nova versão, as regras ficam em `dominio` e `aplicacao` (`Partida`, `Missao`, `Graduacao`), e a interface só lê a entrada e desenha. Na versão gráfica, o pacote `console` foi trocado pelo pacote `telas` (libGDX), e as regras continuaram as mesmas.

**2. Onde ficam as regras de negócio? Como os testes demonstram que elas não dependem da interface?**
Em `dominio` e `aplicacao`, que não importam o libGDX. Os testes jogam partidas inteiras sem janela, terminal ou rede: montam o cenário, enviam `Comando`s e conferem o `ResultadoTurno`, com relógio e sorteio controlados. São 162 testes na `parte04`.

**3. Qual é a diferença entre o cliente libGDX e o servidor Spring Boot neste projeto?**
O cliente é o jogo: roda no computador e no celular, tem as regras e as telas. O servidor é um projeto separado, que não importa nada do jogo: guarda jogadores, sessões e partidas no banco H2 e oferece a API REST de cadastro, login, registro de partida, histórico e ranking.

**4. Como o cliente se comunica com a API e o que acontece quando o servidor está indisponível?**
Pela interface `ServicoOnline`, implementada por `ClienteHttpDoServidor` (HTTP com JSON). As chamadas rodam numa thread separada e voltam para a tela com `Gdx.app.postRunnable`, para o jogo não travar. Sem servidor, aparece "Sem conexão com o servidor", e o jogo continua no modo convidado, com o ranking local.

**5. Por que as senhas são armazenadas como hash? Onde o token é validado?**
Para que um vazamento do banco não revele as senhas. O BCrypt é lento de propósito e usa "sal", então duas senhas iguais geram hashes diferentes. O token é validado pelo `InterceptadorDeAutenticacao`, antes dos controllers, nas rotas protegidas. O próprio token também é guardado como hash e expira em 24 horas.

**6. O que é um DTO e por que ele é usado na API?**
É um objeto só com os dados que entram ou saem da API (por exemplo, `JogadorResposta(id, nome)`). Ele separa o contrato da API das entidades do banco: assim o hash da senha nunca sai na resposta, e o banco pode mudar sem quebrar o cliente.

**7. Como o jogo reutiliza código entre desktop e Android?**
Todo o jogo está no módulo `core`. O desktop e o Android têm só um lançador de poucas linhas cada (`LancadorDesktop` e `AndroidLauncher`). Teclado, botões e direcional geram o mesmo `Comando`, então a `Partida` não sabe de onde veio a jogada.

**8. Qual decisão de arquitetura facilitou a melhoria desenvolvida pela equipe?**
O `Comando`/`ResultadoTurno` e o polimorfismo dos elementos. Cada vilão é uma classe nova que sobrescreve `moverNa`, e a `Missao` não precisou saber qual é qual. A dificuldade dos semestres está numa tabela (`GradeDoCurso`), então equilibrar o jogo foi mudar números, conferidos por simulação.

**9. O que vocês fariam diferente se tivessem mais tempo?**
Faria o servidor reproduzir a partida a partir dos comandos, para não confiar na pontuação enviada. Também usaria HTTPS e PostgreSQL, dividiria a `Missao` e a `TelaPartida` (que cresceram), criaria um ranking por modo e testaria em mais celulares.

## Se algo der errado na hora

| Problema | O que fazer |
|---|---|
| Servidor não sobe | Mostrar os testes da API (`.\gradlew.bat test` em `parte03\servidor`) e as evidências em `docs/evidencias/android/` |
| Celular não conecta ao servidor | É a rede: mostrar o online no computador ou no emulador |
| Celular sem bateria ou sem o app | Usar o emulador do Android Studio |
| Jogo trava por algum motivo | Reabrir com `.\gradlew.bat desktop:run`; o ranking local fica salvo |
