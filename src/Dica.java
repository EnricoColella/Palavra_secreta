public class Dica {
    private final String texto;
    private final int nivel; // 1, 2 ou 3

    public Dica(String texto, int nivel) {
        this.texto = texto;
        this.nivel = nivel;
    }

    public String getTexto() { return texto; }
    public int getNivel() { return nivel; }

    @Override
    public String toString() { return texto; }
}

