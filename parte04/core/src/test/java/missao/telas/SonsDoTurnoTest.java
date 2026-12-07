package missao.telas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missao.aplicacao.Comando;
import missao.aplicacao.Partida;
import missao.apoio.RelogioAjustavel;
import missao.dominio.Asteroide;
import missao.dominio.Dificuldade;
import missao.dominio.Mapa;
import missao.dominio.Missao;
import missao.dominio.Nave;
import missao.dominio.Professor;

/** Os sons vêm dos eventos da Partida; o teste não abre janela nem toca áudio. */
class SonsDoTurnoTest {

    private Partida partida(Missao missao) {
        return new Partida(missao, Dificuldade.MEDIO, "Teste", new Random(1), new RelogioAjustavel());
    }

    @Test
    @DisplayName("Movimento comum toca o som de mover")
    void movimento() {
        Missao m = new Missao(new Mapa(2), new Nave("T", 1, 3));
        m.addPassageiro(new Professor("P", 2, 2));
        assertEquals(List.of(Som.MOVER), SonsDoTurno.de(partida(m).executar(Comando.MOVER_DIREITA)));
    }

    @Test
    @DisplayName("Colisão toca o som de colisão; na última vida, também o de derrota")
    void colisao() {
        Missao m = new Missao(new Mapa(2), new Nave("T", 1, 1));
        m.addPassageiro(new Professor("P", 2, 2));
        m.addAsteroide(new Asteroide(1, 0));

        assertEquals(List.of(Som.MOVER, Som.COLISAO, Som.DERROTA),
                SonsDoTurno.de(partida(m).executar(Comando.MOVER_DIREITA)));
    }

    @Test
    @DisplayName("Embarque e vitória tocam seus sons; comando recusado toca o de limite")
    void embarqueVitoriaELimite() {
        Missao m = new Missao(new Mapa(2), new Nave("T", 1, 3));
        m.addPassageiro(new Professor("P", 1, 0));
        Partida p = partida(m);

        assertEquals(List.of(Som.LIMITE), SonsDoTurno.de(p.executar(Comando.EMBARCAR)));
        p.executar(Comando.MOVER_DIREITA);
        assertEquals(List.of(Som.EMBARCAR), SonsDoTurno.de(p.executar(Comando.EMBARCAR)));
        // Fase 7: chegar à base desembarca o passageiro (som de embarque) antes da vitória
        assertEquals(List.of(Som.MOVER, Som.EMBARCAR, Som.VITORIA), SonsDoTurno.de(p.executar(Comando.MOVER_ESQUERDA)));
    }

    @Test
    @DisplayName("Todo som tem seu arquivo .wav em assets/sons")
    void arquivos() {
        // O Gradle roda os testes do core a partir da pasta core; assets fica um nível acima
        for (Som som : Som.values()) {
            Path arquivo = Path.of("..", "assets", "sons", som.getArquivo());
            assertTrue(Files.exists(arquivo), "arquivo ausente: " + arquivo);
        }
    }
}
