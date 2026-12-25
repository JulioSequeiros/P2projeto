import java.util.List;

/** Mostra uma lista e pede ao utilizador que escolha um elemento pelo número. */
// Os métodos "pedir" devolvem null se a lista estiver vazia ou se o utilizador cancelar.
public class Seletor {

    private Consola consola;

    public Seletor(Consola consola) {
        this.consola = consola;
    }

    public Cliente pedirCliente(List<Cliente> clientes, String mensagemVazia) throws OperacaoInvalidaException {
        for (Cliente cliente : clientes) {
            consola.mostrar(cliente.toString());
        }
        int numero = pedirNumero("cliente", clientes.isEmpty(), mensagemVazia);
        if (numero == 0) {
            return null;
        }
        for (Cliente cliente : clientes) {
            if (cliente.getNumero() == numero) {
                return cliente;
            }
        }
        throw criarErro(numero);
    }

    public Equipamento pedirEquipamento(List<Equipamento> equipamentos, String mensagemVazia)
            throws OperacaoInvalidaException {
        for (Equipamento equipamento : equipamentos) {
            consola.mostrar(equipamento.toString());
        }
        int numero = pedirNumero("equipamento", equipamentos.isEmpty(), mensagemVazia);
        if (numero == 0) {
            return null;
        }
        for (Equipamento equipamento : equipamentos) {
            if (equipamento.getNumero() == numero) {
                return equipamento;
            }
        }
        throw criarErro(numero);
    }

    public Contrato pedirContrato(List<Contrato> contratos, String mensagemVazia) throws OperacaoInvalidaException {
        for (Contrato contrato : contratos) {
            consola.mostrar(contrato.obterResumo());
        }
        int numero = pedirNumero("contrato", contratos.isEmpty(), mensagemVazia);
        if (numero == 0) {
            return null;
        }
        for (Contrato contrato : contratos) {
            if (contrato.getNumero() == numero) {
                return contrato;
            }
        }
        throw criarErro(numero);
    }

    private int pedirNumero(String nome, boolean listaVazia, String mensagemVazia) {
        if (listaVazia) {
            consola.mostrar(mensagemVazia);
            return 0;
        }
        return consola.lerInteiro("Número do " + nome + " (0 para cancelar)");
    }

    private OperacaoInvalidaException criarErro(int numero) {
        return new OperacaoInvalidaException("O número " + numero + " não está na lista.");
    }
}
