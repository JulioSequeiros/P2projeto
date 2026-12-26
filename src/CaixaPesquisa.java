import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;

/** Caixa de escolha com pesquisa: escreve-se lá dentro e a lista mostra só as opções encontradas. */
public class CaixaPesquisa extends JComboBox<String> {

    private static final int LINHAS_VISIVEIS = 10; // as outras aparecem com a barra de deslocamento
    private static final String TEXTO_DE_EXEMPLO = "123 - Maria do Rosário Silva Conceição (NIF 123456789)";

    private CampoPesquisa campo = new CampoPesquisa(this);
    private List<String> opcoes = new ArrayList<>(); // todas, mesmo as que a pesquisa esconde

    public CaixaPesquisa() {
        setMaximumRowCount(LINHAS_VISIVEIS);
        setPrototypeDisplayValue(TEXTO_DE_EXEMPLO); // a largura não muda com os textos
        setEditor(new EditorPesquisa(campo));
        setEditable(true);
    }

    // Se só houver uma opção, fica logo escolhida.
    public void mudarOpcoes(List<String> opcoes) {
        this.opcoes = opcoes;
        mostrarOpcoes("", null);
        escolherUnica();
    }

    // Posição na lista de todas as opções, ou -1 se não houver nenhuma escolhida.
    public int obterPosicao() {
        return opcoes.indexOf(getSelectedItem());
    }

    public void escolherUnica() {
        if (getItemCount() == 1) {
            setSelectedIndex(0);
        }
    }

    // Escrever parte do texto nunca escolhe: a caixa fica sem escolha até se escolher uma opção da lista.
    public void pesquisar() {
        String texto = campo.getText();
        int cursor = campo.getCaretPosition();
        mostrarOpcoes(texto.trim().toLowerCase(), null);
        campo.setText(texto); // mudar as opções apaga o que estava escrito
        campo.setCaretPosition(cursor);
        hidePopup(); // fecha e volta a abrir, para a lista ficar com a altura certa
        if (getItemCount() > 0) {
            showPopup();
        }
    }

    // O Java chama este método quando a lista vai abrir. Depois de uma escolha, voltam a aparecer todas as opções.
    @Override
    public void firePopupMenuWillBecomeVisible() {
        if (obterPosicao() >= 0 && getItemCount() < opcoes.size()) {
            mostrarOpcoes("", getSelectedItem());
        }
        super.firePopupMenuWillBecomeVisible();
    }

    private void mostrarOpcoes(String pesquisado, Object escolhida) {
        DefaultComboBoxModel<String> encontradas = new DefaultComboBoxModel<>();
        for (String opcao : opcoes) {
            if (opcao.toLowerCase().contains(pesquisado)) {
                encontradas.addElement(opcao);
            }
        }
        encontradas.setSelectedItem(escolhida); // sem isto, o Java escolhe sempre a primeira
        setModel(encontradas);
    }
}
