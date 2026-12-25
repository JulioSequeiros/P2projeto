import javax.swing.UIManager;

/** Ponto de partida da versão com janelas. A versão da consola começa em Main. */
public class MainGrafico {

    private static final int TAMANHO_LETRA = 13;
    private static final String[] COMPONENTES = {"Button", "CheckBox", "ComboBox", "Label", "Table",
            "TableHeader", "TextField"};

    public static void main(String[] args) {
        prepararAspeto();
        if (!InstanciaUnica.reservar()) {
            Dialogo.mostrar(null, "Aluga Mais", "A Aluga Mais já está aberta.");
            return;
        }
        JanelaPrincipal janela = new JanelaPrincipal(new AlugaMais());
        janela.setVisible(true);
    }

    private static void prepararAspeto() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception erro) {
            // Não impede o programa de funcionar: fica com o aspeto normal do Java.
        }
        for (String componente : COMPONENTES) {
            UIManager.put(componente + ".font", Estilo.criarLetra(TAMANHO_LETRA));
        }
        UIManager.put("OptionPane.messageFont", Estilo.criarLetra(TAMANHO_LETRA));
        // O Java não tem estes botões em português.
        UIManager.put("OptionPane.yesButtonText", "Sim");
        UIManager.put("OptionPane.noButtonText", "Não");
        UIManager.put("OptionPane.okButtonText", "OK");
        UIManager.put("OptionPane.cancelButtonText", "Cancelar");
    }
}
