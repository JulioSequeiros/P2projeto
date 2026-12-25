import java.util.ArrayList;
import java.util.List;

/** Separador para registar, editar, inativar e reativar clientes e ver os seus contratos. */
public class PainelClientes extends Painel {

    private static final String REGISTAR = "Registar";
    private static final String EDITAR = "Editar";
    private static final String INATIVAR = "Inativar";
    private static final String REATIVAR = "Reativar";
    private static final String HISTORICO = "Histórico";
    private static final String CONTRATOS = "Ver contratos ativos";

    private static final String[] COMANDOS = {REGISTAR, EDITAR, INATIVAR, REATIVAR, HISTORICO, CONTRATOS};
    private static final String[] COLUNAS = {"Número", "Nome", "NIF", "Telefone", "Email", "Morada", "Situação"};

    private AlugaMais empresa;

    public PainelClientes(AlugaMais empresa, JanelaPrincipal janela) {
        super(COLUNAS, COMANDOS, janela);
        this.empresa = empresa;
    }

    @Override
    protected void executar(String comando) throws OperacaoInvalidaException {
        switch (comando) {
            case REGISTAR:
                if (new FormularioCliente(empresa).mostrar(this)) {
                    limparFiltros(); // para o cliente novo não ficar escondido
                }
                break;
            case EDITAR:
                new FormularioCliente(empresa, obterClienteEscolhido()).mostrar(this);
                break;
            case INATIVAR:
                inativar();
                break;
            case REATIVAR:
                empresa.reativarCliente(obterNumeroEscolhido());
                break;
            case HISTORICO:
                Cliente cliente = obterClienteEscolhido();
                mostrarHistorico("Histórico do cliente n.º " + cliente.obterIdentificacao(),
                        empresa.obterHistoricoCliente(cliente));
                break;
            case CONTRATOS:
                getJanela().abrirContratosDoCliente(obterClienteEscolhido());
                break;
        }
    }

    private void inativar() throws OperacaoInvalidaException {
        Cliente cliente = obterClienteEscolhido();
        if (cliente.estaAtivo() && !Dialogo.confirmar(this, "Inativar " + cliente.getNome() + "?")) {
            return;
        }
        empresa.inativarCliente(cliente.getNumero()); // dá erro se já estiver inativo
    }

    private Cliente obterClienteEscolhido() throws OperacaoInvalidaException {
        return empresa.procurarCliente(obterNumeroEscolhido());
    }

    @Override
    public void atualizar() {
        List<String[]> linhas = new ArrayList<>();
        for (Cliente cliente : empresa.obterClientes()) {
            linhas.add(new String[]{String.valueOf(cliente.getNumero()), cliente.getNome(), cliente.getNif(),
                    cliente.getTelefone(), cliente.getEmail(), cliente.getMorada(), cliente.obterSituacao()});
        }
        mostrarLinhas(JanelaPrincipal.CLIENTES, linhas);
    }
}
