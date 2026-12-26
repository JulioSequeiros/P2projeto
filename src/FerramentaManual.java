/** Ferramenta sem motor, como um martelo ou um kit de ferramentas. */
public class FerramentaManual extends Ferramenta {

    private static final long serialVersionUID = 1L; // versão do que se guarda no ficheiro

    public static final String SUBCATEGORIA = "Ferramenta manual";

    private static final int DIAS_POR_PERIODO = 30;
    private static final int PERCENTAGEM_POR_PERIODO = 10;
    private static final int PERCENTAGEM_MAXIMA = 30;

    public FerramentaManual(String descricao, String marca, String modelo, int anoFabrico,
                            double valorBaseDia, double valorMercado) throws OperacaoInvalidaException {
        super(descricao, marca, modelo, anoFabrico, valorBaseDia, valorMercado);
    }

    @Override
    public String getSubcategoria() {
        return SUBCATEGORIA;
    }

    @Override
    public int calcularPercentagemDesconto(int dias) {
        return calcularPercentagemPorPeriodos(dias, DIAS_POR_PERIODO, PERCENTAGEM_POR_PERIODO, PERCENTAGEM_MAXIMA);
    }
}
