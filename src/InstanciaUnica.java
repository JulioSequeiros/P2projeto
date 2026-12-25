import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

/** Não deixa abrir a versão com janelas duas vezes, reservando um ficheiro na pasta temporária. */
public class InstanciaUnica {

    private static final String NOME_FICHEIRO = "aluga-mais.lock";

    // Fica num atributo para o ficheiro continuar reservado enquanto a aplicação estiver aberta.
    private static RandomAccessFile ficheiro;

    // Devolve false se outra janela da aplicação já tiver reservado o ficheiro.
    // Ao fechar a aplicação, o sistema liberta-o, mesmo que ela termine com um erro.
    public static boolean reservar() {
        try {
            ficheiro = new RandomAccessFile(new File(System.getProperty("java.io.tmpdir"), NOME_FICHEIRO), "rw");
            return ficheiro.getChannel().tryLock() != null;
        } catch (IOException erro) {
            return true; // sem acesso à pasta não dá para saber, e é melhor abrir do que não abrir
        }
    }
}
