import java.io.Serializable;

/** Cliente da empresa. Nunca é apagado: fica inativo, para se manter o seu histórico. */
public class Cliente implements Serializable {

    private static final long serialVersionUID = 1L; // versão do que se guarda no ficheiro

    private static int proximoNumero = 1;

    private int numero;
    private String nome;
    private String nif;
    private String telefone;
    private String email;
    private String morada;
    private boolean ativo;

    public Cliente(String nome, String nif, String telefone, String email, String morada)
            throws OperacaoInvalidaException {
        alterarDados(nome, nif, telefone, email, morada);
        this.ativo = true;
        this.numero = proximoNumero;
        proximoNumero++;
    }

    // Valida tudo antes de guardar: se um campo estiver errado, nenhum é alterado.
    // Para editar, usar AlugaMais.editarCliente, que também verifica se o NIF é repetido.
    public void alterarDados(String nome, String nif, String telefone, String email, String morada)
            throws OperacaoInvalidaException {
        String nomeValido = Validacao.validarTexto(nome, "nome");
        String nifValido = Validacao.validarNif(nif);
        String telefoneValido = Validacao.validarTexto(telefone, "telefone");
        String emailValido = Validacao.validarEmail(email);
        String moradaValida = Validacao.validarTexto(morada, "morada");

        this.nome = nomeValido;
        this.nif = nifValido;
        this.telefone = telefoneValido;
        this.email = emailValido;
        this.morada = moradaValida;
    }

    // Depois de ler os dados do ficheiro, os números novos começam a seguir aos que já existem.
    public static void continuarDepoisDe(int numero) {
        if (numero >= proximoNumero) {
            proximoNumero = numero + 1;
        }
    }

    public void inativar() throws OperacaoInvalidaException {
        if (!ativo) {
            throw new OperacaoInvalidaException("O cliente n.º " + numero + " já está inativo.");
        }
        ativo = false;
    }

    public void reativar() throws OperacaoInvalidaException {
        if (ativo) {
            throw new OperacaoInvalidaException("O cliente n.º " + numero + " já está ativo.");
        }
        ativo = true;
    }

    public boolean estaAtivo() {
        return ativo;
    }

    public int getNumero() {
        return numero;
    }

    public String getNome() {
        return nome;
    }

    public String getNif() {
        return nif;
    }

    public String getTelefone() {
        return telefone;
    }

    public String getEmail() {
        return email;
    }

    public String getMorada() {
        return morada;
    }

    // Para listas e mensagens, por exemplo "1 - Ana".
    public String obterIdentificacao() {
        return numero + " - " + nome;
    }

    public String obterSituacao() {
        if (ativo) {
            return "Ativo";
        }
        return "Inativo";
    }

    @Override
    public String toString() {
        return "N.º " + numero + " | " + nome + " | NIF: " + nif + " | " + telefone + " | " + email
                + " | " + morada + " | " + obterSituacao();
    }
}
