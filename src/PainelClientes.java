import java.util.ArrayList;
import java.util.List;

/** Separador para registar, editar, inativar e reativar clientes e ver os seus contratos. */
public class PainelClientes extends Painel {

    private static final String REGISTAR = "Registar";
    private static final String EDITAR = "Editar";
    private static final String MUDAR_SITUACAO = "Inativar / Reativar";
    private static final String HISTORICO = "Histórico";
    private static final String CONTRATOS = "Ver contratos ativos";

    private static final String[] COMANDOS = {REGISTAR, EDITAR, MUDAR_SITUACAO, HISTORICO, CONTRATOS};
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
            case MUDAR_SITUACAO:
                mudarSituacao();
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

    // O mesmo botão inativa um cliente ativo e reativa um inativo.
    private void mudarSituacao() throws OperacaoInvalidaException {
        Cliente cliente = obterClienteEscolhido();
        String nome = "\"" + cliente.getNome() + "\"";
        if (cliente.estaAtivo()) {
            if (Dialogo.confirmar(this, "Inativar cliente " + nome + "?")) {
                empresa.inativarCliente(cliente.getNumero());
            }
        } else if (Dialogo.confirmar(this, "Reativar cliente " + nome + "?")) {
            empresa.reativarCliente(cliente.getNumero());
        }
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
