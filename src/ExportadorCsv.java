import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/** Exporta os clientes, os equipamentos e os contratos para ficheiros CSV, que podem ser abertos no Excel. */
public class ExportadorCsv {

    public static final String FICHEIRO_CLIENTES = "clientes.csv";
    public static final String FICHEIRO_EQUIPAMENTOS = "equipamentos.csv";
    public static final String FICHEIRO_CONTRATOS = "contratos.csv";

    // Ponto e vírgula, porque a vírgula é usada nos números decimais.
    private static final String SEPARADOR = ";";
    // Carácter invisível no início do ficheiro, para o Excel mostrar bem os acentos.
    private static final String MARCA_UTF8 = "\uFEFF";

    private static final String[] TITULOS_CLIENTES = {"Número", "Nome", "NIF", "Telefone", "Email", "Morada",
            "Situação"};
    private static final String[] TITULOS_EQUIPAMENTOS = {"Número", "Categoria", "Subcategoria", "Descrição", "Marca",
            "Modelo", "Ano de fabrico", "Estado", "Valor base por dia (€)", "Valor de mercado (€)", "Caução (€)",
            "Potência (W)", "Combustível", "Custo de transporte por KM (€)", "Capacidade de carga (kg)",
            "Necessita de operador"};
    private static final String[] TITULOS_CONTRATOS = {"Número", "Situação", "N.º do cliente", "Cliente",
            "N.º do equipamento", "Equipamento", "Subcategoria", "Data de início", "Data de fim", "Dias", "KM",
            "Operador", "Custo base (€)", "Custo com descontos (€)", "Custo do operador (€)",
            "Custo de transporte (€)", "Custo total (€)", "Caução (€)"};

    // Usado na consola: cria os três ficheiros na pasta onde o programa foi executado.
    public void exportar(AlugaMais empresa) throws OperacaoInvalidaException {
        exportarClientes(empresa, FICHEIRO_CLIENTES);
        exportarEquipamentos(empresa, FICHEIRO_EQUIPAMENTOS);
        exportarContratos(empresa, FICHEIRO_CONTRATOS);
    }

    public void exportarClientes(AlugaMais empresa, String caminho) throws OperacaoInvalidaException {
        escreverFicheiro(caminho, criarTextoClientes(empresa.obterClientes()));
    }

    public void exportarEquipamentos(AlugaMais empresa, String caminho) throws OperacaoInvalidaException {
        escreverFicheiro(caminho, criarTextoEquipamentos(empresa.obterEquipamentos()));
    }

    public void exportarContratos(AlugaMais empresa, String caminho) throws OperacaoInvalidaException {
        escreverFicheiro(caminho, criarTextoContratos(empresa.obterContratos()));
    }

    private void escreverFicheiro(String caminho, String texto) throws OperacaoInvalidaException {
        try {
            PrintWriter ficheiro = new PrintWriter(caminho, "UTF-8");
            ficheiro.print(MARCA_UTF8 + texto);
            ficheiro.close();
            // O PrintWriter não lança erros ao escrever: é preciso perguntar-lhe.
            if (ficheiro.checkError()) {
                throw new IOException();
            }
        } catch (IOException erro) {
            throw new OperacaoInvalidaException("Não foi possível escrever o ficheiro " + new File(caminho).getName()
                    + ". Se estiver aberto noutro programa, feche-o e tente de novo.");
        }
    }

    private String criarTextoClientes(List<Cliente> clientes) {
        String texto = criarLinha(TITULOS_CLIENTES);
        for (Cliente cliente : clientes) {
            String[] campos = {String.valueOf(cliente.getNumero()), cliente.getNome(), cliente.getNif(),
                    cliente.getTelefone(), cliente.getEmail(), cliente.getMorada(), cliente.obterSituacao()};
            texto = texto + criarLinha(campos);
        }
        return texto;
    }

    private String criarTextoEquipamentos(List<Equipamento> equipamentos) {
        String texto = criarLinha(TITULOS_EQUIPAMENTOS);
        for (Equipamento equipamento : equipamentos) {
            String[] especificos = equipamento.obterCamposEspecificos();
            String[] campos = {
                    String.valueOf(equipamento.getNumero()),
                    equipamento.getCategoria(),
                    equipamento.getSubcategoria(),
                    equipamento.getDescricao(),
                    equipamento.getMarca(),
                    equipamento.getModelo(),
                    String.valueOf(equipamento.getAnoFabrico()),
                    equipamento.getEstado(),
                    Formatacao.formatarDecimal(equipamento.getValorBaseDia()),
                    Formatacao.formatarDecimal(equipamento.getValorMercado()),
                    Formatacao.formatarDecimal(equipamento.calcularCaucao()),
                    especificos[0], especificos[1], especificos[2], especificos[3], especificos[4]};
            texto = texto + criarLinha(campos);
        }
        return texto;
    }

    private String criarTextoContratos(List<Contrato> contratos) {
        String texto = criarLinha(TITULOS_CONTRATOS);
        for (Contrato contrato : contratos) {
            Cliente cliente = contrato.getCliente();
            Equipamento equipamento = contrato.getEquipamento();
            CustoAluguer custo = contrato.getCusto();
            String km = "";
            if (equipamento.temTransporte()) {
                km = Formatacao.formatarDecimal(contrato.getKm());
            }
            String[] campos = {
                    String.valueOf(contrato.getNumero()),
                    contrato.obterSituacao(),
                    String.valueOf(cliente.getNumero()),
                    cliente.getNome(),
                    String.valueOf(equipamento.getNumero()),
                    equipamento.getDescricao(),
                    equipamento.getSubcategoria(),
                    Formatacao.formatarData(contrato.getDataInicio()),
                    Formatacao.formatarData(contrato.getDataFim()),
                    String.valueOf(custo.getDias()),
                    km,
                    Formatacao.formatarSimNao(contrato.temOperador()),
                    Formatacao.formatarDecimal(custo.getCustoBase()),
                    Formatacao.formatarDecimal(custo.getCustoComDescontos()),
                    Formatacao.formatarDecimal(custo.getCustoOperador()),
                    Formatacao.formatarDecimal(custo.getCustoTransporte()),
                    Formatacao.formatarDecimal(custo.calcularTotal()),
                    Formatacao.formatarDecimal(contrato.getCaucao())};
            texto = texto + criarLinha(campos);
        }
        return texto;
    }

    private String criarLinha(String[] campos) {
        String linha = protegerCampo(campos[0]);
        for (int i = 1; i < campos.length; i++) {
            linha = linha + SEPARADOR + protegerCampo(campos[i]);
        }
        return linha + "\r\n";
    }

    // Um texto com ;, aspas ou mudança de linha tem de ficar entre aspas, com as aspas de dentro a dobrar.
    private String protegerCampo(String campo) {
        if (campo.contains(SEPARADOR) || campo.contains("\"") || campo.contains("\n") || campo.contains("\r")) {
            return "\"" + campo.replace("\"", "\"\"") + "\"";
        }
        return campo;
    }
}
