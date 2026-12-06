# Issues da fase 7 (fases 7.3 a 7.7)

Textos para criar no GitHub (Issues > New issue) e colocar no projeto "Missão Marte - Sprints", na Sprint 4.
As fases 7.1 (MM-13) e 7.2 (MM-14) já existem.

---

## [Fase 7.3] Direcional de toque

**Objetivo:** como jogadora no celular, quero segurar uma direção para a nave andar várias casas, sem tocar uma vez por movimento.

**Critérios de aceite**
- [ ] Um direcional circular no painel da partida substitui os botões Cima, Baixo, Esq e Dir; Pegar e Sair continuam separados.
- [ ] A direção vem da posição do dedo (4 direções, sem diagonais), com uma zona morta no centro.
- [ ] Segurando, a nave anda uma casa por vez num ritmo fixo; cada casa é um comando entregue à `Partida` (conta movimento e gasta ponto normalmente).
- [ ] A repetição para ao bater, ao embarcar ou ao desembarcar; para continuar, é preciso soltar e tocar de novo.
- [ ] No computador, segurar uma tecla de direção tem o mesmo efeito.
- [ ] A lógica do direcional (direção, zona morta, ritmo, parada) é testada sem libGDX.

**Etiquetas:** tipo:desenvolvimento, tipo:teste

---

## [Fase 7.4] Menu: História, Controles e Opções

**Objetivo:** como jogadora, quero entender o contexto e os controles do jogo e ajustar sons e vibração.

**Critérios de aceite**
- [ ] Opção **História**: texto da "Graduação em Marte".
- [ ] Opção **Controles**: teclado no computador e toque no celular.
- [ ] Opção **Opções**: sons liga/desliga, música de fundo liga/desliga e vibração liga/desliga, guardados nas preferências.
- [ ] A música de fundo é gerada pelo próprio projeto (sem arquivo de terceiros).
- [ ] A vibração acontece nas colisões, só no Android, com a permissão declarada no manifesto.
- [ ] As dicas de teclado deixam de aparecer no celular.

**Etiquetas:** tipo:desenvolvimento

---

## [Fase 7.5] Foguinho animado e nave danificada

**Objetivo:** como jogadora, quero ver a nave com fogo no propulsor e com marcas de dano a cada falta.

**Critérios de aceite**
- [ ] A chama atrás da nave é animada enquanto ela se move.
- [ ] A nave tem uma aparência para cada número de faltas restantes (intacta, arranhada, muito danificada).
- [ ] As imagens são geradas pelo `GeradorDeAssets` (próprias).
- [ ] É só visual: nenhuma regra muda e todos os testes continuam passando.

**Etiquetas:** tipo:desenvolvimento

---

## [Fase 7.6] Época de avaliação e Semana de provas

**Objetivo:** como jogadora, quero desafios novos nos semestres mais avançados.

**Critérios de aceite**
- [ ] **Época de avaliação:** inimigos perseguidores (a partir do 4º semestre) andam em direção à nave a cada 2 turnos, contornando obstáculos e considerando a travessia de borda.
- [ ] **Semana de provas:** em semestres definidos, casas são marcadas com um aviso e atingidas no turno seguinte; estar na casa atingida é uma falta.
- [ ] O gerador continua garantindo semestres possíveis.
- [ ] As regras novas ficam no domínio e na aplicação, com testes determinísticos (sorteio com semente fixa).

**Etiquetas:** tipo:desenvolvimento, tipo:teste

---

## [Fase 7.7] Visual inspirado em arcade e imagens do tema

**Objetivo:** como jogadora, quero um visual de fliperama clássico, com os elementos do tema universitário.

**Critérios de aceite**
- [ ] Estilo de linhas claras e brilhantes sobre fundo escuro, com fonte de aparência retrô (licença livre).
- [ ] Imagens novas e próprias: livros (disciplinas), Campus, pendências, provas surpresa e a nave com capelo.
- [ ] Nenhum logo, marca ou personagem de terceiros; o estilo é só inspirado no gênero arcade.
- [ ] O jogo continua legível em retrato e paisagem.

**Etiquetas:** tipo:desenvolvimento
