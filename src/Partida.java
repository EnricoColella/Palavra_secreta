// Classe dedicada ao controle geral da partida. Vai registrar os dados da seção atual

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Scanner;
import java.util.Set;
import java.util.HashSet;

public class Partida {
    
    private Palavra palavra_atual;   // muda ao acertar a palavra
    private Palavra provedor;        // Paises / Comidas / Animais (polimórfico)
    private int pontuacao;           // começa em 0 e vai crescendo
    private int vidas;               // começa em 10; ao acertar a palavra, reinicia
    private final int modo_de_jogo;  // 1 = paises / 2 = comidas / 3 = animais
    private boolean emAndamento;

    // Regras de término
    private static final int MAX_ERROS = 10;
    private static final long LIMITE_MS = 90_000L; // 60 segundos

    // Controle de tempo e letras erradas
    private long inicioMs;
    private final Set<Character> letrasErradas = new HashSet<>();

    // Construtor
    public Partida(int modo){
        this.palavra_atual = null;
        this.provedor = null;
        this.pontuacao = 0;
        this.vidas = MAX_ERROS;
        this.emAndamento = true;
        this.modo_de_jogo = modo;
    }

    // Getters e Setters
    public Palavra getPalavraAtual(){
        return this.palavra_atual; 
    }
    public int getPontuacao(){ 
        return this.pontuacao; 
    }
    public int getVidas(){ 
        return this.vidas; 
    }
    public int getMododeJogo(){ 
        return this.modo_de_jogo; 
    }
    public void setPalavraAtual(Palavra nova_palavra){ 
        this.palavra_atual = nova_palavra; 
    }
    public void setVidas(int nova_vida){ 
        this.vidas = nova_vida; 
    }

    // Encerra a partida sempre mostrando palavra e pontuação
    private void encerrarPartida(String motivo) {
        emAndamento = false;
        System.out.println("\n=== Fim da partida ===");
        if (motivo != null && !motivo.isBlank()) {
            System.out.println("Motivo: " + motivo);
        }
        if (palavra_atual != null) {
            System.out.println("A palavra era: " + palavra_atual.getTexto());
        }
        System.out.println("Pontuação final: " + pontuacao);
    }

    // Metodo para printar o modo
    public void mostraModo(){
        String textoModo = switch (getMododeJogo()) {
            case 1 -> "Paises";
            case 2 -> "Comidas";
            case 3 -> "Animais";
            default -> "Desconhecido";
        };
        System.out.println("Modo selecionado: " + textoModo);
    }

    // Escolhe a subclasse certa pelo modo
    private Palavra criarProvedorPorModo() {
        return switch (modo_de_jogo) {
            case 1 -> new Paises();
            case 2 -> new Comidas();
            case 3 -> new Animais();
            default -> throw new IllegalArgumentException("Modo inválido! Use 1, 2 ou 3.");
        };
    }

    // Inicia a partida e define a primeira palavra
    public void iniciarPartida() throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        System.out.println("Pronto para iniciar a partida?");
        System.out.println("Selecione 1 para iniciar");
        System.out.println("Selecione 2 para cancelar");
        int resposta = Integer.parseInt(br.readLine());

        if (resposta == 1) {
            this.provedor = criarProvedorPorModo();
            this.palavra_atual = provedor.buscarPalavra();

            this.inicioMs = System.currentTimeMillis(); // inicia cronômetro
            this.vidas = MAX_ERROS;
            this.letrasErradas.clear();
            this.emAndamento = true;

            System.out.println("Partida iniciada! tempo máximo 60s | erros por palavra " + MAX_ERROS);
            mostraModo();
            System.out.println("Palavra: " + palavra_atual.exibirPalavraParcial());

            rodarJogo();
        } else {
            encerrarPartida("Partida cancelada pelo jogador.");
        }
    }

    // Loop principal
    public void rodarJogo() {
        try (Scanner input = new Scanner(System.in)) {
            System.out.println("=== Jogo iniciado! ===");
            System.out.println("Palavra: " + palavra_atual.exibirPalavraParcial());
            System.out.println("Tentativas restantes: " + vidas);

            while (emAndamento) {
                // Verifica tempo
                long decorrido = System.currentTimeMillis() - inicioMs;
                long restante = Math.max(0, LIMITE_MS - decorrido);
                if (restante == 0) {
                    encerrarPartida("Tempo esgotado.");
                    break;
                }

                System.out.print("\nDigite uma letra ou ! para sair [" + (restante/1000) + "s]: ");
                String token = input.next();
                if (token.equals("!")) {
                    encerrarPartida("Encerrado pelo jogador.");
                    break;
                }

                char tentativa = Character.toLowerCase(token.charAt(0));
                if (!Character.isLetter(tentativa)) {
                    System.out.println("Digite apenas letras.");
                    continue;
                }

                boolean acertou = palavra_atual.revelarLetra(tentativa);

                if (acertou) {
                    System.out.println("Acertou!");
                } else {
                    // não penaliza repetição da mesma letra errada
                    if (!letrasErradas.contains(tentativa)) {
                        letrasErradas.add(tentativa);
                        vidas--;
                    } else {
                        System.out.println("Você já tentou essa letra errada. Sem penalidade.");
                    }
                    System.out.println("Erros: " + (MAX_ERROS - vidas) + "/" + MAX_ERROS + "  Erradas: " + letrasErradas);
                    System.out.println("Tentativas restantes: " + vidas);
                }

                System.out.println("Palavra: " + palavra_atual.exibirPalavraParcial());

                // Atualiza estado da palavra
                palavra_atual.atualizarDescoberta();

                // Venceu a palavra → +1 ponto, nova palavra, erros zerados
                if (palavra_atual.isDescoberta()) {
                    pontuacao++;
                    System.out.println("\nParabéns! Você descobriu: " + palavra_atual.getTexto() + "  | Pontuação: " + pontuacao);

                    try {
                        this.palavra_atual = provedor.buscarPalavra();
                    } catch (IOException e) {
                        encerrarPartida("Erro ao buscar nova palavra: " + e.getMessage());
                        break;
                    }

                    this.vidas = MAX_ERROS;
                    this.letrasErradas.clear();

                    System.out.println("\nNova palavra!");
                    System.out.println("Palavra: " + palavra_atual.exibirPalavraParcial());
                    System.out.println("Tentativas restantes: " + vidas);
                    continue;
                }

                // Estourou erros na palavra atual
                if (vidas == 0) {
                    encerrarPartida("Número máximo de erros atingido.");
                    break;
                }
            }
        } catch (Exception e) {
            encerrarPartida("Erro inesperado: " + e.getMessage());
        }
    }
}
