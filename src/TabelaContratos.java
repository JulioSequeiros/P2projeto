import java.util.ArrayList;
import java.util.List;

/** Tabela de contratos. É usada nos históricos; o separador dos contratos usa as mesmas colunas e linhas. */
public class TabelaContratos extends Tabela {

    public static final String[] COLUNAS = {"Número", "Cliente", "Equipamento", "Início", "Fim", "Dias",
            "Custo total", "Caução", "Situação"};

    public TabelaContratos(List<Contrato> contratos) {
        super(COLUNAS);
        mostrarLinhas(criarLinhas(contratos));
    }

    public static List<String[]> criarLinhas(List<Contrato> contratos) {
        List<String[]> linhas = new ArrayList<>();
        for (Contrato contrato : contratos) {
            Cliente cliente = contrato.getCliente();
            Equipamento equipamento = contrato.getEquipamento();
            linhas.add(new String[]{String.valueOf(contrato.getNumero()),
                    cliente.obterIdentificacao(), equipamento.obterIdentificacao(),
                    Formatacao.formatarData(contrato.getDataInicio()), Formatacao.formatarData(contrato.getDataFim()),
                    String.valueOf(contrato.getCusto().getDias()),
                    Formatacao.formatarEuros(contrato.getCusto().calcularTotal()),
                    Formatacao.formatarEuros(contrato.getCaucao()), contrato.obterSituacao()});
        }
        return linhas;
    }
}
