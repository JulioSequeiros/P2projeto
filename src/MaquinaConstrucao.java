/** Categoria "Máquinas de construção": todas têm combustível e custo de transporte. */
public abstract class MaquinaConstrucao extends Equipamento {

    private static final long serialVersionUID = 1L; // versão do que se guarda no ficheiro

    // Opções para escolher nas janelas.
    public static final String[] COMBUSTIVEIS = {"Gasóleo", "Gasolina", "GPL", "Eletricidade"};

    private String combustivel;
    private double custoTransporteKm;

    public MaquinaConstrucao(String descricao, String marca, String modelo, int anoFabrico,
                             double valorBaseDia, double valorMercado,
                             String combustivel, double custoTransporteKm) throws OperacaoInvalidaException {
        super(descricao, marca, modelo, anoFabrico, valorBaseDia, valorMercado);
        setCombustivel(combustivel);
        setCustoTransporteKm(custoTransporteKm);
    }

    @Override
    public String getCategoria() {
        return "Máquinas de construção";
    }

    @Override
    public double calcularCustoTransporte(double km) {
        return custoTransporteKm * km;
    }

    @Override
    public boolean temTransporte() {
        return true;
    }

    public String getCombustivel() {
        return combustivel;
    }

    public void setCombustivel(String combustivel) throws OperacaoInvalidaException {
        this.combustivel = Validacao.validarTexto(combustivel, "combustível");
    }

    public double getCustoTransporteKm() {
        return custoTransporteKm;
    }

    public void setCustoTransporteKm(double custoTransporteKm) throws OperacaoInvalidaException {
        this.custoTransporteKm = Validacao.validarNaoNegativo(custoTransporteKm, "custo de transporte por KM");
    }

    @Override
    public String[] obterCamposEspecificos() {
        String[] campos = super.obterCamposEspecificos();
        campos[CAMPO_COMBUSTIVEL] = combustivel;
        campos[CAMPO_CUSTO_TRANSPORTE] = Formatacao.formatarDecimal(custoTransporteKm);
        return campos;
    }

    @Override
    public String toString() {
        return super.toString() + " | " + combustivel
                + " | transporte: " + Formatacao.formatarEuros(custoTransporteKm) + "/KM";
    }
}
