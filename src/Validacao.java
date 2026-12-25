import java.time.LocalDate;

/** Validações usadas por várias classes. Devolvem o valor já validado ou lançam um erro. */
public class Validacao {

    private static final int ALGARISMOS_NIF = 9;
    private static final int ANO_MINIMO = 1900;

    public static String validarTexto(String texto, String campo) throws OperacaoInvalidaException {
        if (texto == null || texto.isBlank()) {
            throw new OperacaoInvalidaException("O campo \"" + campo + "\" não pode ficar vazio.");
        }
        return texto.trim();
    }

    public static double validarPositivo(double valor, String campo) throws OperacaoInvalidaException {
        if (valor <= 0 || !Double.isFinite(valor)) {
            throw new OperacaoInvalidaException("O campo \"" + campo + "\" tem de ser um número válido maior do que zero.");
        }
        return valor;
    }

    public static double validarNaoNegativo(double valor, String campo) throws OperacaoInvalidaException {
        if (valor < 0 || !Double.isFinite(valor)) {
            throw new OperacaoInvalidaException("O campo \"" + campo + "\" tem de ser um número válido, zero ou maior.");
        }
        return valor;
    }

    public static int validarAnoFabrico(int ano) throws OperacaoInvalidaException {
        int anoAtual = LocalDate.now().getYear();
        if (ano < ANO_MINIMO || ano > anoAtual) {
            throw new OperacaoInvalidaException("O ano de fabrico tem de estar entre "
                    + ANO_MINIMO + " e " + anoAtual + ".");
        }
        return ano;
    }

    public static String validarNif(String nif) throws OperacaoInvalidaException {
        String mensagem = "O NIF tem de ter " + ALGARISMOS_NIF + " algarismos.";
        if (nif == null || nif.length() != ALGARISMOS_NIF) {
            throw new OperacaoInvalidaException(mensagem);
        }
        for (char caracter : nif.toCharArray()) {
            if (caracter < '0' || caracter > '9') {
                throw new OperacaoInvalidaException(mensagem);
            }
        }
        return nif;
    }
}
