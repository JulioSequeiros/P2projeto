import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import javax.swing.JTextField;
import javax.swing.MenuSelectionManager;

/** Campo para uma data. Ao carregar nele abre um calendário, mas também se pode escrever. */
public class CampoData extends JTextField {

    private Calendario calendario = new Calendario(this);

    // O Java chama este método sempre que se usa o rato neste campo.
    @Override
    protected void processMouseEvent(MouseEvent evento) {
        super.processMouseEvent(evento);
        if (evento.getID() == MouseEvent.MOUSE_RELEASED) {
            calendario.abrir();
        }
    }

    // Quem começa a escrever já não precisa do calendário, seja o deste campo ou o da outra data.
    @Override
    protected void processKeyEvent(KeyEvent evento) {
        super.processKeyEvent(evento);
        if (evento.getID() == KeyEvent.KEY_TYPED) {
            MenuSelectionManager.defaultManager().clearSelectedPath();
        }
    }
}
