import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JTextField;

/** Campo dentro de uma CaixaPesquisa. Avisa-a sempre que se escreve ou se carrega nele. */
public class CampoPesquisa extends JTextField {

    private static final int LARGURA = 20; // fixa, para um nome comprido não alargar a janela

    private CaixaPesquisa caixa;

    public CampoPesquisa(CaixaPesquisa caixa) {
        super(LARGURA);
        this.caixa = caixa;
        setBorder(BorderFactory.createEmptyBorder(1, 4, 1, 4)); // a caixa já tem contorno
    }

    // O Java chama este método ao escolher uma opção. Se o texto não couber, fica à vista o início.
    @Override
    public void setText(String texto) {
        super.setText(texto);
        setCaretPosition(0);
    }

    // O Java chama este método sempre que se carrega numa tecla neste campo.
    @Override
    protected void processKeyEvent(KeyEvent evento) {
        boolean escolhida = caixa.obterPosicao() >= 0;
        if (evento.getID() == KeyEvent.KEY_PRESSED && evento.getKeyCode() == KeyEvent.VK_ENTER
                && !escolhida && caixa.getItemCount() == 1) {
            caixa.escolherUnica();
            caixa.hidePopup();
            return; // este Enter só escolhe; não chega ao botão OK
        }
        if (evento.getID() == KeyEvent.KEY_TYPED && escolhida) {
            selectAll(); // escrever por cima de uma escolha começa uma pesquisa nova
        }
        String antes = getText();
        super.processKeyEvent(evento); // primeiro escreve a tecla, para depois se ver como ficou o texto
        // As setas também mudam o texto, mas para a opção escolhida. Isso não é uma pesquisa.
        if (!getText().equals(antes) && !getText().equals(caixa.getSelectedItem())) {
            caixa.pesquisar();
        }
    }

    // O Java chama este método sempre que se usa o rato neste campo.
    @Override
    protected void processMouseEvent(MouseEvent evento) {
        super.processMouseEvent(evento);
        if (evento.getID() == MouseEvent.MOUSE_RELEASED) {
            caixa.showPopup();
        }
    }
}
