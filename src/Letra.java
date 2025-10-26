//Classe dedicada a auxiliar o acompanhamento do andamento do jogo 
public class Letra {
    private char caractere;     // A letra que representa
    private int posicao;        // Posição da letra na palavra 
    private boolean descoberta; // true = já foi descoberta  false = ainda não foi descoberta


    public Letra(char caractere, int posicao) {
        this.caractere = caractere;
        this.posicao = posicao;
        this.descoberta = false; // por padrão false
    }

    //Getter e setters
    public char getCaractere() {
        return caractere;
    }
    public int getPosicao() {
        return posicao;
    }
    public boolean isDescoberta() {
        return descoberta;
    }
    public void setCaractere(char caractere) {
        this.caractere = caractere;
    }
    public void setPosicao(int posicao) {
        this.posicao = posicao;
    }
    public void setDescoberta(boolean descoberta) {
        this.descoberta = descoberta;
    }

    @Override
    public String toString() {
        // mostra a letra se já foi descoberta, senão mostra um underline
        return descoberta ? String.valueOf(caractere) : "_";
    }

}

