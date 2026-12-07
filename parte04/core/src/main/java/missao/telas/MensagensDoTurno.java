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
                    mensagens.add("Nave cheia! Entregue no Campus para pegar mais.");
                    break;
                case TOMOU_CAFE:
                    mensagens.add(String.format("Café! Faltas restantes: %d", nave.getVidas()));
                    break;
                case EMBARCOU:
                    mensagens.add(String.format("%s na nave (%d/%d).",
                            resultado.embarcado().getNome(), nave.getQuantidadeEmbarcada(), nave.getCapacidade()));
                    break;
                case DESEMBARCOU:
                    int quantidade = resultado.desembarcados().size();
                    mensagens.add(String.format("%d %s no Campus! +%d",
                            quantidade, quantidade == 1 ? "entregue" : "entregues", resultado.pontosDesembarcados()));
                    break;
                case COLISAO:
                    if (!resultado.contem(Evento.SEM_VIDAS)) {
                        mensagens.add(String.format("%s Faltas restantes: %d", rotuloDaColisao(resultado), nave.getVidas()));
                    }
                    break;
                case SEM_VIDAS:
                    mensagens.add(rotuloDaColisao(resultado) + " Reprovado por faltas!");
                    break;
                case SEM_PONTOS:
                    mensagens.add("Sem créditos para continuar!");
                    break;
                case SEM_COMBUSTIVEL:
                    mensagens.add("Combustível esgotado!");
                    break;
                case VITORIA:
                    mensagens.add("Todas as disciplinas entregues. Semestre concluído!");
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

    /** O começo da mensagem de colisão, conforme o vilão (genérico nos modos antigos). */
    private static String rotuloDaColisao(ResultadoTurno resultado) {
        if (resultado.contem(Evento.ATINGIDA_NA_SEMANA_DE_PROVAS)) {
            return "Semana de provas!";
        }
        if (resultado.contem(Evento.ALCANCADA_PELO_PRAZO)) {
            return "O prazo te alcançou!";
        }
        if (resultado.contem(Evento.PEGA_PELA_PROCRASTINACAO)) {
            return "A procrastinação te pegou!";
        }
        if (resultado.contem(Evento.BATEU_NA_PENDENCIA)) {
            return "Bateu numa pendência!";
        }
        return "Colisão!";
    }
}
