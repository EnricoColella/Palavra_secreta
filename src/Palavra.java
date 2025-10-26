import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import java.io.IOException;
import java.util.ArrayList;

public class Palavra {
    protected String texto; // A própria palavra
    protected List<Letra> letras; // Lista de letras da palavra
    private boolean descoberta; // Indica se a palavra já foi descoberta ou não

    //Guardar as dicas por palavras
    private Dica dica1;
    private Dica dica2;
    private Dica dica3;

    public void anexarDicas(List<Dica> dicas) {
        // limpa e posiciona por nível (1,2,3)
        this.dica1 = null; this.dica2 = null; this.dica3 = null;
        for (Dica d : dicas) {
            switch (d.getNivel()) {
                case 1 -> this.dica1 = d;
                case 2 -> this.dica2 = d;
                case 3 -> this.dica3 = d;
                default -> { /* ignorar niveis fora de 1..3 */ }
            }
        }
    }

    public Dica getDica1() { 
        return dica1; 
    }
    public Dica getDica2() { 
        return dica2;
    }
    public Dica getDica3() { 
        return dica3; 
    }


    public Palavra(String texto) {
        this.texto = texto.toLowerCase(); // deixa tudo minúsculo para facilitar comparações
        this.letras = new ArrayList<>();
        this.descoberta = false;
        gerarLetras();
    }

    public Palavra() {
        this.letras = new ArrayList<>();
        this.descoberta = false;
    }

    //Getters e setters
    public String getTexto() {
        return texto;
    }
    public List<Letra> getLetras() {
        return letras;
    }
    public boolean isDescoberta() {
        return descoberta;
    }

    // Preenche a lista de letras
    protected void gerarLetras() {
        letras.clear(); // garante que a lista começa vazia
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            letras.add(new Letra(c, i));
        }
    }

    //Mostra o progresso do jogador 
    public String exibirPalavraParcial() {
        StringBuilder sb = new StringBuilder();
        for (Letra l : letras) {
            sb.append(l.toString()).append(" ");
        }
        return sb.toString().trim();
    }

    // Mostra letra ao encontrar
    public boolean revelarLetra(char tentativa) {
        boolean achou = false;
        tentativa = Character.toLowerCase(tentativa);

        for (Letra l : letras) {
            if (l.getCaractere() == tentativa && !l.isDescoberta()) {
                l.setDescoberta(true);
                achou = true;
            }
        }

        atualizarDescoberta();
        return achou;
    }


    public void atualizarDescoberta() {
        for (Letra l : letras) {
            if (!l.isDescoberta()) {
                this.descoberta = false;
                return; // sai cedo se encontrar uma não descoberta
            }
        }
        this.descoberta = true; // todas foram descobertas
    }


    // Metodo para ser sobrescrito nas subclasses e buscar o tipo certo de palavra
    public Palavra buscarPalavra() throws IOException {
        return buscarAleatoriaDoArquivo("data/palavras.txt");
    }

    // Metodo auxiliao ao que sera sobrescrito que procura uma palavra aleatória no arquivo passado como parâmetro
    protected Palavra buscarAleatoriaDoArquivo(String caminhoArquivo) throws IOException {
        List<String> palavras = Files.lines(Paths.get(caminhoArquivo), StandardCharsets.UTF_8)
                .map(String::trim)
                .filter(l -> !l.isEmpty() && !l.startsWith("#"))
                .collect(Collectors.toList());

        if (palavras.isEmpty()) {
            throw new IllegalStateException("Arquivo " + caminhoArquivo + " está vazio ou inválido.");
        }

        int indice = ThreadLocalRandom.current().nextInt(palavras.size());
        return new Palavra(palavras.get(indice));
    }

    @Override
    public String toString() { 
        return exibirPalavraParcial(); 
    }
}
