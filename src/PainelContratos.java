import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Separador para criar, terminar e consultar contratos, simular custos e ver as cauções. */
public class PainelContratos extends Painel {

    private static final String CRIAR = "Criar contrato";
    private static final String TERMINAR = "Terminar contrato";
    private static final String VER_DETALHES = "Ver detalhes";
    private static final String SIMULAR = "Simular custo";
    private static final String CAUCOES = "Cauções depositadas";

    private static final String[] COMANDOS = {CRIAR, TERMINAR, VER_DETALHES, SIMULAR, CAUCOES};

    private AlugaMais empresa;
    private Cliente clienteFiltro; // null se não se estiver a ver só os contratos de um cliente

    public PainelContratos(AlugaMais empresa, JanelaPrincipal janela) {
        super(TabelaContratos.COLUNAS, COMANDOS, janela);
        this.empresa = empresa;
    }

    public void mostrarSoDoCliente(Cliente cliente) {
        limparFiltros();
        clienteFiltro = cliente;
    }

    @Override
    public void limparFiltros() {
        super.limparFiltros();
        clienteFiltro = null;
    }

    // Pesquisar com o campo vazio também deixa de mostrar só os contratos de um cliente.
    @Override
    protected void pesquisar() {
        super.pesquisar();
        if (pesquisaVazia()) {
            clienteFiltro = null;
        }
    }

    @Override
    protected void executar(String comando) throws OperacaoInvalidaException {
        switch (comando) {
            case CRIAR:
                criar();
                break;
            case TERMINAR:
                terminar();
                break;
            case VER_DETALHES:
                Contrato contrato = obterContratoEscolhido();
                Dialogo.mostrar(this, "Contrato n.º " + contrato.getNumero(), contrato.toString());
                break;
            case SIMULAR:
                simular();
                break;
            case CAUCOES:
                mostrarCaucoes();
                break;
        }
    }

    // Só mostra clientes ativos e equipamentos disponíveis.
    private void criar() throws OperacaoInvalidaException {
        if (clienteFiltro != null && !clienteFiltro.estaAtivo()) {
            throw new OperacaoInvalidaException("O cliente n.º " + clienteFiltro.obterIdentificacao()
                    + " está inativo.\nCarregue no separador \"" + JanelaPrincipal.CONTRATOS + "\" para escolher outro cliente.");
        }
        List<Cliente> clientes = empresa.obterClientesAtivos();
        List<Equipamento> equipamentos = empresa.obterEquipamentosPorEstado(Equipamento.DISPONIVEL);
        if (clientes.isEmpty()) {
            Dialogo.mostrar(this, CRIAR, "Não há clientes ativos.");
        } else if (equipamentos.isEmpty()) {
            Dialogo.mostrar(this, CRIAR, "Não há equipamentos disponíveis.");
        } else {
            FormularioAluguer formulario = new FormularioAluguer(clientes, equipamentos);
            formulario.escolherCliente(clienteFiltro);
            if (formulario.mostrar(this)
                    && Dialogo.confirmar(this, formulario.obterResumo() + "\n\nCriar o contrato?")) {
                Contrato contrato = formulario.criarContrato(empresa);
                // Para o contrato novo não ficar escondido. Se for do cliente que se estava a ver, continua-se nele.
                if (contrato.getCliente() == clienteFiltro) {
                    mostrarSoDoCliente(clienteFiltro);
                } else {
                    limparFiltros();
                }
            }
        }
    }

    private void terminar() throws OperacaoInvalidaException {
        Contrato contrato = obterContratoEscolhido();
        if (Dialogo.confirmar(this, contrato + "\n\nTerminar este contrato?")) {
            empresa.terminarContrato(contrato.getNumero());
            getJanela().guardarDados(); // antes da mensagem, que fica à espera do OK
            Dialogo.mostrar(this, TERMINAR, "Contrato terminado. O equipamento voltou a ficar disponível."
                    + "\nO contrato continua nos históricos.");
        }
    }

    // Mostra só os custos: não cria contrato nem muda o estado do equipamento.
    private void simular() {
        List<Equipamento> equipamentos = empresa.obterEquipamentos();
        if (equipamentos.isEmpty()) {
            Dialogo.mostrar(this, SIMULAR, "Ainda não há equipamentos registados.");
            return;
        }
        FormularioAluguer formulario = new FormularioAluguer(equipamentos);
        if (formulario.mostrar(this)) {
            Equipamento equipamento = formulario.getEquipamento();
            Dialogo.mostrar(this, SIMULAR, "Equipamento n.º " + equipamento.obterIdentificacao()
                    + "\n\n" + formulario.getCusto());
        }
    }

    private void mostrarCaucoes() {
        Map<String, Double> caucoes = empresa.calcularCaucoesPorTipo();
        String texto = "Só contam os contratos ativos, de todos os clientes.\n";
        if (caucoes.isEmpty()) {
            texto = texto + "\nNenhuma.";
        }
        for (String tipo : caucoes.keySet()) {
            texto = texto + "\n" + tipo + ": " + Formatacao.formatarEuros(caucoes.get(tipo));
        }
        Dialogo.mostrar(this, CAUCOES, texto);
    }

    private Contrato obterContratoEscolhido() throws OperacaoInvalidaException {
        return empresa.procurarContrato(obterNumeroEscolhido());
    }

    // Os contratos terminados veem-se nos históricos.
    @Override
    public void atualizar() {
        String nome = JanelaPrincipal.CONTRATOS;
        if (clienteFiltro != null) {
            nome = JanelaPrincipal.CONTRATOS + " do cliente n.º " + clienteFiltro.obterIdentificacao();
        }
        List<Contrato> contratos = new ArrayList<>();
        for (Contrato contrato : empresa.obterContratosAtivos()) {
            if (clienteFiltro == null || contrato.getCliente() == clienteFiltro) {
                contratos.add(contrato);
            }
        }
        mostrarLinhas(nome, TabelaContratos.criarLinhas(contratos));
    }
}
