/** Ferramenta com potência em watts, como um berbequim ou uma rebarbadora. */
public class FerramentaEletrica extends Ferramenta {

    private static final long serialVersionUID = 1L; // versão do que se guarda no ficheiro

    public static final String SUBCATEGORIA = "Ferramenta elétrica";

    private static final int DIAS_POR_PERIODO = 30;
    private static final int PERCENTAGEM_POR_PERIODO = 5;
    private static final int PERCENTAGEM_MAXIMA = 15;

    private int potencia;

    public FerramentaEletrica(String descricao, String marca, String modelo, int anoFabrico,
                              double valorBaseDia, double valorMercado, int potencia)
            throws OperacaoInvalidaException {
        super(descricao, marca, modelo, anoFabrico, valorBaseDia, valorMercado);
        setPotencia(potencia);
    }

    @Override
    public String getSubcategoria() {
        return SUBCATEGORIA;
    }

    @Override
    public int calcularPercentagemDesconto(int dias) {
        return calcularPercentagemPorPeriodos(dias, DIAS_POR_PERIODO, PERCENTAGEM_POR_PERIODO, PERCENTAGEM_MAXIMA);
    }

    public int getPotencia() {
        return potencia;
    }

    public void setPotencia(int potencia) throws OperacaoInvalidaException {
        Validacao.validarPositivo(potencia, "potência");
        this.potencia = potencia;
    }

    @Override
    public String[] obterCamposEspecificos() {
        String[] campos = super.obterCamposEspecificos();
        campos[CAMPO_POTENCIA] = String.valueOf(potencia);
        return campos;
    }

    @Override
    public String toString() {
        return super.toString() + " | " + potencia + " W";
    }
}
