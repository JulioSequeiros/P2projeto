import java.util.List;

/** Menu para registar, editar, inativar, reativar e listar clientes. */
public class MenuClientes extends Menu {

    private static final String[] OPCOES = {"Registar cliente", "Editar cliente", "Inativar cliente",
            "Reativar cliente", "Listar clientes"};

    private AlugaMais empresa;
    private Consola consola;
    private Seletor seletor;

    public MenuClientes(AlugaMais empresa, Consola consola) {
        super("Clientes", OPCOES, "Voltar", empresa, consola);
        this.empresa = empresa;
        this.consola = consola;
        this.seletor = new Seletor(consola);
    }

    @Override
    protected void executar(int opcao) throws OperacaoInvalidaException {
        switch (opcao) {
            case 1:
                registar();
                break;
            case 2:
                editar();
                break;
            case 3:
                inativar();
                break;
            case 4:
                reativar();
                break;
            case 5:
                listar();
                break;
        }
    }

    private void registar() throws OperacaoInvalidaException {
        String nome = consola.lerTexto("Nome");
        String nif = lerNif(null);
        String telefone = consola.lerTexto("Telefone");
        String email = lerEmail(null);
        String morada = consola.lerTexto("Morada");
        Cliente cliente = empresa.registarCliente(nome, nif, telefone, email, morada);
        consola.mostrar("Cliente registado: " + cliente);
    }

    private void editar() throws OperacaoInvalidaException {
        Cliente cliente = pedirCliente();
        if (cliente == null) {
            return;
        }
        consola.mostrar("Carregue em Enter para manter o valor atual.");
        String nome = consola.lerTextoOuManter("Nome", cliente.getNome());
        String nif = lerNif(cliente);
        String telefone = consola.lerTextoOuManter("Telefone", cliente.getTelefone());
        String email = lerEmail(cliente.getEmail());
        String morada = consola.lerTextoOuManter("Morada", cliente.getMorada());
        empresa.editarCliente(cliente.getNumero(), nome, nif, telefone, email, morada);
        consola.mostrar("Cliente alterado: " + cliente);
    }

    private void inativar() throws OperacaoInvalidaException {
        Cliente cliente = pedirCliente();
        if (cliente == null) {
            return;
        }
        if (!cliente.estaAtivo()) {
            consola.mostrar("Este cliente já está inativo.");
        } else if (consola.lerSimNao("Inativar " + cliente.getNome() + "?")) {
            empresa.inativarCliente(cliente.getNumero());
            consola.mostrar("Cliente inativado.");
        } else {
            consola.mostrar("Operação cancelada.");
        }
    }

    private void reativar() throws OperacaoInvalidaException {
        Cliente cliente = pedirCliente();
        if (cliente == null) {
            return;
        }
        if (cliente.estaAtivo()) {
            consola.mostrar("Este cliente já está ativo.");
        } else {
            empresa.reativarCliente(cliente.getNumero());
            consola.mostrar("Cliente reativado.");
        }
    }

    private void listar() {
        List<Cliente> clientes = empresa.obterClientes();
        if (clientes.isEmpty()) {
            consola.mostrar("Ainda não há clientes registados.");
        }
        for (Cliente cliente : clientes) {
            consola.mostrar(cliente.toString());
        }
    }

    private Cliente pedirCliente() throws OperacaoInvalidaException {
        return seletor.pedirCliente(empresa.obterClientes(), "Ainda não há clientes registados.");
    }

    // Repete até o NIF ser válido e não ser de outro cliente. Num registo novo, clienteAtual é null.
    private String lerNif(Cliente clienteAtual) {
        while (true) {
            try {
                String nifAtual = null;
                if (clienteAtual != null) {
                    nifAtual = clienteAtual.getNif();
                }
                String nif = lerCampo("NIF", nifAtual);
                Validacao.validarNif(nif);
                empresa.verificarNifLivre(nif, clienteAtual);
                return nif;
            } catch (OperacaoInvalidaException erro) {
                consola.mostrarErro(erro.getMessage());
            }
        }
    }

    // Repete até o email ser válido. Num registo novo, emailAtual é null.
    private String lerEmail(String emailAtual) {
        while (true) {
            try {
                return Validacao.validarEmail(lerCampo("Email", emailAtual));
            } catch (OperacaoInvalidaException erro) {
                consola.mostrarErro(erro.getMessage());
            }
        }
    }

    // Ao editar, Enter mantém o valor atual. Num registo novo, valorAtual é null.
    private String lerCampo(String campo, String valorAtual) {
        if (valorAtual == null) {
            return consola.lerTexto(campo);
        }
        return consola.lerTextoOuManter(campo, valorAtual);
    }
}
