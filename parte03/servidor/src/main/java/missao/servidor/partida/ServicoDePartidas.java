package missao.servidor.partida;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import missao.servidor.jogador.Jogador;

/** Registra partidas e consulta o histórico de um jogador. */
@Service
public class ServicoDePartidas {

    private final PartidaRepositorio partidas;
    private final Clock relogio;

    public ServicoDePartidas(PartidaRepositorio partidas, Clock relogio) {
        this.partidas = partidas;
        this.relogio = relogio;
    }

    @Transactional
    public PartidaResposta registrar(Jogador jogador, PartidaRequisicao r) {
        PartidaRegistrada partida = new PartidaRegistrada(jogador, r.pontuacao(), r.dificuldade(),
                r.passageirosResgatados(), r.movimentos(), r.tempoSegundos(), r.vitoria(), Instant.now(relogio));
        return PartidaResposta.de(partidas.save(partida));
    }

    /** Só as partidas do próprio jogador: não há como consultar o histórico de outra pessoa. */
    @Transactional(readOnly = true)
    public List<PartidaResposta> historico(Jogador jogador) {
        return partidas.findTop50ByJogadorOrderByRegistradaEmDescIdDesc(jogador).stream()
                .map(PartidaResposta::de)
                .toList();
    }
}
