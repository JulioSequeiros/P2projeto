import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** Menu para criar, terminar e consultar contratos, simular custos e ver as cauções. */
public class MenuContratos extends Menu {

    private static final String[] OPCOES = {"Criar contrato", "Terminar contrato", "Ver contratos ativos",
            "Simular custo", "Histórico de um cliente", "Histórico de um equipamento", "Cauções depositadas"};

    private AlugaMais empresa;
    private Consola consola;
    private Seletor seletor;

    public MenuContratos(AlugaMais empresa, Consola consola) {
        super("Contratos", OPCOES, "Voltar", consola);
        this.empresa = empresa;
        this.consola = consola;
        this.seletor = new Seletor(consola);
    }

    @Override
    protected void executar(int opcao) throws OperacaoInvalidaException {
        switch (opcao) {
            case 1:
                criar();
                break;
            case 2:
                terminar();
                break;
            case 3:
                mostrarAtivos();
                break;
            case 4:
                simular();
                break;
            case 5:
                mostrarHistoricoCliente();
                break;
            case 6:
                mostrarHistoricoEquipamento();
                break;
            case 7:
                mostrarCaucoes();
                break;
        }
    }

    private void criar() throws OperacaoInvalidaException {
        Cliente cliente = seletor.pedirCliente(empresa.obterClientesAtivos(), "Não há clientes ativos.");
        if (cliente == null) {
            return;
        }
        Equipamento equipamento = seletor.pedirEquipamento(
                empresa.obterEquipamentosPorEstado(Equipamento.DISPONIVEL), "Não há equipamentos disponíveis.");
        if (equipamento == null) {
            return;
        }
        LocalDate dataInicio = consola.lerData("Data de início");
        LocalDate dataFim = lerDataFim(dataInicio);
        double km = lerKm(equipamento);
        boolean comOperador = lerOperador(equipamento);

        consola.mostrar(new CustoAluguer(equipamento, dataInicio, dataFim, km, comOperador).toString());
        if (consola.lerSimNao("Criar o contrato?")) {
            Contrato contrato = empresa.criarContrato(cliente.getNumero(), equipamento.getNumero(),
                    dataInicio, dataFim, km, comOperador);
            consola.mostrar("Contrato criado.");
            consola.mostrar(contrato.toString());
        } else {
            consola.mostrar("Operação cancelada.");
        }
    }

    private void terminar() throws OperacaoInvalidaException {
        Contrato contrato = seletor.pedirContrato(empresa.obterContratosAtivos(), "Não há contratos ativos.");
        if (contrato == null) {
            return;
        }
        consola.mostrar(contrato.obterResumo());
        if (consola.lerSimNao("Terminar este contrato?")) {
            empresa.terminarContrato(contrato.getNumero());
            consola.mostrar("Contrato terminado. O equipamento voltou a ficar disponível.");
        } else {
            consola.mostrar("Operação cancelada.");
        }
    }

    private void mostrarAtivos() {
        List<Contrato> ativos = empresa.obterContratosAtivos();
        if (ativos.isEmpty()) {
            consola.mostrar("Não há contratos ativos.");
        }
        for (Contrato contrato : ativos) {
            consola.mostrar(contrato.toString());
            consola.mostrar("");
        }
    }

    // ----- Consultas -----

    // Mostra só os custos: não cria contrato nem muda o estado do equipamento.
    private void simular() throws OperacaoInvalidaException {
        Equipamento equipamento = seletor.pedirEquipamento(empresa.obterEquipamentos(),
                "Ainda não há equipamentos registados.");
        if (equipamento == null) {
            return;
        }
        LocalDate dataInicio = consola.lerData("Data de início");
        LocalDate dataFim = lerDataFim(dataInicio);
        double km = lerKm(equipamento);
        boolean comOperador = lerOperador(equipamento);
        consola.mostrar("Simulação para o equipamento n.º " + equipamento.getNumero()
                + " - " + equipamento.getDescricao() + ":");
        consola.mostrar(new CustoAluguer(equipamento, dataInicio, dataFim, km, comOperador).toString());
    }

    private void mostrarHistoricoCliente() throws OperacaoInvalidaException {
        Cliente cliente = seletor.pedirCliente(empresa.obterClientes(), "Ainda não há clientes registados.");
        if (cliente != null) {
            consola.mostrar("Histórico do cliente n.º " + cliente.getNumero() + " - " + cliente.getNome() + ":");
            mostrarHistorico(empresa.obterHistoricoCliente(cliente));
        }
    }

    private void mostrarHistoricoEquipamento() throws OperacaoInvalidaException {
        Equipamento equipamento = seletor.pedirEquipamento(empresa.obterEquipamentos(),
                "Ainda não há equipamentos registados.");
        if (equipamento != null) {
            consola.mostrar("Histórico do equipamento n.º " + equipamento.getNumero()
                    + " - " + equipamento.getDescricao() + ":");
            mostrarHistorico(empresa.obterHistoricoEquipamento(equipamento));
        }
    }

    private void mostrarHistorico(List<Contrato> historico) {
        if (historico.isEmpty()) {
            consola.mostrar("Sem alugueres até agora.");
        }
        for (Contrato contrato : historico) {
            consola.mostrar(contrato.obterResumo());
        }
    }

    private void mostrarCaucoes() {
        Map<String, Double> caucoes = empresa.calcularCaucoesPorTipo();
        consola.mostrar("Cauções depositadas (só contratos ativos):");
        if (caucoes.isEmpty()) {
            consola.mostrar("Nenhuma.");
        }
        for (String tipo : caucoes.keySet()) {
            consola.mostrar(tipo + ": " + Formatacao.formatarEuros(caucoes.get(tipo)));
        }
    }

    // ----- Leitura dos dados do aluguer -----

    private LocalDate lerDataFim(LocalDate dataInicio) {
        while (true) {
            try {
                LocalDate dataFim = consola.lerData("Data de fim");
                CustoAluguer.calcularDias(dataInicio, dataFim); // dá erro se for anterior ao início
                return dataFim;
            } catch (OperacaoInvalidaException erro) {
                consola.mostrarErro(erro.getMessage());
            }
        }
    }

    // Só pergunta os KM se o equipamento tiver transporte.
    private double lerKm(Equipamento equipamento) {
        if (equipamento.temTransporte()) {
            return consola.lerNaoNegativo("KM para o transporte");
        }
        return 0;
    }

    // Só pergunta quando o cliente pode escolher.
    private boolean lerOperador(Equipamento equipamento) {
        if (equipamento.exigeOperador()) {
            consola.mostrar("Esta máquina necessita de operador. O custo dele fica incluído.");
            return true;
        }
        if (equipamento.aceitaOperador()) {
            return consola.lerSimNao("Com operador?");
        }
        return false;
    }
}
