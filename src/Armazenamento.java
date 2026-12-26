import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/** Guarda a empresa inteira num ficheiro e volta a lê-la. A consola e as janelas usam o mesmo ficheiro. */
public class Armazenamento {

    private static final File PASTA = new File(System.getProperty("user.home"), "AlugaMais");
    private static final File FICHEIRO = new File(PASTA, "dados.ser");
    private static final File FICHEIRO_NOVO = new File(PASTA, "dados-novo.ser");

    // A pasta dos dados. É criada na primeira vez.
    public static File obterPasta() {
        PASTA.mkdirs();
        return PASTA;
    }

    // Na primeira vez ainda não há ficheiro, e a empresa começa vazia.
    public static AlugaMais carregar() throws OperacaoInvalidaException {
        try {
            recuperarFicheiro();
            if (!FICHEIRO.exists()) {
                return new AlugaMais();
            }
            AlugaMais empresa = ler();
            empresa.continuarNumeracao();
            return empresa;
        } catch (Exception | NoClassDefFoundError erro) { // um ficheiro estragado pode dar vários erros
            throw new OperacaoInvalidaException("Não foi possível ler os dados guardados em:\n" + FICHEIRO
                    + "\nA aplicação não abre, para não os apagar. Para começar do zero, mude o nome do ficheiro.");
        }
    }

    // Escreve primeiro noutro ficheiro: se algo falhar a meio, os dados antigos continuam inteiros.
    public static void guardar(AlugaMais empresa) throws OperacaoInvalidaException {
        try {
            recuperarFicheiro();
            escrever(empresa);
            FICHEIRO.delete();
            mudarNome();
        } catch (IOException erro) {
            throw new OperacaoInvalidaException("Não foi possível guardar os dados em:\n" + FICHEIRO
                    + "\nA última alteração perde-se se fechar a aplicação.");
        }
    }

    // Se guardar parou antes de mudar o nome, só há o ficheiro novo, e é ele que tem os dados.
    private static void recuperarFicheiro() throws IOException {
        if (!FICHEIRO.exists() && FICHEIRO_NOVO.exists()) {
            mudarNome();
        }
    }

    private static void mudarNome() throws IOException {
        if (!FICHEIRO_NOVO.renameTo(FICHEIRO)) {
            throw new IOException();
        }
    }

    // O finally fecha o ficheiro mesmo que haja um erro. Senão, ficava preso até fechar a aplicação.
    private static AlugaMais ler() throws IOException, ClassNotFoundException {
        FileInputStream ficheiro = new FileInputStream(FICHEIRO);
        try {
            return (AlugaMais) new ObjectInputStream(ficheiro).readObject();
        } finally {
            ficheiro.close();
        }
    }

    private static void escrever(AlugaMais empresa) throws IOException {
        obterPasta();
        FileOutputStream ficheiro = new FileOutputStream(FICHEIRO_NOVO);
        try {
            ObjectOutputStream escritor = new ObjectOutputStream(ficheiro);
            escritor.writeObject(empresa);
            escritor.flush(); // escreve o que ainda estiver em memória
        } finally {
            ficheiro.close();
        }
    }
}
