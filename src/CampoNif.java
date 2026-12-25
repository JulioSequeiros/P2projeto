import java.awt.event.KeyEvent;
import javax.swing.JTextField;

/** Campo para o NIF. Avisa enquanto se escreve, se houver algo que não seja um algarismo. */
public class CampoNif extends JTextField {

    private Formulario formulario; // onde aparece o aviso

    public CampoNif(Formulario formulario) {
        this.formulario = formulario;
    }

    // O Java chama este método sempre que se carrega numa tecla neste campo.
    @Override
    protected void processKeyEvent(KeyEvent evento) {
        super.processKeyEvent(evento); // primeiro escreve a tecla, para depois se ver como ficou o texto
        if (!Validacao.soTemAlgarismos(getText().trim())) {
            formulario.mostrarMensagem(Validacao.MENSAGEM_NIF_LETRAS);
        } else if (formulario.getMensagem().equals(Validacao.MENSAGEM_NIF_LETRAS)) {
            formulario.mostrarMensagem(""); // só tira este aviso, e não os erros de outros campos
        }
    }
}
