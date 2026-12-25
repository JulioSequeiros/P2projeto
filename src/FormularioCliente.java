import javax.swing.JTextField;

/** Formulário para registar um cliente novo ou editar um que já existe. */
public class FormularioCliente extends Formulario {

    private AlugaMais empresa;
    private Cliente cliente; // null se for um registo novo

    private JTextField nome = adicionarTexto("Nome");
    private JTextField nif = adicionarNif();
    private JTextField telefone = adicionarTexto("Telefone");
    private JTextField email = adicionarTexto("Email");
    private JTextField morada = adicionarTexto("Morada");

    public FormularioCliente(AlugaMais empresa) {
        super("Registar cliente");
        this.empresa = empresa;
    }

    public FormularioCliente(AlugaMais empresa, Cliente cliente) {
        super("Editar cliente n.º " + cliente.getNumero());
        this.empresa = empresa;
        this.cliente = cliente;
        nome.setText(cliente.getNome());
        nif.setText(cliente.getNif());
        telefone.setText(cliente.getTelefone());
        email.setText(cliente.getEmail());
        morada.setText(cliente.getMorada());
    }

    private JTextField adicionarNif() {
        JTextField campo = new CampoNif(this);
        adicionar("NIF", campo);
        return campo;
    }

    @Override
    protected void guardar() throws OperacaoInvalidaException {
        // Nos outros campos, é Validacao.validarTexto que retira os espaços das pontas.
        String nifEscrito = nif.getText().trim();
        if (cliente == null) {
            empresa.registarCliente(nome.getText(), nifEscrito, telefone.getText(), email.getText(), morada.getText());
        } else {
            empresa.editarCliente(cliente.getNumero(), nome.getText(), nifEscrito, telefone.getText(),
                    email.getText(), morada.getText());
        }
    }
}
