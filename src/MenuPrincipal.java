/** Primeiro menu da aplicação: encaminha para os outros e exporta os dados. */
public class MenuPrincipal extends Menu {

    private static final String[] OPCOES = {"Clientes", "Equipamentos", "Contratos", "Exportar para CSV"};
    private static final String MENSAGEM_EXPORTAR = "Ficheiros criados: " + ExportadorCsv.FICHEIRO_CLIENTES
            + ", " + ExportadorCsv.FICHEIRO_EQUIPAMENTOS + " e " + ExportadorCsv.FICHEIRO_CONTRATOS + ". Se já existiam, foram substituídos."
            + "\nEstão na pasta onde o programa foi executado (no IntelliJ, a pasta do projeto).";

    private AlugaMais empresa;
    private Consola consola;
    private MenuClientes menuClientes;
    private MenuEquipamentos menuEquipamentos;
    private MenuContratos menuContratos;

    public MenuPrincipal(AlugaMais empresa, Consola consola) {
        super("Aluga Mais", OPCOES, "Sair", empresa, consola);
        this.empresa = empresa;
        this.consola = consola;
        this.menuClientes = new MenuClientes(empresa, consola);
        this.menuEquipamentos = new MenuEquipamentos(empresa, consola);
        this.menuContratos = new MenuContratos(empresa, consola);
    }

    @Override
    protected void executar(int opcao) throws OperacaoInvalidaException {
        switch (opcao) {
            case 1:
                menuClientes.mostrar();
                break;
            case 2:
                menuEquipamentos.mostrar();
                break;
            case 3:
                menuContratos.mostrar();
                break;
            case 4:
                exportar();
                break;
        }
    }

    private void exportar() throws OperacaoInvalidaException {
        new ExportadorCsv().exportar(empresa);
        consola.mostrar(MENSAGEM_EXPORTAR);
    }
}
