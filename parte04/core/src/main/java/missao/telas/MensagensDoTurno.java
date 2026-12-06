package missao.telas;

import java.util.ArrayList;
import java.util.List;

import missao.aplicacao.Evento;
import missao.aplicacao.ResultadoTurno;
import missao.dominio.Nave;

/**
 * Converte os eventos de um turno nas mensagens mostradas ao jogador.
 * Não usa libGDX, por isso pode ser testada sem abrir janela.
 */
public final class MensagensDoTurno {

    private MensagensDoTurno() {
    }

    public static List<String> de(ResultadoTurno resultado, Nave nave) {
        List<String> mensagens = new ArrayList<>();
        for (Evento evento : resultado.eventos()) {
            switch (evento) {
                case LIMITE_DO_MAPA:
                    mensagens.add("Limite do mapa! A nave não pode sair da área da missão.");
                    break;
                case SEM_PASSAGEIRO:
                    mensagens.add("Nenhum passageiro nesta posição.");
                    break;
                case NAVE_CHEIA:
                    mensagens.add("Nave cheia, não foi possível embarcar.");
                    break;
                case EMBARCOU:
                    mensagens.add(String.format("%s embarcado. +%d pontos!",
                            resultado.embarcado().getNome(), resultado.embarcado().getPontuacao()));
                    break;
                case COLISAO:
                    if (!resultado.contem(Evento.SEM_VIDAS)) {
                        mensagens.add(String.format("Colisão! Vidas restantes: %d", nave.getVidas()));
                    }
                    break;
                case SEM_VIDAS:
                    mensagens.add("Colisão! Vidas zeradas. Game over!");
                    break;
                case SEM_PONTOS:
                    mensagens.add("Pontuação zerada. Game over!");
                    break;
                case VITORIA:
                    mensagens.add("Todos os passageiros embarcados e nave pousada. Missão concluída!");
                    break;
                case ABANDONOU:
                    mensagens.add("Missão abandonada.");
                    break;
                default:
                    break;
            }
        }
        return mensagens;
    }
}
