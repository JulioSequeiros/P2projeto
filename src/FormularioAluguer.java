import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JTextField;

/** Formulário com os dados de um aluguer. Serve para criar um contrato e para simular um custo. */
public class FormularioAluguer extends Formulario {

    private List<Cliente> clientes; // null numa simulação, que não precisa de cliente
    private Map<String, List<Equipamento>> equipamentosPorSubcategoria = new LinkedHashMap<>();
    private Equipamento equipamento; // o último escolhido, ou null se ainda não houver nenhum nesta subcategoria

    private JComboBox<String> escolhaCliente = new JComboBox<>();
    private JComboBox<String> escolhaSubcategoria = new JComboBox<>();
    private JComboBox<String> escolhaEquipamento = new JComboBox<>();
    private CampoPesquisa pesquisaCliente;
    private CampoPesquisa pesquisaEquipamento;
    private CampoData campoInicio;
    private CampoData campoFim;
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
        criarCampos(equipamentos);
    }

    public FormularioAluguer(List<Cliente> clientes, List<Equipamento> equipamentos) {
        super("Criar contrato");
        this.clientes = clientes;
        List<String> opcoes = new ArrayList<>();
        for (Cliente cliente : clientes) {
            opcoes.add(cliente.obterIdentificacao() + " (NIF " + cliente.getNif() + ")");
        }
        pesquisaCliente = new CampoPesquisa(escolhaCliente, opcoes);
        adicionar("Pesquisar cliente", pesquisaCliente);
        adicionar("Cliente", escolhaCliente);
        criarCampos(equipamentos);
    }

    private void criarCampos(List<Equipamento> lista) {
        separarPorSubcategoria(lista);
        pesquisaEquipamento = new CampoPesquisa(escolhaEquipamento, new ArrayList<>());
        escolhaSubcategoria.addActionListener(this);
        escolhaEquipamento.addActionListener(this);
        adicionar("Subcategoria", escolhaSubcategoria);
        adicionar("Pesquisar equipamento", pesquisaEquipamento);
        adicionar("Equipamento", escolhaEquipamento);
        campoInicio = adicionarData("Data de início (dd/mm/aaaa)");
        campoFim = adicionarData("Data de fim (dd/mm/aaaa)");
        campoKm = adicionarTexto("KM para o transporte");
        campoOperador = new JCheckBox();
        adicionar("Com operador", campoOperador);
        mudarSubcategoria();
    }

    // Só aparecem as subcategorias que têm equipamentos para escolher.
    private void separarPorSubcategoria(List<Equipamento> lista) {
        for (Equipamento novo : lista) {
            String subcategoria = novo.getSubcategoria();
            if (!equipamentosPorSubcategoria.containsKey(subcategoria)) {
                equipamentosPorSubcategoria.put(subcategoria, new ArrayList<>());
                escolhaSubcategoria.addItem(subcategoria);
            }
            equipamentosPorSubcategoria.get(subcategoria).add(novo);
        }
    }

    private List<Equipamento> obterDaSubcategoria() {
        return equipamentosPorSubcategoria.get(escolhaSubcategoria.getSelectedItem());
    }

    private List<String> criarOpcoesEquipamento() {
        List<String> opcoes = new ArrayList<>();
        for (Equipamento opcao : obterDaSubcategoria()) {
            opcoes.add(opcao.obterIdentificacao() + " (" + opcao.getMarca() + " " + opcao.getModelo() + ")");
        }
        return opcoes;
    }

    // Deixa um cliente já escolhido. Se for null ou não estiver na lista, não muda nada.
    public void escolherCliente(Cliente cliente) {
        if (clientes.contains(cliente)) {
            escolhaCliente.setSelectedIndex(clientes.indexOf(cliente)); // ainda sem pesquisa, a posição é a mesma
        }
    }

    // Os botões OK e Cancelar são tratados em Formulario.
    @Override
    public void actionPerformed(ActionEvent evento) {
        if (evento.getSource() == escolhaSubcategoria) {
            mudarSubcategoria();
        } else if (evento.getSource() == escolhaEquipamento) {
            mudarEquipamento();
        } else {
            super.actionPerformed(evento);
        }
    }

    private void mudarSubcategoria() {
        equipamento = null;
        ajustarCampos();
        pesquisaEquipamento.mudarOpcoes(criarOpcoesEquipamento()); // se só houver um, fica logo escolhido
    }

    // Se o equipamento for o mesmo, não mexe nos KM nem no operador, para não apagar o que já se escolheu.
    private void mudarEquipamento() {
        int posicao = pesquisaEquipamento.obterPosicao();
        if (posicao >= 0 && obterDaSubcategoria().get(posicao) != equipamento) {
            equipamento = obterDaSubcategoria().get(posicao);
            ajustarCampos();
        }
    }

    // Os KM e o operador só ficam ativos se houver um equipamento escolhido que os aceite.
    private void ajustarCampos() {
        boolean temTransporte = equipamento != null && equipamento.temTransporte();
        boolean aceitaOperador = equipamento != null && equipamento.aceitaOperador();
        boolean exigeOperador = equipamento != null && equipamento.exigeOperador();
        campoKm.setEnabled(temTransporte);
        if (!temTransporte) {
            campoKm.setText("");
        }
        campoOperador.setEnabled(aceitaOperador && !exigeOperador);
        campoOperador.setSelected(exigeOperador);
        campoOperador.setText("Sim");
        if (exigeOperador) {
            campoOperador.setText("Obrigatório nesta máquina");
        }
    }

    @Override
    protected void guardar() throws OperacaoInvalidaException {
        if (clientes != null && pesquisaCliente.obterPosicao() < 0) {
            throw new OperacaoInvalidaException("Escolha um cliente na lista.");
        }
        if (pesquisaEquipamento.obterPosicao() < 0) {
            throw new OperacaoInvalidaException("Escolha um equipamento na lista.");
        }
        dataInicio = lerData(campoInicio);
        dataFim = lerData(campoFim);
        km = 0;
        if (equipamento.temTransporte()) {
            km = lerNaoNegativo(campoKm);
        }
        comOperador = campoOperador.isSelected();
        custo = new CustoAluguer(equipamento, dataInicio, dataFim, km, comOperador);
    }

    public CustoAluguer getCusto() {
        return custo;
    }

    // Para confirmar antes de criar o contrato. Tal como criarContrato, só serve se o formulário tiver clientes.
    public String obterResumo() {
        return "Cliente: n.º " + obterCliente().obterIdentificacao()
                + "\nEquipamento: n.º " + equipamento.obterIdentificacao()
                + "\nInício: " + Formatacao.formatarData(dataInicio) + " | Fim: " + Formatacao.formatarData(dataFim)
                + "\n" + custo;
    }

    // Fica fora de guardar(), porque antes de criar o contrato pede-se a confirmação.
    public Contrato criarContrato(AlugaMais empresa) throws OperacaoInvalidaException {
        return empresa.criarContrato(obterCliente().getNumero(), equipamento.getNumero(),
                dataInicio, dataFim, km, comOperador);
    }

    // As opções estão pela ordem da lista de clientes.
    private Cliente obterCliente() {
        return clientes.get(pesquisaCliente.obterPosicao());
    }

    public Equipamento getEquipamento() {
        return equipamento;
    }
}
