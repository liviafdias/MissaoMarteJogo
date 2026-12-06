package missao.infraestrutura;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import missao.aplicacao.ranking.EntradaRanking;
import missao.aplicacao.ranking.RepositorioRanking;
import missao.dominio.Dificuldade;

/**
 * Lê e grava o ranking em um arquivo JSON, sem bibliotecas externas.
 *
 * - Grava a dificuldade pelo nome da constante (FACIL/MEDIO/DIFICIL).
 * - O leitor respeita aspas: nomes com vírgula ou chaves não corrompem o arquivo.
 * - Data/hora gravada em ISO e convertida para LocalDateTime na leitura.
 * - Aceita as chaves antigas (name/score) de versões anteriores.
 */
public class RankingEmArquivo implements RepositorioRanking {

    private final Path caminho;

    public RankingEmArquivo(Path caminho) {
        this.caminho = caminho;
    }

    @Override
    public List<EntradaRanking> carregar() {
        if (!Files.exists(caminho)) {
            return new ArrayList<>();
        }
        try {
            String json = new String(Files.readAllBytes(caminho), StandardCharsets.UTF_8).trim();
            return parse(json);
        } catch (IOException e) {
            // arquivo ilegível não deve impedir o jogo de rodar
            return new ArrayList<>();
        }
    }

    @Override
    public void salvar(List<EntradaRanking> entradas) {
        StringBuilder builder = new StringBuilder("[");
        for (int i = 0; i < entradas.size(); i++) {
            EntradaRanking entrada = entradas.get(i);
            if (i > 0) {
                builder.append(",");
            }
            builder.append("{\"nome\":\"").append(escapar(entrada.nome()))
                   .append("\",\"pontuacao\":").append(entrada.pontuacao())
                   .append(",\"dataHora\":\"").append(entrada.dataHora())
                   .append("\",\"passageirosResgatados\":").append(entrada.passageirosResgatados())
                   .append(",\"dificuldade\":\"").append(entrada.dificuldade().name())
                   .append("\",\"tempoJogo\":").append(entrada.tempoJogoSegundos())
                   .append("}");
        }
        builder.append("]");
        try {
            Files.write(caminho, builder.toString().getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível salvar o ranking: " + e.getMessage(), e);
        }
    }

    @Override
    public void apagar() {
        try {
            Files.deleteIfExists(caminho);
        } catch (IOException e) {
            throw new UncheckedIOException("Não foi possível apagar o ranking: " + e.getMessage(), e);
        }
    }

    // ---------- leitura do JSON ----------

    private List<EntradaRanking> parse(String json) {
        List<EntradaRanking> entradas = new ArrayList<>();
        for (String objeto : extrairObjetos(json)) {
            EntradaRanking entrada = construir(lerCampos(objeto));
            if (entrada != null) {
                entradas.add(entrada);
            }
        }
        return entradas;
    }

    /** Separa os blocos entre chaves, ignorando chaves dentro de aspas. */
    private List<String> extrairObjetos(String json) {
        List<String> objetos = new ArrayList<>();
        boolean dentroDeAspas = false;
        int inicio = -1;
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '"' && !escapado(json, i)) {
                dentroDeAspas = !dentroDeAspas;
            } else if (!dentroDeAspas && c == '{') {
                inicio = i + 1;
            } else if (!dentroDeAspas && c == '}' && inicio >= 0) {
                objetos.add(json.substring(inicio, i));
                inicio = -1;
            }
        }
        return objetos;
    }

    /** Lê pares chave:valor respeitando aspas. */
    private Map<String, String> lerCampos(String corpo) {
        List<String> partes = new ArrayList<>();
        boolean dentroDeAspas = false;
        StringBuilder atual = new StringBuilder();
        for (int i = 0; i < corpo.length(); i++) {
            char c = corpo.charAt(i);
            if (c == '"' && !escapado(corpo, i)) {
                dentroDeAspas = !dentroDeAspas;
                atual.append(c);
            } else if (c == ',' && !dentroDeAspas) {
                partes.add(atual.toString());
                atual.setLength(0);
            } else {
                atual.append(c);
            }
        }
        if (atual.length() > 0) {
            partes.add(atual.toString());
        }

        Map<String, String> campos = new LinkedHashMap<>();
        for (String parte : partes) {
            int separador = indiceDoisPontosForaDeAspas(parte);
            if (separador >= 0) {
                campos.put(limpar(parte.substring(0, separador)), limpar(parte.substring(separador + 1)));
            }
        }
        return campos;
    }

    private boolean escapado(String texto, int indice) {
        return indice > 0 && texto.charAt(indice - 1) == '\\';
    }

    private int indiceDoisPontosForaDeAspas(String texto) {
        boolean dentroDeAspas = false;
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (c == '"' && !escapado(texto, i)) {
                dentroDeAspas = !dentroDeAspas;
            } else if (c == ':' && !dentroDeAspas) {
                return i;
            }
        }
        return -1;
    }

    private String limpar(String valor) {
        String texto = valor.trim();
        if (texto.length() >= 2 && texto.startsWith("\"") && texto.endsWith("\"")) {
            texto = texto.substring(1, texto.length() - 1);
        }
        return texto.replace("\\\"", "\"").replace("\\\\", "\\");
    }

    private String escapar(String valor) {
        return valor.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private EntradaRanking construir(Map<String, String> campos) {
        String nome = valor(campos, "nome", "name");
        Integer pontuacao = inteiro(valor(campos, "pontuacao", "score"));
        if (nome == null || pontuacao == null) {
            return null;
        }
        Integer resgatados = inteiro(valor(campos, "passageirosResgatados", "passageirosColetados"));
        Integer tempo = inteiro(valor(campos, "tempoJogo"));

        LocalDateTime dataHora = null;
        String dataTexto = valor(campos, "dataHora");
        if (dataTexto != null && !dataTexto.isEmpty()) {
            try {
                dataHora = LocalDateTime.parse(dataTexto.replace(' ', 'T'));
            } catch (DateTimeParseException ignorada) {
                dataHora = null;
            }
        }

        Dificuldade dificuldade = Dificuldade.MEDIO;
        String dificuldadeTexto = valor(campos, "dificuldade");
        if (dificuldadeTexto != null) {
            try {
                dificuldade = Dificuldade.porNome(dificuldadeTexto);
            } catch (IllegalArgumentException ignorada) {
                dificuldade = Dificuldade.MEDIO;
            }
        }

        return new EntradaRanking(nome, pontuacao, dataHora,
                resgatados == null ? 0 : resgatados, dificuldade, tempo == null ? 0 : tempo);
    }

    private Integer inteiro(String texto) {
        if (texto == null) {
            return null;
        }
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String valor(Map<String, String> campos, String... chaves) {
        for (String chave : chaves) {
            if (campos.containsKey(chave)) {
                return campos.get(chave);
            }
        }
        return null;
    }
}
