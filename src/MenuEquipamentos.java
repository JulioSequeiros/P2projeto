import java.util.List;
import java.util.Map;

/** Menu para registar, editar, listar e enviar/receber equipamentos de manutenção. */
public class MenuEquipamentos extends Menu {

    private static final String[] OPCOES = {"Registar equipamento", "Editar equipamento", "Enviar para manutenção",
            "Receber de manutenção", "Ver disponíveis por categoria", "Listar todos"};
    // A ordem corresponde aos números usados em criarEquipamento.
    private static final String[] SUBCATEGORIAS = {FerramentaManual.SUBCATEGORIA, FerramentaEletrica.SUBCATEGORIA,
            MaquinaLigeira.SUBCATEGORIA, MaquinaPesada.SUBCATEGORIA};
    private static final String[] CAMPOS_COMUNS = {"Descrição", "Marca", "Modelo", "Ano de fabrico",
            "Valor base por dia", "Valor de mercado", "Dados próprios da subcategoria"};
    private static final String[] CAMPOS_LIGEIRA = {"Combustível", "Custo de transporte por KM"};
    private static final String[] CAMPOS_PESADA = {"Combustível", "Custo de transporte por KM",
            "Capacidade de carga", "Necessidade de operador"};

    private AlugaMais empresa;
    private Consola consola;
    private Seletor seletor;

    public MenuEquipamentos(AlugaMais empresa, Consola consola) {
        super("Equipamentos", OPCOES, "Voltar", empresa, consola);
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
                enviarParaManutencao();
                break;
            case 4:
                receberDeManutencao();
                break;
            case 5:
                mostrarDisponiveis();
                break;
            case 6:
                listar();
                break;
        }
    }

    // ----- Registar -----

    private void registar() throws OperacaoInvalidaException {
        int subcategoria = consola.escolherOpcao("Subcategoria", SUBCATEGORIAS, "Cancelar");
        if (subcategoria == 0) {
            return;
        }
        Equipamento equipamento = criarEquipamento(subcategoria);
        empresa.registarEquipamento(equipamento);
        consola.mostrar("Equipamento registado: " + equipamento);
    }

    private Equipamento criarEquipamento(int subcategoria) throws OperacaoInvalidaException {
        String descricao = consola.lerTexto("Descrição");
        String marca = consola.lerTexto("Marca");
        String modelo = consola.lerTexto("Modelo");
        int ano = lerAnoFabrico();
        double valorBaseDia = lerValorBaseDia();
        double valorMercado = lerValorMercado();

        if (subcategoria == 1) {
            return new FerramentaManual(descricao, marca, modelo, ano, valorBaseDia, valorMercado);
        }
        if (subcategoria == 2) {
            return new FerramentaEletrica(descricao, marca, modelo, ano, valorBaseDia, valorMercado, lerPotencia());
        }

        String combustivel = lerCombustivel();
        double custoTransporteKm = lerCustoTransporteKm();
        if (subcategoria == 3) {
            return new MaquinaLigeira(descricao, marca, modelo, ano, valorBaseDia, valorMercado,
                    combustivel, custoTransporteKm);
        }
        return new MaquinaPesada(descricao, marca, modelo, ano, valorBaseDia, valorMercado,
                combustivel, custoTransporteKm, lerCapacidadeCarga(), lerNecessitaOperador());
    }

    // ----- Editar: um campo de cada vez, até escolher "Voltar" -----

    private void editar() throws OperacaoInvalidaException {
        Equipamento equipamento = seletor.pedirEquipamento(empresa.obterEquipamentos(),
                "Ainda não há equipamentos registados.");
        if (equipamento == null) {
            return;
        }
        int campo;
        do {
            consola.mostrar("");
            consola.mostrar("Dados atuais: " + equipamento);
            campo = consola.escolherOpcao("Campo a editar", CAMPOS_COMUNS, "Voltar");
            editarCampo(equipamento, campo);
            Armazenamento.guardar(empresa); // aqui cada campo é uma operação
        } while (campo != 0);
    }

    private void editarCampo(Equipamento equipamento, int campo) throws OperacaoInvalidaException {
        switch (campo) {
            case 1:
                equipamento.setDescricao(consola.lerTexto("Descrição"));
                break;
            case 2:
                equipamento.setMarca(consola.lerTexto("Marca"));
                break;
            case 3:
                equipamento.setModelo(consola.lerTexto("Modelo"));
                break;
            case 4:
                equipamento.setAnoFabrico(lerAnoFabrico());
                break;
            case 5:
                equipamento.setValorBaseDia(lerValorBaseDia());
                break;
            case 6:
                equipamento.setValorMercado(lerValorMercado());
                break;
            case 7:
                editarDadosProprios(equipamento);
                break;
        }
    }

    // Só aqui é preciso saber a subcategoria, porque cada uma tem campos diferentes.
    private void editarDadosProprios(Equipamento equipamento) throws OperacaoInvalidaException {
        if (equipamento instanceof FerramentaEletrica) {
            ((FerramentaEletrica) equipamento).setPotencia(lerPotencia());
        } else if (equipamento instanceof MaquinaLigeira) {
            int campo = consola.escolherOpcao("Dados próprios", CAMPOS_LIGEIRA, "Voltar");
            editarCampoMaquina((MaquinaLigeira) equipamento, campo);
        } else if (equipamento instanceof MaquinaPesada) {
            editarMaquinaPesada((MaquinaPesada) equipamento);
        } else {
            consola.mostrar("As ferramentas manuais não têm dados próprios.");
        }
    }

    private void editarMaquinaPesada(MaquinaPesada maquina) throws OperacaoInvalidaException {
        int campo = consola.escolherOpcao("Dados próprios", CAMPOS_PESADA, "Voltar");
        if (campo == 3) {
            maquina.setCapacidadeCarga(lerCapacidadeCarga());
        } else if (campo == 4) {
            maquina.setNecessitaOperador(lerNecessitaOperador());
        } else {
            editarCampoMaquina(maquina, campo);
        }
    }

    // Campos comuns às máquinas ligeiras e pesadas.
    private void editarCampoMaquina(MaquinaConstrucao maquina, int campo) throws OperacaoInvalidaException {
        if (campo == 1) {
            maquina.setCombustivel(lerCombustivel());
        } else if (campo == 2) {
            maquina.setCustoTransporteKm(lerCustoTransporteKm());
        }
    }

    // ----- Manutenção -----

    private void enviarParaManutencao() throws OperacaoInvalidaException {
        Equipamento equipamento = seletor.pedirEquipamento(empresa.obterEquipamentosPorEstado(Equipamento.DISPONIVEL),
                "Não há equipamentos disponíveis para enviar.");
        if (equipamento != null) {
            equipamento.enviarParaManutencao();
            consola.mostrar("Equipamento enviado para manutenção.");
        }
    }

    private void receberDeManutencao() throws OperacaoInvalidaException {
        Equipamento equipamento = seletor.pedirEquipamento(empresa.obterEquipamentosPorEstado(Equipamento.EM_MANUTENCAO),
                "Não há equipamentos em manutenção.");
        if (equipamento != null) {
            equipamento.receberDeManutencao();
            consola.mostrar("Equipamento recebido de manutenção. Já está disponível.");
        }
    }

    // ----- Listagens -----

    private void mostrarDisponiveis() {
        Map<String, List<Equipamento>> disponiveis = empresa.obterDisponiveisPorCategoria();
        if (disponiveis.isEmpty()) {
            consola.mostrar("Não há equipamentos disponíveis.");
        }
        for (String categoria : disponiveis.keySet()) {
            consola.mostrar("--- " + categoria + " ---");
            mostrarLista(disponiveis.get(categoria));
        }
    }

    private void listar() {
        List<Equipamento> equipamentos = empresa.obterEquipamentos();
        if (equipamentos.isEmpty()) {
            consola.mostrar("Ainda não há equipamentos registados.");
        }
        mostrarLista(equipamentos);
    }

    private void mostrarLista(List<Equipamento> equipamentos) {
        for (Equipamento equipamento : equipamentos) {
            consola.mostrar(equipamento.toString());
        }
    }

    // ----- Leitura de cada campo, usada ao registar e ao editar -----

    private int lerAnoFabrico() {
        while (true) {
            try {
                return Validacao.validarAnoFabrico(consola.lerInteiro("Ano de fabrico"));
            } catch (OperacaoInvalidaException erro) {
                consola.mostrarErro(erro.getMessage());
            }
        }
    }

    private double lerValorBaseDia() {
        return consola.lerPositivo("Valor base por dia (€)");
    }

    private double lerValorMercado() {
        return consola.lerPositivo("Valor de mercado (€)");
    }

    private int lerPotencia() {
        return consola.lerInteiroPositivo("Potência (W)");
    }

    private String lerCombustivel() {
        return consola.lerTexto("Combustível");
    }

    private double lerCustoTransporteKm() {
        return consola.lerNaoNegativo("Custo de transporte por KM (€)");
    }

    private double lerCapacidadeCarga() {
        return consola.lerNaoNegativo("Capacidade de carga (kg)");
    }

    private boolean lerNecessitaOperador() {
        return consola.lerSimNao("Necessita de operador?");
    }
}
