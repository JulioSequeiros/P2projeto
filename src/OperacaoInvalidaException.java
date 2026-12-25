/** Erro lançado quando um dado é inválido ou uma regra da empresa não é respeitada. */
public class OperacaoInvalidaException extends Exception {

    public OperacaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
