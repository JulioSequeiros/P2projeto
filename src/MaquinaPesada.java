/** Máquina de construção pesada, como uma grua ou uma retroescavadora. */
public class MaquinaPesada extends MaquinaConstrucao {

    private static final long serialVersionUID = 1L; // versão do que se guarda no ficheiro

    public static final String SUBCATEGORIA = "Máquina pesada";

    private static final int MAXIMO_DIAS_SEM_DESCONTO = 90;
    private static final int PERCENTAGEM_DESCONTO = 20;
    private static final int PERCENTAGEM_OPERADOR = 30;

    private double capacidadeCarga; // em kg
    private boolean necessitaOperador;

    public MaquinaPesada(String descricao, String marca, String modelo, int anoFabrico,
                         double valorBaseDia, double valorMercado,
                         String combustivel, double custoTransporteKm,
                         double capacidadeCarga, boolean necessitaOperador) throws OperacaoInvalidaException {
        super(descricao, marca, modelo, anoFabrico, valorBaseDia, valorMercado, combustivel, custoTransporteKm);
        setCapacidadeCarga(capacidadeCarga);
        setNecessitaOperador(necessitaOperador);
    }

    @Override
    public String getSubcategoria() {
        return SUBCATEGORIA;
    }

    @Override
    public int calcularPercentagemDesconto(int dias) {
        if (dias > MAXIMO_DIAS_SEM_DESCONTO) {
            return PERCENTAGEM_DESCONTO;
        }
        return 0;
    }

    // Calculado sobre o custo base, porque o desconto não se aplica ao operador.
    @Override
    public double calcularCustoOperador(int dias, boolean comOperador) {
        if (comOperador) {
            return calcularCustoBase(dias) * PERCENTAGEM_OPERADOR / 100;
        }
        return 0;
    }

    @Override
    public boolean aceitaOperador() {
        return true;
    }

    @Override
    public boolean exigeOperador() {
        return necessitaOperador;
    }

    public double getCapacidadeCarga() {
        return capacidadeCarga;
    }

    public void setCapacidadeCarga(double capacidadeCarga) throws OperacaoInvalidaException {
        this.capacidadeCarga = Validacao.validarNaoNegativo(capacidadeCarga, "capacidade de carga");
    }

    public void setNecessitaOperador(boolean necessitaOperador) {
        this.necessitaOperador = necessitaOperador;
    }

    // As máquinas de construção já preenchem o combustível e o transporte.
    @Override
    public String[] obterCamposEspecificos() {
        String[] campos = super.obterCamposEspecificos();
        campos[CAMPO_CAPACIDADE] = Formatacao.formatarDecimal(capacidadeCarga);
        campos[CAMPO_OPERADOR] = Formatacao.formatarSimNao(necessitaOperador);
        return campos;
    }

    @Override
    public String toString() {
        return super.toString() + " | carga: " + Formatacao.formatarDecimal(capacidadeCarga) + " kg"
                + " | necessita operador: " + Formatacao.formatarSimNao(necessitaOperador);
    }
}
