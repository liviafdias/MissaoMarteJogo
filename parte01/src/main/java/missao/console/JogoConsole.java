package missao.console;

import missao.aplicacao.Comando;
import missao.aplicacao.Evento;
import missao.aplicacao.Partida;
import missao.aplicacao.ResultadoTurno;

/**
 * Laço de uma partida no console: desenha, lê a tecla, entrega o comando à
 * Partida e traduz os eventos do turno em mensagens. Nenhuma regra de jogo aqui.
 */
public class JogoConsole {

    private final EntradaConsole entrada;
    private final TelaConsole tela;

    public JogoConsole(EntradaConsole entrada, TelaConsole tela) {
        this.entrada = entrada;
        this.tela = tela;
    }

    public void jogar(Partida partida) {
        while (!partida.getEstado().terminou()) {
            tela.desenharMapa(partida.getMissao());
            tela.mostrarStatus(partida);

            char tecla = entrada.lerTecla("Para onde ir? ");
            if (entrada.entradaEncerrada()) {
                tela.mostrarMensagem("Entrada encerrada. Missão abandonada.");
                partida.executar(Comando.ABANDONAR);
                return;
            }
            Comando comando = Teclado.paraComando(tecla);
            if (comando == null) {
                tela.mostrarErro("Comando desconhecido. Use w, s, a, d, c ou q.");
                continue;
            }
            mostrar(partida.executar(comando), partida);
        }
    }

    private void mostrar(ResultadoTurno resultado, Partida partida) {
        for (Evento evento : resultado.eventos()) {
            switch (evento) {
                case LIMITE_DO_MAPA:
                    tela.mostrarErro("Limite do mapa! A nave não pode sair da área da missão.");
                    break;
                case SEM_PASSAGEIRO:
                    tela.mostrarErro("Nenhum passageiro nesta posição.");
                    break;
                case NAVE_CHEIA:
                    tela.mostrarErro("Nave cheia, não foi possível embarcar.");
                    break;
                case EMBARCOU:
                    tela.mostrarMensagem(String.format("%s embarcado. +%d pontos!",
                            resultado.embarcado().getNome(), resultado.embarcado().getPontuacao()));
                    break;
                case COLISAO:
                    if (!resultado.contem(Evento.SEM_VIDAS)) {
                        tela.mostrarMensagem(String.format("Colisão! Vidas restantes: %d",
                                partida.getMissao().getNave().getVidas()));
                    }
                    break;
                case SEM_VIDAS:
                    tela.mostrarMensagem("Colisão! Vidas zeradas. Game over!");
                    break;
                case SEM_PONTOS:
                    tela.mostrarMensagem("Pontuação zerada. Game over!");
                    break;
                case VITORIA:
                    tela.mostrarMensagem("Todos os passageiros embarcados e nave pousada. Missão concluída!");
                    break;
                case ABANDONOU:
                    tela.mostrarMensagem("Missão abandonada. Voltando ao menu...");
                    break;
                default:
                    break;
            }
        }
    }
}
