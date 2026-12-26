import java.awt.Dimension;

/** Formulário para escolher o que se exporta. Ao carregar em OK, pergunta onde guardar cada ficheiro. */
public class FormularioExportar extends Formulario {

    private static final String CLIENTES = "Clientes";
    private static final String EQUIPAMENTOS = "Equipamentos";
    private static final String CONTRATOS = "Contratos";

    // Os dois arrays têm a mesma ordem.
    private static final String[] OPCOES = {CLIENTES, EQUIPAMENTOS, CONTRATOS};
    private static final String[] FICHEIROS = {ExportadorCsv.FICHEIRO_CLIENTES, ExportadorCsv.FICHEIRO_EQUIPAMENTOS,
            ExportadorCsv.FICHEIRO_CONTRATOS};
    private static final Dimension TAMANHO_BOTAO = new Dimension(160, 100);

    private AlugaMais empresa;
    private BotaoAlternar[] botoes = new BotaoAlternar[OPCOES.length];
    private String ficheirosCriados = "";

    public FormularioExportar(AlugaMais empresa) {
        super(JanelaPrincipal.EXPORTAR);
        this.empresa = empresa;
        for (int i = 0; i < OPCOES.length; i++) {
            botoes[i] = new BotaoAlternar(OPCOES[i], true);
            botoes[i].setPreferredSize(TAMANHO_BOTAO);
        }
        adicionarLadoALado("Só são exportados os que estiverem a amarelo.", botoes);
    }

    // Escolhem-se primeiro todos os sítios. Se o utilizador cancelar um, nenhum ficheiro é criado.
    @Override
    protected void guardar() throws OperacaoInvalidaException {
        String[] caminhos = new String[OPCOES.length]; // null nas opções desligadas
        boolean haEscolhidas = false;
        for (int i = 0; i < OPCOES.length; i++) {
            if (botoes[i].estaLigado()) {
                caminhos[i] = escolherFicheiro(OPCOES[i], FICHEIROS[i], caminhos);
                haEscolhidas = true;
            }
        }
        if (!haEscolhidas) {
            throw new OperacaoInvalidaException("Escolha pelo menos uma opção.");
        }
        ficheirosCriados = "";
        for (int i = 0; i < OPCOES.length; i++) {
            if (caminhos[i] != null) {
                exportar(OPCOES[i], caminhos[i]);
                ficheirosCriados = ficheirosCriados + "\n" + caminhos[i];
            }
        }
    }

    private String escolherFicheiro(String opcao, String nome, String[] jaEscolhidos)
            throws OperacaoInvalidaException {
        String caminho = Dialogo.escolherFicheiroCsv(getJanela(), "Guardar: " + opcao, nome);
        if (caminho == null) {
            throw new OperacaoInvalidaException("Exportação cancelada: não escolheu onde guardar.");
        }
        for (String outro : jaEscolhidos) {
            if (caminho.equalsIgnoreCase(outro)) {
                throw new OperacaoInvalidaException("Escolha um ficheiro diferente para cada opção.");
            }
        }
        return caminho;
    }

    private void exportar(String opcao, String caminho) throws OperacaoInvalidaException {
        ExportadorCsv exportador = new ExportadorCsv();
        switch (opcao) {
            case CLIENTES:
                exportador.exportarClientes(empresa, caminho);
                break;
            case EQUIPAMENTOS:
                exportador.exportarEquipamentos(empresa, caminho);
                break;
            case CONTRATOS:
                exportador.exportarContratos(empresa, caminho);
                break;
        }
    }

    // Um caminho por linha.
    public String getFicheirosCriados() {
        return ficheirosCriados;
    }
}
