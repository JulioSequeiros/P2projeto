/** Categoria "Ferramentas". */
public abstract class Ferramenta extends Equipamento {

    public Ferramenta(String descricao, String marca, String modelo, int anoFabrico,
                      double valorBaseDia, double valorMercado) throws OperacaoInvalidaException {
        super(descricao, marca, modelo, anoFabrico, valorBaseDia, valorMercado);
    }

    @Override
    public String getCategoria() {
        return "Ferramentas";
    }
}
