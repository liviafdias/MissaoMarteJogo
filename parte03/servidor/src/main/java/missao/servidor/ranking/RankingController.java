package missao.servidor.ranking;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import missao.servidor.partida.PartidaRepositorio;
import missao.servidor.ranking.ClassificacaoDoRanking.MelhorPontuacao;

/** GET /api/ranking: Top 10 global, público (não exige token). */
@RestController
@RequestMapping("/api/ranking")
public class RankingController {

    private final PartidaRepositorio partidas;

    public RankingController(PartidaRepositorio partidas) {
        this.partidas = partidas;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<PosicaoRanking> top10() {
        List<MelhorPontuacao> melhores = partidas.melhorPontuacaoPorJogador().stream()
                .map(linha -> new MelhorPontuacao((String) linha[0], ((Number) linha[1]).intValue()))
                .toList();
        return ClassificacaoDoRanking.classificar(melhores);
    }
}
