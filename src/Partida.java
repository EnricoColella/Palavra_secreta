// Classe dedicada ao controle geral da partida. Vai registrar os dados da seção atual

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Scanner;
import java.util.Set;
import java.util.HashSet;
import java.util.List;

public class Partida {

    private Palavra palavra_atual;   // muda ao acertar a palavra
    private Palavra provedor;        // Paises / Comidas / Animais (polimórfico para buscar novas palavras)
    private Dicas dicasRepo;         // repositório de dicas carregado conforme o modo

    private int pontuacao;           // começa em 0 e cresce a cada palavra descoberta
    private int vidas;               // tentativas restantes na palavra atual
    private final int modo_de_jogo;  // 1 paises 2 comidas 3 animais
    private boolean emAndamento;

    // Regras de término
    private static final int MAX_ERROS = 10;          // dispara dicas em 3, 6 e 9
    private static final long LIMITE_MS = 90_000L;   // 90 segundos

    // Controle de tempo e letras erradas
    private long inicioMs;
    private final Set<Character> letrasErradas = new HashSet<>();

    // Construtor
    public Partida(int modo){
        this.palavra_atual = null;
        this.provedor = null;
        this.dicasRepo = null;
        this.pontuacao = 0;
        this.vidas = MAX_ERROS;
        this.emAndamento = true;
        this.modo_de_jogo = modo;
    }

    // Getters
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

    // Modo
    public void mostraModo(){
        String textoModo = switch (getMododeJogo()) {
            case 1 -> "Paises";
            case 2 -> "Comidas";
            case 3 -> "Animais";
            default -> "Desconhecido";
        };
        System.out.println("Modo selecionado: " + textoModo);
    }

    // Subclasse certa para buscar palavras
    private Palavra criarProvedorPorModo() {
        return switch (modo_de_jogo) {
            case 1 -> new Paises();
            case 2 -> new Comidas();
            case 3 -> new Animais();
            default -> throw new IllegalArgumentException("Modo inválido. Use 1, 2 ou 3.");
        };
    }

    // Caminho do arquivo de dicas por modo
    private String caminhoDicasPorModo() {
        return switch (modo_de_jogo) {
            case 1 -> "projetos_java/palavra_secreta/arquivos_do_jogo/paises_dicas.txt";
            case 2 -> "projetos_java/palavra_secreta/arquivos_do_jogo/comidas_dicas.txt";
            case 3 -> "projetos_java/palavra_secreta/arquivos_do_jogo/animais_dicas.txt";
            default -> throw new IllegalArgumentException("Modo inválido. Use 1, 2 ou 3.");
        };
    }

    // Inicia a partida: carrega dicas, sorteia a primeira palavra e entra no loop
    public void iniciarPartida() throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        System.out.println("Pronto para iniciar a partida?");
        System.out.println("Selecione 1 para iniciar");
        System.out.println("Selecione 2 para cancelar");
        int resposta = Integer.parseInt(br.readLine());

        if (resposta == 1) {
            this.provedor = criarProvedorPorModo();
            this.dicasRepo = Dicas.carregar(caminhoDicasPorModo());

            this.palavra_atual = provedor.buscarPalavra();
            anexarDicasDaPalavraAtual();

            this.inicioMs = System.currentTimeMillis();
            this.vidas = MAX_ERROS;
            this.letrasErradas.clear();
            this.emAndamento = true;

            System.out.println("Partida iniciada. tempo máximo 90s e erros por palavra " + MAX_ERROS);
            mostraModo();

            rodarJogo();
        } else {
            encerrarPartida("Partida cancelada pelo jogador.");
        }
    }

    // Loop principal
    public void rodarJogo() {
        try (Scanner input = new Scanner(System.in)) {
            System.out.println("=== Jogo iniciado ===\n");
            System.out.println("Palavra: " + palavra_atual.exibirPalavraParcial());
            System.out.println("Tentativas restantes: " + vidas);

            while (emAndamento) {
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
                    System.out.println("\n################\nAcertou uma letra.\n################\n");
                } else {
                    // não penaliza repetição da mesma letra errada
                    if (!letrasErradas.contains(tentativa)) {
                        letrasErradas.add(tentativa);
                        vidas--;
                        System.out.println("\n################\nErrou tente outra letra!.\n################\n");
                    } else {
                        System.out.println("Você já tentou essa letra errada. Sem penalidade.\n");
                    }
                    
                }

                //Fala os status entre uma tentativa e outra do jogador
                System.out.println("Erros: " + (MAX_ERROS - vidas) + "/" + MAX_ERROS + "  Erradas: " + letrasErradas);
                System.out.println("Tentativas restantes: " + vidas);
                int errosAtuais = letrasErradas.size();
                mostrarDicaSeNecessaria(errosAtuais); // mostra dica em 3, 6 e 9
                System.out.println("Palavra: " + palavra_atual.exibirPalavraParcial());

                palavra_atual.atualizarDescoberta();

                // Acertou a palavra
                if (palavra_atual.isDescoberta()) {
                    pontuacao++;
                    System.out.println("\n######################\nParabéns. Você descobriu: " + palavra_atual.getTexto() + "  Pontuação: " + pontuacao + "\n######################");

                    try {
                        this.palavra_atual = provedor.buscarPalavra();
                        anexarDicasDaPalavraAtual();
                    } catch (IOException e) {
                        encerrarPartida("Erro ao buscar nova palavra. " + e.getMessage());
                        break;
                    }

                    this.vidas = MAX_ERROS;
                    this.letrasErradas.clear();

                    System.out.println("\nNova palavra");
                    System.out.println("Palavra: " + palavra_atual.exibirPalavraParcial());
                    System.out.println("Tentativas restantes: " + vidas);
                    continue;
                }

                // Estourou erros
                if (vidas == 0) {
                    encerrarPartida("Número máximo de erros atingido.");
                    break;
                }
            }
        } catch (Exception e) {
            encerrarPartida("Erro inesperado. " + e.getMessage());
        }
    }

    // Anexa as dicas da palavra atual a partir do repositório já carregado
    private void anexarDicasDaPalavraAtual() {
        if (dicasRepo != null && palavra_atual != null) {
            List<Dica> dicas = dicasRepo.getDicas(palavra_atual.getTexto());
            palavra_atual.anexarDicas(dicas);
        }
    }

    // Mostra a dica de acordo com a contagem de erros únicos
    private void mostrarDicaSeNecessaria(int errosAtuais) {
        if (errosAtuais >= 3 && palavra_atual.getDica1() != null) {
            System.out.println("########### DICA 1: " + palavra_atual.getDica1() + " ###########");
            if (errosAtuais >= 6 && palavra_atual.getDica2() != null) {
                System.out.println("########### DICA 2: " + palavra_atual.getDica2() + " ###########");
                if (errosAtuais >= 9 && palavra_atual.getDica3() != null) {
                    System.out.println("########### DICA 3: " + palavra_atual.getDica3() + " ###########");
                }
            }
        }
    }
}
