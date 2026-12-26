/** Máquina de construção ligeira, como uma betoneira ou um compactador. */
public class MaquinaLigeira extends MaquinaConstrucao {

    private static final long serialVersionUID = 1L; // versão do que se guarda no ficheiro

    public static final String SUBCATEGORIA = "Máquina ligeira";

    private static final int DIAS_POR_PERIODO = 60;
    private static final int PERCENTAGEM_POR_PERIODO = 6;
    private static final int PERCENTAGEM_MAXIMA = 18;

    public MaquinaLigeira(String descricao, String marca, String modelo, int anoFabrico,
                          double valorBaseDia, double valorMercado,
                          String combustivel, double custoTransporteKm) throws OperacaoInvalidaException {
        super(descricao, marca, modelo, anoFabrico, valorBaseDia, valorMercado, combustivel, custoTransporteKm);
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
