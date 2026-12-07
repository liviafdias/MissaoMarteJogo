# Missão Marte Unifor — Evolução

Projeto Integrador da disciplina **Projeto e Arquitetura de Sistemas (T200 — UNIFOR)**.

O projeto evoluiu o jogo *Missão Marte Unifor* em etapas, cada uma numa pasta própria:

1. Uma aplicação Java de console, refatorada em camadas.
2. Um jogo gráfico com libGDX.
3. Um servidor de ranking (Spring Boot, API REST).
4. O mesmo jogo no Android.
5. Uma melhoria própria: a **Graduação em Marte**.

**Equipe:** Grupo02-2026-2-Composite — trabalho individual

| Integrante | GitHub | Participação |
|---|---|---|
| Lívia | [@liviafdias](https://github.com/liviafdias) | Todas as etapas: planejamento, Kanban, código, testes, validação no emulador e documentação |

---

## Estrutura do repositório

| Pasta | Etapa | Conteúdo | Testes |
|---|---|---|---|
| `parte01/` | Sprint 1 | Versão console refatorada em camadas (domínio, aplicação, infraestrutura, console) | 64 |
| `parte02/` | Sprint 2 | Versão gráfica com libGDX (módulos `core` e `desktop`) | 65 |
| `parte03/servidor/` | Sprint 3 | Servidor Spring Boot: cadastro, login, partidas e ranking global | 25 |
| `parte03/cliente/` | Sprint 3 | Jogo gráfico ligado ao servidor (conta online, ranking global, histórico) | 90 |
| `parte04/` | Sprint 4 e fase 7 | O mesmo jogo no **desktop e no Android**, com a melhoria **Graduação em Marte** | **162** |
| `docs/` | Todas | Arquitetura e decisões (`arquitetura.md`), relatório técnico (`relatorio.md`), roteiro da apresentação (`roteiro-apresentacao.md`) e planejamento das issues | — |

Cada pasta preserva a etapa anterior: nenhuma pasta antiga foi alterada depois de concluída, como pede o Guião. **A versão final do jogo é a `parte04`.**

---

## Requisitos de ambiente

| Ferramenta | Versão | Para quê |
|---|---|---|
| JDK | 17 a 27 (testado com o 25). O código é compilado para Java 17 | Todas as partes |
| Git | qualquer recente | Clonar o repositório |
| Gradle | **não precisa instalar**: cada parte tem o próprio Gradle Wrapper (9.8.0) | Build e testes |
| Android Studio (com Android SDK 36) | testado com emulador Pixel 9, API 36 | Só para o módulo `android` da `parte04` |

Sem o Android SDK, a `parte04` continua compilando e rodando no desktop: o módulo `android` é ignorado automaticamente.

---

## Demonstração rápida (versão final)

Abra **dois** terminais PowerShell na pasta do repositório.

**Terminal 1: servidor**
```powershell
cd parte03\servidor
.\gradlew.bat bootRun          # sobe em http://localhost:8080
```

**Terminal 2: jogo (desktop)**
```powershell
cd parte04
.\gradlew.bat desktop:run
```

No jogo:
1. Vá em **Configurações > Conta online** e cadastre um jogador de teste.
2. Volte e aperte **1** (Jogar). Digite o nome e escolha o modo: **C** (Clássico) ou **T** (Contra o tempo).
3. Ao terminar (Formatura ou derrota), a pontuação vai para o ranking local e para o servidor. Confira em **Configurações > Ranking global** e **Meu histórico**.

**No Android:** abra a pasta `parte04` no Android Studio, ligue o emulador e rode a configuração **android**. No emulador, o computador (onde roda o servidor) é `http://10.0.2.2:8080`, e esse já é o endereço padrão do app. Detalhes em [`parte04/README.md`](parte04/README.md).

> Use apenas dados de teste no cadastro. Nenhuma senha ou token fica no repositório.

---

## Comandos de build e teste por parte (PowerShell)

**Parte 01 — console**
```powershell
cd parte01
.\gradlew.bat test                                  # 64 testes
.\gradlew.bat jar
java -jar build\libs\missao-marte-console.jar       # joga no terminal
```

**Parte 02 — gráfica (libGDX)**
```powershell
cd parte02
.\gradlew.bat core:test                             # 65 testes
.\gradlew.bat desktop:run                           # abre o jogo
```

**Parte 03 — servidor**
```powershell
cd parte03\servidor
.\gradlew.bat test                                  # 25 testes da API (H2 em memória, MockMvc)
.\gradlew.bat bootRun                               # inicia em http://localhost:8080
```

**Parte 03 — cliente** (com o servidor rodando)
```powershell
cd parte03\cliente
.\gradlew.bat core:test                             # 90 testes
.\gradlew.bat desktop:run                           # menu 5 = conta online
```

**Parte 04 — desktop e Android (versão final)**
```powershell
cd parte04
.\gradlew.bat core:test                             # 162 testes
.\gradlew.bat desktop:run                           # abre o jogo no computador
.\gradlew.bat android:assembleDebug                 # gera o APK de depuração
.\gradlew.bat android:installDebug                  # instala no emulador ligado
```

O relatório dos testes fica em `core\build\reports\tests\test\index.html` na pasta da parte. No servidor e na parte 01, fica em `build\reports\tests\test\index.html`.

---

## API do servidor (resumo)

A documentação completa, com exemplos, códigos de erro e testes à mão, está em [`parte03/servidor/README.md`](parte03/servidor/README.md).

| Método | Rota | Precisa de token | O que faz |
|---|---|---|---|
| `POST` | `/api/jogadores` | não | Cadastra jogador (senha guardada como hash BCrypt) |
| `POST` | `/api/sessoes` | não | Login: devolve um token de sessão |
| `DELETE` | `/api/sessoes/atual` | sim | Logout: o token deixa de valer |
| `POST` | `/api/partidas` | sim | Registra o resultado de uma partida |
| `GET` | `/api/partidas/minhas` | sim | Histórico do próprio jogador (até 50) |
| `GET` | `/api/ranking` | não | Top 10 global |
| `GET` | `/actuator/health` | não | Verifica se o servidor está no ar |

O token vai no cabeçalho `Authorization: Bearer <token>`. As respostas usam DTOs, nunca as entidades do banco, e os erros seguem um formato padrão.

---

## Configurações

| Onde | Configuração | Padrão | Observação |
|---|---|---|---|
| Servidor | `MISSAO_DB_URL` (variável de ambiente) | `jdbc:h2:file:./dados/missao-marte` | O banco fica na pasta `dados/`, fora do Git |
| Servidor | `MISSAO_TOKEN_HORAS` | `24` | Validade do token, em horas |
| Jogo (desktop) | `MISSAO_SERVIDOR` (variável de ambiente, opcional) | `http://localhost:8080` | Também dá para trocar na tela **Conta online** |
| Jogo (Android) | Endereço do servidor (tela **Conta online**) | `http://10.0.2.2:8080` no emulador | Num celular físico, digite o IP do computador (na mesma rede) |
| Jogo | Sons, música e vibração (**Configurações > Volume**) | ligados | Salvos nas preferências do libGDX, fora do projeto |
| Android | `parte04/local.properties` (`sdk.dir`) | criado pelo Android Studio | **Não vai para o Git** (está no `.gitignore`) |

---

## A melhoria: Graduação em Marte (`parte04`, fase 7)

A Unifor abriu um campus em Marte, e a piloto-estudante precisa concluir os **4 semestres** do curso.

- **Objetivo de cada semestre:** buscar as 6 disciplinas (livros, cada um com o seu valor) e levá-las ao Campus. Livros e café são pegos **só de passar por cima**, e desembarcam sozinhos no Campus.
- **Dificuldade crescente, estilo Tetris:** a nave leva menos livros por vez (4, 3, 2, 2), e cada semestre traz um **vilão universitário** novo:

| Vilão | Aparece | Como age |
|---|---|---|
| Pendência (formulários) | sempre | Parada no caminho |
| Procrastinação (nuvem sonolenta) | 2º semestre | Vagueia sem rumo |
| Prazo de entrega (despertador) | 3º semestre | Persegue a nave e recua depois de pegá-la |
| Semana de provas (sinal "!") | 4º semestre | Casas marcadas são atingidas no turno seguinte |
| Café (item bom) | do 2º em diante | Devolve uma falta |

- **O mapa não tem bordas:** a nave sai por um lado e entra pelo outro.
- **Dois modos:** Clássico e **Contra o tempo** (combustível medido em segundos).
- **Celular:** **direcional de toque**; testado no emulador e num Samsung SM-S731B.
- **Visual em pixel art:** imagens de 16 × 16 geradas pelo projeto, menu com ícones, tela de **Configurações**, tela de cada semestre explicando os vilões com ícones, trilha do curso até a Formatura e um HUD só com ícones. A **casinha** no painel abandona a missão e volta ao menu.

A tabela de progressão, os critérios de aceite, os testes e as simulações que garantem que nenhum semestre é impossível estão na seção 16 de [`docs/arquitetura.md`](docs/arquitetura.md).

---

## Documentação

| Documento | Conteúdo |
|---|---|
| [`docs/arquitetura.md`](docs/arquitetura.md) | Análise do jogo original, camadas, decisões de cada sprint (e quem decidiu), **SOLID e GRASP (seção 17)** e **limitações e erros (seção 18)** |
| [`docs/relatorio.md`](docs/relatorio.md) | Relatório técnico (2 a 4 páginas) |
| [`docs/roteiro-apresentacao.md`](docs/roteiro-apresentacao.md) | Roteiro da demonstração de 10 a 15 minutos |
| `parte01/README.md` a `parte04/README.md` | Como executar, testes e detalhes de cada etapa |
| [`parte03/servidor/README.md`](parte03/servidor/README.md) | API completa, configuração e limitações do servidor |

---

## Gestão do trabalho

- Quadro Kanban: [Missão Marte - Sprints](https://github.com/users/liviafdias/projects/3).
- As tarefas são issues (MM-01 a MM-15), organizadas em milestones por sprint.
- Os commits seguem as fases, por exemplo `fase_07.6: ...`.

## Segurança

- Nenhuma senha, token ou chave fica no código ou no histórico do Git.
- As senhas são guardadas como hash BCrypt, e os tokens também são guardados como hash.
- Não vão para o Git o banco (`dados/`, `*.mv.db`), o `local.properties`, os APKs e as chaves de assinatura (`*.jks`, `*.keystore`).

## Observações

- O prazo de entrega foi alterado para 07/12/2026.
- O código-base do professor foi usado apenas como referência de estudo e não faz parte deste repositório.
- Todas as imagens e sons foram gerados pelo próprio projeto (`parte04/ferramentas/GeradorDeAssets.java`). As fontes são DejaVu, de licença livre. Não há logotipos nem personagens de terceiros.
