import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Custo discriminado de um aluguer. Depois de calculado, já não muda. */
public class CustoAluguer implements Serializable {

    private static final long serialVersionUID = 1L; // versão do que se guarda no ficheiro

    private int dias;
    private int percentagemDesconto;
    private double custoBase;
    private double custoComDescontos;
    private double custoOperador;
    private double custoTransporte;

    public CustoAluguer(Equipamento equipamento, LocalDate dataInicio, LocalDate dataFim,
                        double km, boolean comOperador) throws OperacaoInvalidaException {
        validarTransporte(equipamento, km);
        validarOperador(equipamento, comOperador);
        this.dias = calcularDias(dataInicio, dataFim);
        this.percentagemDesconto = equipamento.calcularPercentagemDesconto(dias);
        this.custoBase = equipamento.calcularCustoBase(dias);
        this.custoComDescontos = equipamento.calcularCustoComDescontos(dias);
        this.custoOperador = equipamento.calcularCustoOperador(dias, comOperador);
        this.custoTransporte = equipamento.calcularCustoTransporte(km);
    }

    // Diferença entre as datas, com o mínimo de 1 dia.
    public static int calcularDias(LocalDate dataInicio, LocalDate dataFim) throws OperacaoInvalidaException {
        if (dataFim.isBefore(dataInicio)) {
            throw new OperacaoInvalidaException("A data de fim não pode ser anterior à data de início.");
        }
        int dias = (int) ChronoUnit.DAYS.between(dataInicio, dataFim);
        return Math.max(dias, 1);
    }

    private void validarTransporte(Equipamento equipamento, double km) throws OperacaoInvalidaException {
        Validacao.validarNaoNegativo(km, "KM para o transporte");
        if (km > 0 && !equipamento.temTransporte()) {
            throw new OperacaoInvalidaException("Este equipamento não tem custo de transporte por KM.");
        }
    }

    private void validarOperador(Equipamento equipamento, boolean comOperador) throws OperacaoInvalidaException {
        if (comOperador && !equipamento.aceitaOperador()) {
            throw new OperacaoInvalidaException("Este equipamento não pode ser alugado com operador.");
        }
        if (!comOperador && equipamento.exigeOperador()) {
            throw new OperacaoInvalidaException("Este equipamento só pode ser alugado com operador.");
        }
    }

    public double calcularTotal() {
        return custoComDescontos + custoOperador + custoTransporte;
    }

    public int getDias() {
        return dias;
    }

    public double getCustoBase() {
        return custoBase;
    }

    public double getCustoComDescontos() {
        return custoComDescontos;
    }

    public double getCustoOperador() {
        return custoOperador;
    }

    public double getCustoTransporte() {
        return custoTransporte;
    }

    @Override
    public String toString() {
        return "Dias: " + dias
                + "\nCusto base: " + Formatacao.formatarEuros(custoBase)
                + "\nCusto com descontos (" + percentagemDesconto + "%): " + Formatacao.formatarEuros(custoComDescontos)
                + "\nCusto do operador: " + Formatacao.formatarEuros(custoOperador)
                + "\nCusto de transporte: " + Formatacao.formatarEuros(custoTransporte)
                + "\nCusto total: " + Formatacao.formatarEuros(calcularTotal());
    }
}
