import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/** Separador para registar, editar e consultar equipamentos e tratar da manutenção. */
public class PainelEquipamentos extends Painel {

    private static final String REGISTAR = "Registar";
    private static final String EDITAR = "Editar";
    private static final String VER_DETALHES = "Ver detalhes";
    private static final String ENVIAR = "Enviar para manutenção";
    private static final String RECEBER = "Receber de manutenção";
    private static final String DISPONIVEIS = "Disponíveis por categoria";
    private static final String HISTORICO = "Histórico";

    private static final String[] COMANDOS = {REGISTAR, EDITAR, VER_DETALHES, ENVIAR, RECEBER, DISPONIVEIS,
            HISTORICO};
    private static final String[] COLUNAS = {"Número", "Subcategoria", "Descrição", "Marca", "Modelo", "Ano",
            "Estado", "Valor por dia", "Valor de mercado", "Caução"};
    private static final String[] SUBCATEGORIAS = {FerramentaManual.SUBCATEGORIA, FerramentaEletrica.SUBCATEGORIA,
            MaquinaLigeira.SUBCATEGORIA, MaquinaPesada.SUBCATEGORIA};

    private static final String TODAS = "Todas as subcategorias";

    private AlugaMais empresa;
    private JComboBox<String> escolhaSubcategoria = new JComboBox<>();

    public PainelEquipamentos(AlugaMais empresa, JanelaPrincipal janela) {
        super(COLUNAS, COMANDOS, janela);
        this.empresa = empresa;
        escolhaSubcategoria.addItem(TODAS);
        for (String subcategoria : SUBCATEGORIAS) {
            escolhaSubcategoria.addItem(subcategoria);
        }
        escolhaSubcategoria.setActionCommand(PESQUISAR); // escolher uma subcategoria atualiza logo a tabela
        escolhaSubcategoria.addActionListener(this);
        adicionarFiltro(escolhaSubcategoria);
    }

    @Override
    protected void executar(String comando) throws OperacaoInvalidaException {
        switch (comando) {
            case REGISTAR:
                registar();
                break;
            case EDITAR:
                new FormularioEquipamento(obterEquipamentoEscolhido()).mostrar(this);
                break;
            case VER_DETALHES:
                mostrarDetalhes();
                break;
            case ENVIAR:
                obterEquipamentoEscolhido().enviarParaManutencao();
                break;
            case RECEBER:
                obterEquipamentoEscolhido().receberDeManutencao();
                break;
            case DISPONIVEIS:
                mostrarDisponiveis();
                break;
            case HISTORICO:
                Equipamento equipamento = obterEquipamentoEscolhido();
                mostrarHistorico("Histórico do equipamento n.º " + equipamento.obterIdentificacao(),
                        empresa.obterHistoricoEquipamento(equipamento));
                break;
        }
    }

    // A subcategoria é escolhida primeiro, porque cada uma tem campos diferentes.
    private void registar() {
        String subcategoria = Dialogo.escolher(this, "Registar equipamento", "Subcategoria:", SUBCATEGORIAS);
        if (subcategoria != null && new FormularioEquipamento(empresa, subcategoria).mostrar(this)) {
            limparFiltros(); // para o equipamento novo não ficar escondido
        }
    }

    // Usa o mesmo texto da consola, com um dado por linha. Inclui os dados próprios, que não estão na tabela.
    private void mostrarDetalhes() throws OperacaoInvalidaException {
        Equipamento equipamento = obterEquipamentoEscolhido();
        Dialogo.mostrar(this, "Equipamento n.º " + equipamento.getNumero(), equipamento.toString().replace(" | ", "\n"));
    }

    // Uma tabela por categoria.
    private void mostrarDisponiveis() {
        Map<String, List<Equipamento>> disponiveis = empresa.obterDisponiveisPorCategoria();
        if (disponiveis.isEmpty()) {
            Dialogo.mostrar(this, "Equipamentos disponíveis", "Não há equipamentos disponíveis.");
            return;
        }
        JPanel categorias = new JPanel(new GridLayout(0, 1));
        for (String categoria : disponiveis.keySet()) {
            Tabela tabela = new Tabela(COLUNAS);
            tabela.mostrarLinhas(criarLinhas(disponiveis.get(categoria)));
            JScrollPane caixa = criarCaixa(tabela);
            caixa.setBorder(BorderFactory.createTitledBorder(categoria));
            categorias.add(caixa);
        }
        Dialogo.mostrar(this, "Equipamentos disponíveis", categorias);
    }

    private Equipamento obterEquipamentoEscolhido() throws OperacaoInvalidaException {
        return empresa.procurarEquipamento(obterNumeroEscolhido());
    }

    @Override
    public void limparFiltros() {
        super.limparFiltros();
        escolhaSubcategoria.setSelectedItem(TODAS); // o Java trata isto como uma escolha e atualiza a tabela
    }

    @Override
    public void atualizar() {
        Object escolhida = escolhaSubcategoria.getSelectedItem();
        List<Equipamento> equipamentos = new ArrayList<>();
        for (Equipamento equipamento : empresa.obterEquipamentos()) {
            if (escolhida.equals(TODAS) || escolhida.equals(equipamento.getSubcategoria())) {
                equipamentos.add(equipamento);
            }
        }
        mostrarLinhas(JanelaPrincipal.EQUIPAMENTOS, criarLinhas(equipamentos));
    }

    private List<String[]> criarLinhas(List<Equipamento> equipamentos) {
        List<String[]> linhas = new ArrayList<>();
        for (Equipamento equipamento : equipamentos) {
            linhas.add(new String[]{String.valueOf(equipamento.getNumero()), equipamento.getSubcategoria(),
                    equipamento.getDescricao(), equipamento.getMarca(), equipamento.getModelo(),
                    String.valueOf(equipamento.getAnoFabrico()), equipamento.getEstado(),
                    Formatacao.formatarEuros(equipamento.getValorBaseDia()),
                    Formatacao.formatarEuros(equipamento.getValorMercado()),
                    Formatacao.formatarEuros(equipamento.calcularCaucao())});
        }
        return linhas;
    }
}
