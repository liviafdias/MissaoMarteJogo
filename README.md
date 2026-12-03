# Missão Marte Unifor — Evolução

Projeto Integrador da disciplina **Projeto e Arquitetura de Sistemas (T200 — UNIFOR)**.

Evolução incremental do jogo *Missão Marte Unifor*: de uma aplicação Java de console até um jogo gráfico multiplataforma (libGDX + Android), com servidor de ranking (Spring Boot + API REST) e uma melhoria própria da equipe.

**Equipe:** Grupo02-2026-2-Composite — trabalho individual

| Integrante | GitHub |
|---|---|
| Lívia | [@liviafdias](https://github.com/liviafdias) |

## Estrutura do repositório

| Pasta | Conteúdo |
|---|---|
| `docs/` | Documentação: arquitetura, decisões técnicas, relatório |
| `parte01/` | Sprint 1 — versão console refatorada em camadas, com Gradle e 64 testes JUnit 5 |
| `parte02/` | Sprint 2 — versão gráfica com libGDX (módulos `core` e `desktop`) |

*(novas pastas serão adicionadas a cada etapa, sem alterar as anteriores)*

## Requisitos de ambiente

- JDK 17 a 27
- Git
- Gradle Wrapper (incluído em cada parte — não é preciso instalar o Gradle)

## Como executar

**Parte 01 — console** (PowerShell):

```powershell
cd parte01
.\gradlew.bat test                                  # roda os testes
.\gradlew.bat jar                                   # gera o jogo
java -jar build\libs\missao-marte-console.jar       # joga
```

**Parte 02 — gráfica** (PowerShell):

```powershell
cd parte02
.\gradlew.bat desktop:run                           # abre o jogo
```

Detalhes de cada parte no README da própria pasta.

## Gestão do trabalho

- Quadro Kanban: [Missão Marte - Sprints](https://github.com/users/liviafdias/projects/3)
- As tarefas são registradas como issues, organizadas em milestones por sprint.

## Observações

- O prazo de entrega foi alterado para 07/12/2026.
- O código-base do professor foi usado apenas como referência de estudo e não faz parte deste repositório.
