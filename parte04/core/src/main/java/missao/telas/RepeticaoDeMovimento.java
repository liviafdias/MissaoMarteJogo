package missao.telas;

import missao.dominio.Direcao;

/**
 * Ritmo do "segurar para andar" (fase 7.3), usado pelo direcional de toque
 * e pelas teclas de direção.
 *
 * A cada quadro a tela informa a direção pressionada naquele momento (ou
 * null) e recebe de volta a direção de um passo a executar, ou null:
 *  - ao começar a pressionar, o primeiro passo é imediato;
 *  - segurando, depois de um pequeno atraso, sai um passo a cada INTERVALO;
 *  - mudar de direção dá um passo imediato na direção nova;
 *  - travar() interrompe a repetição (a nave bateu, chegou num livro ou ao
 *    Campus): para andar de novo, é preciso soltar ou mudar de direção.
 *
 * Cada passo vira um Comando entregue à Partida, que conta o movimento e
 * aplica as regras; aqui só se decide QUANDO pedir o próximo passo.
 * Sem libGDX: testável com tempos simulados.
 */
final class RepeticaoDeMovimento {

    /** Tempo segurando antes de a repetição começar (um toque rápido = um passo). */
    static final float ATRASO_INICIAL = 0.25f;
    /** Tempo entre passos enquanto segura. */
    static final float INTERVALO = 0.13f;

    private Direcao atual;
    private float espera;
    private boolean travada;

    /**
     * @param pressionada direção pressionada agora, ou null
     * @param delta       segundos desde o quadro anterior
     * @return direção do passo a executar neste quadro, ou null
     */
    Direcao atualizar(Direcao pressionada, float delta) {
        if (pressionada == null) {
            atual = null;
            travada = false;
            return null;
        }
        if (pressionada != atual) {
            atual = pressionada;
            travada = false;
            espera = ATRASO_INICIAL;
            return pressionada;
        }
        if (travada) {
            return null;
        }
        espera -= delta;
        if (espera <= 0) {
            espera = Math.max(espera + INTERVALO, 0.01f);
            return pressionada;
        }
        return null;
    }

    /** Para a repetição até soltar ou mudar de direção. */
    void travar() {
        travada = true;
    }

    boolean estaTravada() {
        return travada;
    }
}
