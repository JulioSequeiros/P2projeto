import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;

/** Separador para registar, editar e consultar equipamentos e tratar da manutenção. */
public class PainelEquipamentos extends Painel {

    private static final String REGISTAR = "Registar";
    private static final String EDITAR = "Editar";
    private static final String VER_DETALHES = "Ver detalhes";
    private static final String ENVIAR = "Enviar para manutenção";
    private static final String RECEBER = "Receber de manutenção";
    private static final String DISPONIVEIS = "Disponíveis por categoria";
    private static final String HISTORICO = "Histórico";

    private static final String[] COMANDOS = {REGISTAR, EDITAR, VER_DETALHES, ENVIAR, RECEBER, HISTORICO};
    private static final String[] COLUNAS = {"Número", "Categoria", "Subcategoria", "Descrição", "Marca", "Modelo",
            "Ano", "Estado", "Valor por dia", "Valor de mercado", "Caução"};
    private static final String[] SUBCATEGORIAS = {FerramentaManual.SUBCATEGORIA, FerramentaEletrica.SUBCATEGORIA,
            MaquinaLigeira.SUBCATEGORIA, MaquinaPesada.SUBCATEGORIA};

    private static final String TODAS = "Todas as subcategorias";

    private AlugaMais empresa;
    private JComboBox<String> escolhaSubcategoria = new JComboBox<>();
    private BotaoAlternar botaoDisponiveis = new BotaoAlternar(DISPONIVEIS, false);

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
        botaoDisponiveis.setActionCommand(PESQUISAR); // ligar ou desligar também atualiza logo a tabela
        botaoDisponiveis.addActionListener(this);
        adicionarFiltro(botaoDisponiveis);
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
                enviarParaManutencao();
                break;
            case RECEBER:
                obterEquipamentoEscolhido().receberDeManutencao();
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

    private void enviarParaManutencao() throws OperacaoInvalidaException {
        Equipamento equipamento = obterEquipamentoEscolhido();
        String pergunta = "Enviar equipamento \"" + equipamento.obterIdentificacao() + "\" para manutenção?";
        boolean disponivel = equipamento.getEstado().equals(Equipamento.DISPONIVEL);
        if (disponivel && !Dialogo.confirmar(this, pergunta)) {
            return;
        }
        equipamento.enviarParaManutencao(); // se não estiver disponível, lança o erro sem perguntar
    }

    // Usa o mesmo texto da consola, com um dado por linha. Inclui os dados próprios, que não estão na tabela.
    private void mostrarDetalhes() throws OperacaoInvalidaException {
        Equipamento equipamento = obterEquipamentoEscolhido();
        Dialogo.mostrar(this, "Equipamento n.º " + equipamento.getNumero(), equipamento.toString().replace(" | ", "\n"));
    }

    private Equipamento obterEquipamentoEscolhido() throws OperacaoInvalidaException {
        return empresa.procurarEquipamento(obterNumeroEscolhido());
    }

    @Override
    public void limparFiltros() {
        super.limparFiltros();
        botaoDisponiveis.setLigado(false);
        escolhaSubcategoria.setSelectedItem(TODAS); // o Java trata isto como uma escolha e atualiza a tabela
    }

    @Override
    public void atualizar() {
        Object escolhida = escolhaSubcategoria.getSelectedItem();
        List<Equipamento> equipamentos = new ArrayList<>();
        for (Equipamento equipamento : obterParaMostrar()) {
            if (escolhida.equals(TODAS) || escolhida.equals(equipamento.getSubcategoria())) {
                equipamentos.add(equipamento);
            }
        }
        String nome = JanelaPrincipal.EQUIPAMENTOS;
        if (botaoDisponiveis.estaLigado()) {
            nome = "Equipamentos disponíveis";
        }
        mostrarLinhas(nome, criarLinhas(equipamentos));
    }

    // Com o botão ligado, mostra só os disponíveis, com os da mesma categoria juntos.
    private List<Equipamento> obterParaMostrar() {
        if (!botaoDisponiveis.estaLigado()) {
            return empresa.obterEquipamentos();
        }
        List<Equipamento> disponiveis = new ArrayList<>();
        for (List<Equipamento> daCategoria : empresa.obterDisponiveisPorCategoria().values()) {
            disponiveis.addAll(daCategoria);
        }
        return disponiveis;
    }

    private List<String[]> criarLinhas(List<Equipamento> equipamentos) {
        List<String[]> linhas = new ArrayList<>();
        for (Equipamento equipamento : equipamentos) {
            linhas.add(new String[]{String.valueOf(equipamento.getNumero()), equipamento.getCategoria(),
                    equipamento.getSubcategoria(), equipamento.getDescricao(), equipamento.getMarca(), equipamento.getModelo(),
                    String.valueOf(equipamento.getAnoFabrico()), equipamento.getEstado(),
                    Formatacao.formatarEuros(equipamento.getValorBaseDia()),
                    Formatacao.formatarEuros(equipamento.getValorMercado()),
                    Formatacao.formatarEuros(equipamento.calcularCaucao())});
        }
        return linhas;
    }
}
