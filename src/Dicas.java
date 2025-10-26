//Classe dedicada ao controle das dicas para facilitar o uso da classe palavras 
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.*;
import java.io.IOException;

public class Dicas {
    private final Map<String, List<Dica>> dicasPorPalavra;

    private Dicas(Map<String, List<Dica>> mapa) {
        this.dicasPorPalavra = mapa;
    }

    public static Dicas carregar(String caminhoArquivo) throws IOException {
        Map<String, List<Dica>> mapa = new HashMap<>();

        try (Stream<String> linhas = Files.lines(Paths.get(caminhoArquivo), StandardCharsets.UTF_8)) {
            linhas.map(String::trim)
                  .filter(l -> !l.isEmpty() && !l.startsWith("#"))
                  .forEach(l -> {
                      String[] parts = l.split("\\|", -1); 
                      if (parts.length >= 2) {
                          String palavra = parts[0].toLowerCase();
                          List<Dica> lista = new ArrayList<>(3);
                          if (parts.length > 1 && !parts[1].isBlank()) lista.add(new Dica(parts[1], 1));
                          if (parts.length > 2 && !parts[2].isBlank()) lista.add(new Dica(parts[2], 2));
                          if (parts.length > 3 && !parts[3].isBlank()) lista.add(new Dica(parts[3], 3));
                          mapa.put(palavra, lista);
                      }
                  });
        }

        return new Dicas(mapa);
    }

    public List<Dica> getDicas(String palavra) {
        return dicasPorPalavra.getOrDefault(palavra.toLowerCase(), List.of());
    }
}

