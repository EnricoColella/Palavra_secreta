import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        System.out.println("Escolha o modo de jogo");
        System.out.println("1 - Paises");
        System.out.println("2 - Comidas");
        System.out.println("3 - Animais");

        int modo_escolhido = Integer.parseInt(br.readLine());

        Partida partida_atual = new Partida(modo_escolhido);
        
        partida_atual.iniciarPartida();
    }
}