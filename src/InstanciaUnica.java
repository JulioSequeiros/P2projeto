import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

/** Só deixa abrir a aplicação uma vez, para uma não apagar o que a outra guardou. Reserva um ficheiro na pasta dos dados. */
public class InstanciaUnica {

    private static final String NOME_FICHEIRO = "aluga-mais.lock";

    // Fica num atributo para o ficheiro continuar reservado enquanto a aplicação estiver aberta.
    private static RandomAccessFile ficheiro;

    // Devolve false se a aplicação já estiver aberta, na consola ou nas janelas, e tiver reservado o ficheiro.
    // Ao fechar a aplicação, o sistema liberta-o, mesmo que ela termine com um erro.
    public static boolean reservar() {
        try {
            ficheiro = new RandomAccessFile(new File(Armazenamento.obterPasta(), NOME_FICHEIRO), "rw");
            return ficheiro.getChannel().tryLock() != null;
        } catch (IOException erro) {
            return true; // sem acesso à pasta também não se guarda nada, por isso não há dados para apagar
        }
    }
}
