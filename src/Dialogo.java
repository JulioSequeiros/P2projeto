import java.awt.Component;
import java.awt.Dialog;
import java.awt.FileDialog;
import java.io.File;
import javax.swing.JOptionPane;

/** Mostra mensagens e perguntas em janelas pequenas e pergunta onde guardar os ficheiros CSV. */
public class Dialogo {

    private static final String EXTENSAO = ".csv";

    // O conteúdo pode ser um texto ou um componente, como uma tabela.
    public static void mostrar(Component pai, String titulo, Object conteudo) {
        JOptionPane.showMessageDialog(pai, conteudo, titulo, JOptionPane.PLAIN_MESSAGE);
    }

    public static void mostrarErro(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirmar(Component pai, String pergunta) {
        int resposta = JOptionPane.showConfirmDialog(pai, pergunta, "Confirmar", JOptionPane.YES_NO_OPTION);
        return resposta == JOptionPane.YES_OPTION;
    }

    // Devolve a opção escolhida, ou null se o utilizador cancelar.
    public static String escolher(Component pai, String titulo, String pergunta, String[] opcoes) {
        return (String) JOptionPane.showInputDialog(pai, pergunta, titulo, JOptionPane.PLAIN_MESSAGE,
                null, opcoes, opcoes[0]);
    }

    // Abre a janela do Windows para guardar um ficheiro CSV. Devolve o caminho, ou null se o utilizador cancelar.
    public static String escolherFicheiroCsv(Dialog pai, String titulo, String nome) {
        FileDialog escolha = new FileDialog(pai, titulo, FileDialog.SAVE);
        escolha.setFile(nome);
        escolha.setVisible(true);
        if (escolha.getFile() == null) {
            return null;
        }
        String caminho = escolha.getDirectory() + escolha.getFile();
        if (caminho.toLowerCase().endsWith(EXTENSAO)) {
            return caminho; // se o ficheiro já existia, o Windows perguntou se era para substituir
        }
        caminho = caminho + EXTENSAO;
        if (new File(caminho).exists() && !confirmar(pai, "O ficheiro já existe:\n" + caminho + "\n\nSubstituir?")) {
            return null;
        }
        return caminho;
    }
}
