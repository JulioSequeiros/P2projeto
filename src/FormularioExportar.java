import javax.swing.JCheckBox;

/** Formulário para escolher o que se exporta. Ao carregar em OK, pergunta onde guardar cada ficheiro. */
public class FormularioExportar extends Formulario {

    private AlugaMais empresa;
    private JCheckBox equipamentos = new JCheckBox("Sim", true);
    private JCheckBox contratos = new JCheckBox("Sim", true);
    private String ficheirosCriados = "";

    public FormularioExportar(AlugaMais empresa) {
        super(JanelaPrincipal.EXPORTAR);
        this.empresa = empresa;
        adicionar("Equipamentos", equipamentos);
        adicionar("Contratos", contratos);
    }

    // Escolhem-se primeiro todos os sítios. Se o utilizador cancelar um, nenhum ficheiro é criado.
    @Override
    protected void guardar() throws OperacaoInvalidaException {
        if (!equipamentos.isSelected() && !contratos.isSelected()) {
            throw new OperacaoInvalidaException("Escolha pelo menos uma opção.");
        }
        String caminhoEquipamentos = "";
        String caminhoContratos = "";
        if (equipamentos.isSelected()) {
            caminhoEquipamentos = escolherFicheiro("Guardar os equipamentos", ExportadorCsv.FICHEIRO_EQUIPAMENTOS);
        }
        if (contratos.isSelected()) {
            caminhoContratos = escolherFicheiro("Guardar os contratos", ExportadorCsv.FICHEIRO_CONTRATOS);
        }
        if (caminhoEquipamentos.equalsIgnoreCase(caminhoContratos)) {
            throw new OperacaoInvalidaException("Escolha um ficheiro diferente para cada opção.");
        }

        ExportadorCsv exportador = new ExportadorCsv();
        ficheirosCriados = "";
        if (equipamentos.isSelected()) {
            exportador.exportarEquipamentos(empresa, caminhoEquipamentos);
            ficheirosCriados = ficheirosCriados + "\n" + caminhoEquipamentos;
        }
        if (contratos.isSelected()) {
            exportador.exportarContratos(empresa, caminhoContratos);
            ficheirosCriados = ficheirosCriados + "\n" + caminhoContratos;
        }
    }

    private String escolherFicheiro(String titulo, String nome) throws OperacaoInvalidaException {
        String caminho = Dialogo.escolherFicheiroCsv(getJanela(), titulo, nome);
        if (caminho == null) {
            throw new OperacaoInvalidaException("Exportação cancelada: não escolheu onde guardar.");
        }
        return caminho;
    }

    // Um caminho por linha.
    public String getFicheirosCriados() {
        return ficheirosCriados;
    }
}
