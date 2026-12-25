import java.time.LocalDate;

/** Validações usadas por várias classes. Devolvem o valor já validado ou lançam um erro. */
public class Validacao {

    private static final int ALGARISMOS_NIF = 9;
    private static final int ANO_MINIMO = 1900;
    // Antes e depois do @ tem de haver texto, e no fim um ponto e pelo menos 2 letras.
    private static final String FORMATO_EMAIL = "[A-Za-z0-9_%+-]+([.][A-Za-z0-9_%+-]+)*"
            + "@([A-Za-z0-9][A-Za-z0-9-]*[.])+[A-Za-z]{2,}";

    public static final String MENSAGEM_NIF_LETRAS = "O NIF só pode ter algarismos, sem letras nem espaços.";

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
        if (nif != null && !soTemAlgarismos(nif)) {
            throw new OperacaoInvalidaException(MENSAGEM_NIF_LETRAS);
        }
        if (nif == null || nif.length() != ALGARISMOS_NIF) {
            throw new OperacaoInvalidaException("O NIF tem de ter " + ALGARISMOS_NIF + " algarismos.");
        }
        return nif;
    }

    public static boolean soTemAlgarismos(String texto) {
        for (char caracter : texto.toCharArray()) {
            if (caracter < '0' || caracter > '9') {
                return false;
            }
        }
        return true;
    }

    public static String validarEmail(String email) throws OperacaoInvalidaException {
        String emailSemEspacos = validarTexto(email, "email");
        if (!emailSemEspacos.matches(FORMATO_EMAIL)) {
            throw new OperacaoInvalidaException("O email não é válido. Exemplo: nome@empresa.pt");
        }
        return emailSemEspacos;
    }
}
