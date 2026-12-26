import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A empresa: guarda os clientes, os equipamentos e os contratos e aplica as regras que envolvem vários objetos. */
public class AlugaMais implements Serializable {

    private static final long serialVersionUID = 1L; // versão do que se guarda no ficheiro

    // A chave é o número de cada um. O LinkedHashMap é um Map que mantém a ordem de registo.
    private Map<Integer, Cliente> clientes = new LinkedHashMap<>();
    private Map<Integer, Equipamento> equipamentos = new LinkedHashMap<>();
    private List<Contrato> contratos = new ArrayList<>();

    // ----- Clientes -----

    public Cliente registarCliente(String nome, String nif, String telefone, String email, String morada)
            throws OperacaoInvalidaException {
        verificarNifLivre(nif, null);
        Cliente cliente = new Cliente(nome, nif, telefone, email, morada);
        clientes.put(cliente.getNumero(), cliente);
        return cliente;
    }

    public void editarCliente(int numero, String nome, String nif, String telefone, String email, String morada)
            throws OperacaoInvalidaException {
        Cliente cliente = procurarCliente(numero);
        verificarNifLivre(nif, cliente);
        cliente.alterarDados(nome, nif, telefone, email, morada);
    }

    public void inativarCliente(int numero) throws OperacaoInvalidaException {
        procurarCliente(numero).inativar();
    }

    public void reativarCliente(int numero) throws OperacaoInvalidaException {
        procurarCliente(numero).reativar();
    }

    public Cliente procurarCliente(int numero) throws OperacaoInvalidaException {
        Cliente cliente = clientes.get(numero);
        if (cliente == null) {
            throw new OperacaoInvalidaException("Não existe nenhum cliente com o número " + numero + ".");
        }
        return cliente;
    }

    // Ao editar, o cliente pode manter o seu próprio NIF. Num registo novo, clienteAtual é null.
    public void verificarNifLivre(String nif, Cliente clienteAtual) throws OperacaoInvalidaException {
        for (Cliente cliente : clientes.values()) {
            if (cliente.getNif().equals(nif) && cliente != clienteAtual) {
                throw new OperacaoInvalidaException("Já existe um cliente com o NIF " + nif + ".");
            }
        }
    }

    // Devolve uma cópia, para ninguém alterar a coleção da empresa por fora.
    public List<Cliente> obterClientes() {
        return new ArrayList<>(clientes.values());
    }

    public List<Cliente> obterClientesAtivos() {
        List<Cliente> ativos = new ArrayList<>();
        for (Cliente cliente : clientes.values()) {
            if (cliente.estaAtivo()) {
                ativos.add(cliente);
            }
        }
        return ativos;
    }

    // ----- Equipamentos -----

    public void registarEquipamento(Equipamento equipamento) {
        equipamentos.put(equipamento.getNumero(), equipamento);
    }

    public Equipamento procurarEquipamento(int numero) throws OperacaoInvalidaException {
        Equipamento equipamento = equipamentos.get(numero);
        if (equipamento == null) {
            throw new OperacaoInvalidaException("Não existe nenhum equipamento com o número " + numero + ".");
        }
        return equipamento;
    }

    public List<Equipamento> obterEquipamentos() {
        return new ArrayList<>(equipamentos.values());
    }

    public List<Equipamento> obterEquipamentosPorEstado(String estado) {
        List<Equipamento> encontrados = new ArrayList<>();
        for (Equipamento equipamento : equipamentos.values()) {
            if (equipamento.getEstado().equals(estado)) {
                encontrados.add(equipamento);
            }
        }
        return encontrados;
    }

    // A chave é a categoria e o valor é a lista dos equipamentos disponíveis dessa categoria.
    public Map<String, List<Equipamento>> obterDisponiveisPorCategoria() {
        Map<String, List<Equipamento>> disponiveis = new LinkedHashMap<>();
        for (Equipamento equipamento : obterEquipamentosPorEstado(Equipamento.DISPONIVEL)) {
            String categoria = equipamento.getCategoria();
            if (!disponiveis.containsKey(categoria)) {
                disponiveis.put(categoria, new ArrayList<>());
            }
            disponiveis.get(categoria).add(equipamento);
        }
        return disponiveis;
    }

    // ----- Contratos -----

    public Contrato criarContrato(int numeroCliente, int numeroEquipamento, LocalDate dataInicio, LocalDate dataFim,
                                  double km, boolean comOperador) throws OperacaoInvalidaException {
        Cliente cliente = procurarCliente(numeroCliente);
        Equipamento equipamento = procurarEquipamento(numeroEquipamento);
        Contrato contrato = new Contrato(cliente, equipamento, dataInicio, dataFim, km, comOperador);
        contratos.add(contrato);
        return contrato;
    }

    public void terminarContrato(int numero) throws OperacaoInvalidaException {
        procurarContrato(numero).terminar();
    }

    public Contrato procurarContrato(int numero) throws OperacaoInvalidaException {
        for (Contrato contrato : contratos) {
            if (contrato.getNumero() == numero) {
                return contrato;
            }
        }
        throw new OperacaoInvalidaException("Não existe nenhum contrato com o número " + numero + ".");
    }

    public List<Contrato> obterContratos() {
        return new ArrayList<>(contratos);
    }

    public List<Contrato> obterContratosAtivos() {
        List<Contrato> ativos = new ArrayList<>();
        for (Contrato contrato : contratos) {
            if (contrato.estaAtivo()) {
                ativos.add(contrato);
            }
        }
        return ativos;
    }

    // Os contadores são static e não vão para o ficheiro, por isso acertam-se depois de o ler.
    public void continuarNumeracao() {
        for (Cliente cliente : clientes.values()) {
            Cliente.continuarDepoisDe(cliente.getNumero());
        }
        for (Equipamento equipamento : equipamentos.values()) {
            Equipamento.continuarDepoisDe(equipamento.getNumero());
        }
        for (Contrato contrato : contratos) {
            Contrato.continuarDepoisDe(contrato.getNumero());
        }
    }

    // ----- Consultas -----

    // O histórico inclui os contratos ativos e os terminados.
    public List<Contrato> obterHistoricoCliente(Cliente cliente) {
        List<Contrato> historico = new ArrayList<>();
        for (Contrato contrato : contratos) {
            if (contrato.getCliente() == cliente) {
                historico.add(contrato);
            }
        }
        return historico;
    }

    public List<Contrato> obterHistoricoEquipamento(Equipamento equipamento) {
        List<Contrato> historico = new ArrayList<>();
        for (Contrato contrato : contratos) {
            if (contrato.getEquipamento() == equipamento) {
                historico.add(contrato);
            }
        }
        return historico;
    }

    // A chave é a subcategoria. Só contam os contratos ativos: ao terminar, a caução deixa de estar depositada.
    public Map<String, Double> calcularCaucoesPorTipo() {
        Map<String, Double> caucoes = new LinkedHashMap<>();
        for (Contrato contrato : obterContratosAtivos()) {
            String tipo = contrato.getEquipamento().getSubcategoria();
            double total = contrato.getCaucao();
            if (caucoes.containsKey(tipo)) {
                total = total + caucoes.get(tipo);
            }
            caucoes.put(tipo, total);
        }
        return caucoes;
    }
}
