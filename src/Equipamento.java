import java.io.Serializable;

/** Dados e comportamento comuns a todos os equipamentos da empresa. */
public abstract class Equipamento implements Serializable {

    private static final long serialVersionUID = 1L; // versão do que se guarda no ficheiro

    public static final String DISPONIVEL = "Disponível";
    public static final String ALUGADO = "Alugado";
    public static final String EM_MANUTENCAO = "Em manutenção";

    private static final int PERCENTAGEM_CAUCAO = 70;

    // Posição de cada dado em obterCamposEspecificos, pela ordem das colunas do CSV.
    protected static final int CAMPO_POTENCIA = 0;
    protected static final int CAMPO_COMBUSTIVEL = 1;
    protected static final int CAMPO_CUSTO_TRANSPORTE = 2;
    protected static final int CAMPO_CAPACIDADE = 3;
    protected static final int CAMPO_OPERADOR = 4;

    private static int proximoNumero = 1;

    private int numero;
    private String descricao;
    private String marca;
    private String modelo;
    private int anoFabrico;
    private String estado;
    private double valorBaseDia;
    private double valorMercado;

    public Equipamento(String descricao, String marca, String modelo, int anoFabrico,
                       double valorBaseDia, double valorMercado) throws OperacaoInvalidaException {
        setDescricao(descricao);
        setMarca(marca);
        setModelo(modelo);
        setAnoFabrico(anoFabrico);
        setValorBaseDia(valorBaseDia);
        setValorMercado(valorMercado);
        this.estado = DISPONIVEL;
        this.numero = proximoNumero;
        proximoNumero++;
    }

    // Depois de ler os dados do ficheiro, os números novos começam a seguir aos que já existem.
    public static void continuarDepoisDe(int numero) {
        if (numero >= proximoNumero) {
            proximoNumero = numero + 1;
        }
    }

    public abstract String getCategoria();

    public abstract String getSubcategoria();

    // A caução não é um atributo: é sempre calculada a partir do valor de mercado atual.
    public double calcularCaucao() {
        return valorMercado * PERCENTAGEM_CAUCAO / 100;
    }

    // ----- Custos: cada subclasse muda só o que for diferente -----

    public abstract int calcularPercentagemDesconto(int dias);

    public double calcularCustoBase(int dias) {
        return valorBaseDia * dias;
    }

    public double calcularCustoComDescontos(int dias) {
        return calcularCustoBase(dias) * (100 - calcularPercentagemDesconto(dias)) / 100;
    }

    // Por omissão não há transporte: só as máquinas de construção o cobram.
    public double calcularCustoTransporte(double km) {
        return 0;
    }

    // Por omissão não há operador: só as máquinas pesadas o cobram.
    public double calcularCustoOperador(int dias, boolean comOperador) {
        return 0;
    }

    // ----- O que se pode pedir num aluguer deste equipamento -----

    public boolean temTransporte() {
        return false;
    }

    public boolean aceitaOperador() {
        return false;
    }

    public boolean exigeOperador() {
        return false;
    }

    // Dados próprios de cada subcategoria, para o CSV. Ficam vazios se não se aplicarem.
    public String[] obterCamposEspecificos() {
        return new String[]{"", "", "", "", ""};
    }

    // Só contam períodos completos: em Java, 45 / 30 dá 1.
    protected int calcularPercentagemPorPeriodos(int dias, int diasPorPeriodo,
                                                 int percentagemPorPeriodo, int percentagemMaxima) {
        int periodosCompletos = dias / diasPorPeriodo;
        return Math.min(periodosCompletos * percentagemPorPeriodo, percentagemMaxima);
    }

    // ----- Estado: só muda através destes métodos -----

    public void alugar() throws OperacaoInvalidaException {
        mudarEstado(DISPONIVEL, ALUGADO);
    }

    public void devolver() throws OperacaoInvalidaException {
        mudarEstado(ALUGADO, DISPONIVEL);
    }

    public void enviarParaManutencao() throws OperacaoInvalidaException {
        mudarEstado(DISPONIVEL, EM_MANUTENCAO);
    }

    public void receberDeManutencao() throws OperacaoInvalidaException {
        mudarEstado(EM_MANUTENCAO, DISPONIVEL);
    }

    private void mudarEstado(String estadoNecessario, String novoEstado) throws OperacaoInvalidaException {
        if (!estado.equals(estadoNecessario)) {
            throw new OperacaoInvalidaException("O equipamento n.º " + numero + " está no estado \"" + estado
                    + "\" e devia estar no estado \"" + estadoNecessario + "\".");
        }
        estado = novoEstado;
    }

    // ----- Getters e setters -----

    public int getNumero() {
        return numero;
    }

    public String getEstado() {
        return estado;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) throws OperacaoInvalidaException {
        this.descricao = Validacao.validarTexto(descricao, "descrição");
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) throws OperacaoInvalidaException {
        this.marca = Validacao.validarTexto(marca, "marca");
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) throws OperacaoInvalidaException {
        this.modelo = Validacao.validarTexto(modelo, "modelo");
    }

    public int getAnoFabrico() {
        return anoFabrico;
    }

    public void setAnoFabrico(int anoFabrico) throws OperacaoInvalidaException {
        this.anoFabrico = Validacao.validarAnoFabrico(anoFabrico);
    }

    public double getValorBaseDia() {
        return valorBaseDia;
    }

    public void setValorBaseDia(double valorBaseDia) throws OperacaoInvalidaException {
        this.valorBaseDia = Validacao.validarPositivo(valorBaseDia, "valor base por dia");
    }

    public double getValorMercado() {
        return valorMercado;
    }

    public void setValorMercado(double valorMercado) throws OperacaoInvalidaException {
        this.valorMercado = Validacao.validarPositivo(valorMercado, "valor de mercado");
    }

    // Para listas e mensagens, por exemplo "2 - Grua".
    public String obterIdentificacao() {
        return numero + " - " + descricao;
    }

    @Override
    public String toString() {
        return "N.º " + numero + " | " + getSubcategoria() + " | " + descricao + " | " + marca + " " + modelo
                + " | " + anoFabrico + " | " + estado
                + " | " + Formatacao.formatarEuros(valorBaseDia) + "/dia"
                + " | mercado: " + Formatacao.formatarEuros(valorMercado)
                + " | caução: " + Formatacao.formatarEuros(calcularCaucao());
    }
}
