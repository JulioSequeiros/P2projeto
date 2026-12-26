import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JTextField;

/** Campo que filtra uma caixa de escolha enquanto se escreve. */
public class CampoPesquisa extends JTextField implements ActionListener {

    private static final int LINHAS_VISIVEIS = 10; // as outras aparecem com a barra de deslocamento
    private static final String TEXTO_DE_EXEMPLO = "123 - Maria do Rosário Silva Conceição (NIF 123456789)";

    private JComboBox<String> caixa;
    private List<String> opcoes; // todas, mesmo as que a pesquisa esconde
    private Object escolhida; // a última escolha, para não se perder se a pesquisa a esconder
    private String pesquisado = "";

    public CampoPesquisa(JComboBox<String> caixa, List<String> opcoes) {
        this.caixa = caixa;
        caixa.setMaximumRowCount(LINHAS_VISIVEIS);
        caixa.setPrototypeDisplayValue(TEXTO_DE_EXEMPLO); // a largura não muda com os textos
        addActionListener(this);
        mudarOpcoes(opcoes);
    }

    public void mudarOpcoes(List<String> opcoes) {
        this.opcoes = opcoes;
        escolhida = null;
        caixa.setSelectedItem(null);
        setText("");
        filtrar();
        escolherUnica();
    }

    // Posição na lista de todas as opções, ou -1 se não houver nenhuma escolhida.
    public int obterPosicao() {
        return opcoes.indexOf(caixa.getSelectedItem());
    }

    // O Java chama este método sempre que se carrega numa tecla neste campo.
    @Override
    protected void processKeyEvent(KeyEvent evento) {
        super.processKeyEvent(evento); // primeiro escreve a tecla, para depois se ver como ficou o texto
        if (!obterTexto().equals(pesquisado)) {
            filtrar();
            abrirLista();
        }
    }

    // Carregar em Enter escolhe a opção que sobrou, se for só uma, e fecha a lista.
    @Override
    public void actionPerformed(ActionEvent evento) {
        escolherUnica();
        caixa.hidePopup();
    }

    private void escolherUnica() {
        if (caixa.getItemCount() == 1) {
            caixa.setSelectedIndex(0);
        }
    }

    private String obterTexto() {
        return getText().trim().toLowerCase();
    }

    // Escrever nunca muda a escolha: se a pesquisa a esconder, a caixa fica vazia até ela voltar a aparecer.
    private void filtrar() {
        pesquisado = obterTexto();
        if (caixa.getSelectedItem() != null) {
            escolhida = caixa.getSelectedItem();
        }
        DefaultComboBoxModel<String> encontradas = new DefaultComboBoxModel<>();
        for (String opcao : opcoes) {
            if (opcao.toLowerCase().contains(pesquisado)) {
                encontradas.addElement(opcao);
            }
        }
        encontradas.setSelectedItem(null); // o Java escolhe sempre a primeira
        if (encontradas.getIndexOf(escolhida) >= 0) {
            encontradas.setSelectedItem(escolhida);
        }
        caixa.setModel(encontradas);
    }

    // Fecha e volta a abrir, para a lista ficar com a altura certa.
    private void abrirLista() {
        caixa.hidePopup();
        if (caixa.getItemCount() > 0) {
            caixa.showPopup();
        }
    }
}
