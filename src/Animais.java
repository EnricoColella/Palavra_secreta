import java.io.IOException;

public class Animais extends Palavra {
    @Override
    public Palavra buscarPalavra() throws IOException {
        return buscarAleatoriaDoArquivo("/home/enrico/Documents/projetos_vscode/projetos_java/palavra_secreta/arquivos_do_jogo/animais.txt");
    }
}
