package missao.telas;

import java.util.ArrayList;
import java.util.List;

import missao.aplicacao.Evento;
import missao.aplicacao.ResultadoTurno;

/**
 * Escolhe os sons de um turno a partir dos eventos que a Partida informou.
 * A tela não decide se houve colisão: só reage ao evento COLISAO.
 * Não usa libGDX, por isso é testada sem janela e sem áudio.
 */
public final class SonsDoTurno {

    private SonsDoTurno() {
    }

    public static List<Som> de(ResultadoTurno resultado) {
        List<Som> sons = new ArrayList<>();
        for (Evento evento : resultado.eventos()) {
            switch (evento) {
                case MOVEU:
                    sons.add(Som.MOVER);
                    break;
                case EMBARCOU:
                case DESEMBARCOU:
                case TOMOU_CAFE:
                    sons.add(Som.EMBARCAR);
                    break;
                case COLISAO:
                    sons.add(Som.COLISAO);
                    break;
                case LIMITE_DO_MAPA:
                case SEM_PASSAGEIRO:
                case NAVE_CHEIA:
                    sons.add(Som.LIMITE);
                    break;
                case VITORIA:
                    sons.add(Som.VITORIA);
                    break;
                case SEM_VIDAS:
                case SEM_PONTOS:
                case SEM_COMBUSTIVEL:
                    sons.add(Som.DERROTA);
                    break;
                default:
                    break;
            }
        }
        return sons;
    }
}
