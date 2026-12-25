import java.time.LocalDate;

/** Aluguer de um equipamento a um cliente. Os custos e a caução ficam fixos quando é criado. */
public class Contrato {

    private static int proximoNumero = 1;

    private int numero;
    private Cliente cliente;
    private Equipamento equipamento;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private double km;
    private boolean comOperador;
    private CustoAluguer custo;
    private double caucao;
    private boolean ativo;

    // O equipamento só é alugado depois de tudo validado: um erro não o deixa bloqueado.
    public Contrato(Cliente cliente, Equipamento equipamento, LocalDate dataInicio, LocalDate dataFim,
                    double km, boolean comOperador) throws OperacaoInvalidaException {
        if (!cliente.estaAtivo()) {
            throw new OperacaoInvalidaException("O cliente n.º " + cliente.getNumero()
                    + " está inativo e não pode fazer novos contratos.");
        }
        this.custo = new CustoAluguer(equipamento, dataInicio, dataFim, km, comOperador);
        equipamento.alugar();

        this.cliente = cliente;
        this.equipamento = equipamento;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.km = km;
        this.comOperador = comOperador;
        this.caucao = equipamento.calcularCaucao();
        this.ativo = true;
        this.numero = proximoNumero;
        proximoNumero++;
    }

    public void terminar() throws OperacaoInvalidaException {
        if (!ativo) {
            throw new OperacaoInvalidaException("O contrato n.º " + numero + " já está terminado.");
        }
        equipamento.devolver();
        ativo = false;
    }

    public boolean estaAtivo() {
        return ativo;
    }

    public int getNumero() {
        return numero;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Equipamento getEquipamento() {
        return equipamento;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public double getKm() {
        return km;
    }

    public boolean temOperador() {
        return comOperador;
    }

    public CustoAluguer getCusto() {
        return custo;
    }

    public double getCaucao() {
        return caucao;
    }

    public String obterSituacao() {
        if (ativo) {
            return "Ativo";
        }
        return "Terminado";
    }

    // Numa só linha, para listas.
    public String obterResumo() {
        return "N.º " + numero + " | cliente n.º " + cliente.getNumero() + " - " + cliente.getNome()
                + " | equipamento n.º " + equipamento.getNumero() + " - " + equipamento.getDescricao()
                + " | " + Formatacao.formatarData(dataInicio) + " a " + Formatacao.formatarData(dataFim)
                + " | total: " + Formatacao.formatarEuros(custo.calcularTotal()) + " | " + obterSituacao();
    }

    @Override
    public String toString() {
        String transporte = "não aplicável";
        if (equipamento.temTransporte()) {
            transporte = Formatacao.formatarDecimal(km) + " KM";
        }
        return "Contrato n.º " + numero + " (" + obterSituacao() + ")"
                + "\nCliente: n.º " + cliente.getNumero() + " - " + cliente.getNome()
                + "\nEquipamento: n.º " + equipamento.getNumero() + " - " + equipamento.getDescricao()
                + " (" + equipamento.getSubcategoria() + ")"
                + "\nInício: " + Formatacao.formatarData(dataInicio) + " | Fim: " + Formatacao.formatarData(dataFim)
                + "\nTransporte: " + transporte
                + "\nOperador: " + Formatacao.formatarSimNao(comOperador)
                + "\n" + custo
                + "\nCaução (não incluída no total): " + Formatacao.formatarEuros(caucao);
    }
}
