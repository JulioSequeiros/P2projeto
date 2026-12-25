import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JTextField;

/** Formulário com os dados de um aluguer. Serve para criar um contrato e para simular um custo. */
public class FormularioAluguer extends Formulario {

    private List<Cliente> clientes; // null numa simulação, que não precisa de cliente
    private List<Equipamento> equipamentos;

    private JComboBox<String> escolhaCliente;
    private JComboBox<String> escolhaEquipamento;
    private JTextField campoInicio;
    private JTextField campoFim;
    private JTextField campoKm;
    private JCheckBox campoOperador;

    // Valores lidos dos campos, depois de o utilizador carregar em OK.
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private double km;
    private boolean comOperador;
    private CustoAluguer custo;

    public FormularioAluguer(List<Equipamento> equipamentos) {
        super("Simular custo");
        this.equipamentos = equipamentos;
        criarCampos();
    }

    public FormularioAluguer(List<Cliente> clientes, List<Equipamento> equipamentos) {
        super("Criar contrato");
        this.clientes = clientes;
        this.equipamentos = equipamentos;
        escolhaCliente = new JComboBox<>();
        for (Cliente cliente : clientes) {
            escolhaCliente.addItem(cliente.obterIdentificacao());
        }
        adicionar("Cliente", escolhaCliente);
        criarCampos();
    }

    private void criarCampos() {
        escolhaEquipamento = new JComboBox<>();
        for (Equipamento equipamento : equipamentos) {
            escolhaEquipamento.addItem(equipamento.obterIdentificacao()
                    + " (" + equipamento.getSubcategoria() + ")");
        }
        escolhaEquipamento.addActionListener(this);
        adicionar("Equipamento", escolhaEquipamento);
        campoInicio = adicionarTexto("Data de início (dd/mm/aaaa)");
        campoFim = adicionarTexto("Data de fim (dd/mm/aaaa)");
        campoKm = adicionarTexto("KM para o transporte");
        campoOperador = new JCheckBox();
        adicionar("Com operador", campoOperador);
        ajustarCampos();
    }

    // Deixa um cliente já escolhido. Se for null ou não estiver na lista, não muda nada.
    public void escolherCliente(Cliente cliente) {
        if (clientes.contains(cliente)) {
            escolhaCliente.setSelectedIndex(clientes.indexOf(cliente));
        }
    }

    // Escolher outro equipamento muda os campos. Os botões OK e Cancelar são tratados em Formulario.
    @Override
    public void actionPerformed(ActionEvent evento) {
        if (evento.getSource() == escolhaEquipamento) {
            ajustarCampos();
        } else {
            super.actionPerformed(evento);
        }
    }

    // Os KM e o operador só ficam ativos se o equipamento escolhido os aceitar.
    private void ajustarCampos() {
        Equipamento equipamento = obterEquipamento();
        campoKm.setEnabled(equipamento.temTransporte());
        if (!equipamento.temTransporte()) {
            campoKm.setText("");
        }
        campoOperador.setEnabled(equipamento.aceitaOperador() && !equipamento.exigeOperador());
        campoOperador.setSelected(equipamento.exigeOperador());
        campoOperador.setText("Sim");
        if (equipamento.exigeOperador()) {
            campoOperador.setText("Obrigatório nesta máquina");
        }
    }

    @Override
    protected void guardar() throws OperacaoInvalidaException {
        dataInicio = lerData(campoInicio);
        dataFim = lerData(campoFim);
        km = 0;
        if (obterEquipamento().temTransporte()) {
            km = lerNaoNegativo(campoKm);
        }
        comOperador = campoOperador.isSelected();
        custo = new CustoAluguer(obterEquipamento(), dataInicio, dataFim, km, comOperador);
    }

    public CustoAluguer getCusto() {
        return custo;
    }

    // Para confirmar antes de criar o contrato. Tal como criarContrato, só serve se o formulário tiver clientes.
    public String obterResumo() {
        return "Cliente: n.º " + obterCliente().obterIdentificacao()
                + "\nEquipamento: n.º " + obterEquipamento().obterIdentificacao()
                + "\nInício: " + Formatacao.formatarData(dataInicio) + " | Fim: " + Formatacao.formatarData(dataFim)
                + "\n" + custo;
    }

    // Fica fora de guardar(), porque antes de criar o contrato pede-se a confirmação.
    public Contrato criarContrato(AlugaMais empresa) throws OperacaoInvalidaException {
        return empresa.criarContrato(obterCliente().getNumero(), obterEquipamento().getNumero(),
                dataInicio, dataFim, km, comOperador);
    }

    // A posição na caixa de escolha é a mesma da lista.
    private Cliente obterCliente() {
        return clientes.get(escolhaCliente.getSelectedIndex());
    }

    public Equipamento obterEquipamento() {
        return equipamentos.get(escolhaEquipamento.getSelectedIndex());
    }
}
