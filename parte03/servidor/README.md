# Servidor — Missão Marte Unifor (Sprint 3)

API REST com **Spring Boot 4.1.3** para cadastro, login, registro de partidas, histórico e ranking global.
É um projeto **independente**: não depende do código do cliente (o jogo).

## Requisitos

- JDK 17 a 27 (testado com JDK 25)
- Internet na primeira execução (o Gradle baixa o Spring Boot)

## Como executar (PowerShell, dentro de `parte03\servidor`)

| Comando | O que faz |
|---|---|
| `.\gradlew.bat bootRun` | Inicia o servidor em `http://localhost:8080` |
| `.\gradlew.bat test` | Roda os testes (banco em memória, sem abrir porta de rede) |
| `.\gradlew.bat bootJar` | Gera `build\libs\missao-marte-servidor-*.jar` (`java -jar ...` para executar) |

Para conferir se está no ar: abra `http://localhost:8080/actuator/health` no navegador → `{"status":"UP"}`.

## Configuração

Tudo tem valor padrão; nenhum segredo fica no código.

| Variável de ambiente | Padrão | Para que serve |
|---|---|---|
| `PORT` | `8080` | Porta HTTP |
| `MISSAO_DB_URL` | `jdbc:h2:file:./dados/missao-marte` | Endereço do banco H2 (arquivo na pasta `dados/`, fora do Git) |
| `MISSAO_TOKEN_HORAS` | `24` | Validade do token de sessão, em horas |

## Arquitetura

```text
src/main/java/missao/servidor/
├── ServidorMissaoMarte.java   ponto de entrada
├── config/                    PasswordEncoder (BCrypt), Clock e rotas protegidas
├── jogador/                   cadastro: Jogador (entidade), DTOs, serviço, controller
├── autenticacao/              login/logout: Sessao (entidade), token, interceptador
├── partida/                   registro e histórico de partidas
├── ranking/                   Top 10 global
└── erro/                      formato único de erro (ErroResposta) e tratador global
```

Camadas em cada pacote: **controller** (recebe HTTP e valida o DTO) → **serviço** (regras) → **repositório** (Spring Data JPA) → **banco H2**.

- **DTOs:** a API recebe e devolve *records* (`CadastroRequisicao`, `JogadorResposta`, `PartidaResposta`...). As entidades JPA (`Jogador`, `Sessao`, `PartidaRegistrada`) nunca saem na resposta, então o hash da senha e os dados internos não vazam.
- **Senhas:** guardadas como **hash BCrypt** (lento e com "sal" aleatório). A resposta nunca contém a senha nem o hash.
- **Token:** no login, o servidor cria um token aleatório de 32 bytes e o devolve **uma única vez**. O banco guarda só o **hash SHA-256** do token. O token é validado no `InterceptadorDeAutenticacao` (que chama `ServicoDeAutenticacao.validar`) **antes** de a requisição chegar ao controller das rotas protegidas.
- **Logs:** os DTOs com senha ou token sobrescrevem `toString()` para mostrar `***`; nenhum código registra senhas ou tokens.

## Endpoints

| Método | Rota | Token? | Corpo | Resposta |
|---|---|---|---|---|
| `POST` | `/api/jogadores` | não | `{"nome", "senha"}` | `201` `{"id", "nome"}` |
| `POST` | `/api/sessoes` | não | `{"nome", "senha"}` | `200` `{"token", "nome", "expiraEm"}` |
| `DELETE` | `/api/sessoes/atual` | **sim** | — | `204` (token deixa de valer) |
| `POST` | `/api/partidas` | **sim** | ver abaixo | `201` partida registrada |
| `GET` | `/api/partidas/minhas` | **sim** | — | `200` até 50 partidas do próprio jogador, mais recentes primeiro |
| `GET` | `/api/ranking` | não | — | `200` Top 10: `[{"posicao", "nome", "melhorPontuacao"}]` |
| `GET` | `/actuator/health` | não | — | `200` `{"status":"UP"}` |

Token: cabeçalho `Authorization: Bearer <token>`.

**Validações**

- Cadastro: `nome` de 3 a 20 caracteres (letras, números, espaço, `.`, `-`, `_`), único sem diferenciar maiúsculas; `senha` de 6 a 72 caracteres.
- Partida (`POST /api/partidas`):

```json
{
  "pontuacao": 42,
  "dificuldade": "MEDIO",
  "passageirosResgatados": 4,
  "movimentos": 21,
  "tempoSegundos": 35,
  "vitoria": true
}
```

`dificuldade`: `FACIL`, `MEDIO` ou `DIFICIL`. Todos os campos são obrigatórios; números negativos ou fora da faixa são recusados.

**Ranking:** considera a **maior pontuação de cada jogador**, só em **vitórias** com pontuação positiva. Empate: ordem alfabética do nome. No máximo 10 posições.

**Formato de erro** (o mesmo em toda a API):

```json
{
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Dados inválidos.",
  "campos": [ { "campo": "nome", "problema": "deve ter de 3 a 20 caracteres" } ],
  "momento": "2026-12-05T17:30:00Z"
}
```

| Status | Quando |
|---|---|
| `400` | Campos inválidos, JSON malformado ou valor inexistente (ex.: dificuldade) |
| `401` | Login incorreto (mesma mensagem para nome inexistente e senha errada) ou token ausente/inválido/expirado |
| `409` | Nome de jogador já usado |

## Testando a API à mão (PowerShell, com o servidor rodando)

```powershell
$base = "http://localhost:8080"
Invoke-RestMethod -Method Post -Uri "$base/api/jogadores" -ContentType "application/json" -Body '{"nome":"Livia","senha":"segredo123"}'
$sessao = Invoke-RestMethod -Method Post -Uri "$base/api/sessoes" -ContentType "application/json" -Body '{"nome":"Livia","senha":"segredo123"}'
$auth = @{ Authorization = "Bearer $($sessao.token)" }
Invoke-RestMethod -Method Post -Uri "$base/api/partidas" -Headers $auth -ContentType "application/json" -Body '{"pontuacao":42,"dificuldade":"MEDIO","passageirosResgatados":4,"movimentos":21,"tempoSegundos":35,"vitoria":true}'
Invoke-RestMethod -Uri "$base/api/partidas/minhas" -Headers $auth
Invoke-RestMethod -Uri "$base/api/ranking"
```

O arquivo `requisicoes.http` traz as mesmas chamadas para a extensão **REST Client** do VS Code.

## Testes

| Classe | O que verifica |
|---|---|
| `CadastroELoginTest` | Cadastro válido, senha guardada como hash, nome repetido (409), campos inválidos (400), JSON malformado, login válido e inválido (401), token guardado como hash |
| `PartidasTest` | Rotas sem token ou com token inventado (401), registro e histórico, isolamento entre jogadores, dados inválidos (400), logout, token expirado |
| `RankingApiTest` | Ranking público, maior pontuação por jogador, derrotas não contam, limite de 10, desempate pelo nome |
| `ClassificacaoDoRankingTest` | Regra de ordenação isolada (sem banco e sem Spring) |
| `GeradorDeTokenTest` | Tokens diferentes e hash estável |

Os testes da API sobem o servidor com um banco H2 **em memória**, limpo antes de cada teste, e usam o **MockMvc** para simular requisições HTTP sem abrir porta de rede.

## Limitações

- **O servidor não executa a lógica do jogo:** ele confia na pontuação enviada pelo cliente e só verifica se os valores são plausíveis. Um cliente modificado poderia enviar uma pontuação falsa. Resolver isso exigiria que o servidor recebesse os comandos da partida e a reproduzisse.
- **HTTP sem criptografia** em ambiente local. Em uma publicação real, seria obrigatório usar HTTPS para o token e a senha não trafegarem abertos.
- **H2** é um banco embutido, adequado para desenvolvimento e demonstração; em produção seria trocado por um banco como PostgreSQL (só mudando `MISSAO_DB_URL` e a dependência do driver).
- Não há limite de tentativas de login (proteção contra força bruta).
