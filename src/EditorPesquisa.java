import javax.swing.plaf.basic.BasicComboBoxEditor;

/** Diz à caixa de escolha para usar um CampoPesquisa como o sítio onde se escreve. */
public class EditorPesquisa extends BasicComboBoxEditor {

    public EditorPesquisa(CampoPesquisa campo) {
        editor = campo; // atributo herdado
    }
}
