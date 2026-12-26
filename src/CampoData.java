import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Campo para uma data, que se pode escrever ou escolher num calendário. */
public class CampoData extends JPanel implements ActionListener {

    private static final int ESPACO = 6;

    private JTextField texto = new JTextField();
    private Calendario calendario = new Calendario(texto);

    public CampoData() {
        super(new BorderLayout(ESPACO, 0));
        Botao botao = new Botao("Calendário");
        botao.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10)); // mais baixo, para caber na linha
        botao.addActionListener(this);
        add(texto, BorderLayout.CENTER);
        add(botao, BorderLayout.EAST);
    }

    public String getTexto() {
        return texto.getText();
    }

    @Override
    public void actionPerformed(ActionEvent evento) {
        calendario.abrir();
    }
}
