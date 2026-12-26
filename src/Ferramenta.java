/** Categoria "Ferramentas". */
public abstract class Ferramenta extends Equipamento {

    private static final long serialVersionUID = 1L; // versão do que se guarda no ficheiro

    public Ferramenta(String descricao, String marca, String modelo, int anoFabrico,
                      double valorBaseDia, double valorMercado) throws OperacaoInvalidaException {
        super(descricao, marca, modelo, anoFabrico, valorBaseDia, valorMercado);
    }

    @Override
    public String getCategoria() {
        return "Ferramentas";
    }
}
