import java.time.DateTimeException;
import java.time.LocalDate;

/** Converte o texto escrito pelo utilizador em números e datas. É usada na consola e nas janelas. */
public class Conversao {

    // Algarismos e, opcionalmente, vírgula ou ponto com 1 ou 2 casas decimais.
    private static final String FORMATO_DECIMAL = "[0-9]+([.,][0-9]{1,2})?";

    // Dia/mês/ano, com o ano escrito com 4 algarismos (a partir de 1000).
    private static final String FORMATO_DATA = "[0-9]{1,2}/[0-9]{1,2}/[1-9][0-9]{3}";

    public static int converterInteiro(String texto) throws OperacaoInvalidaException {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException erro) {
            throw new OperacaoInvalidaException("Escreva um número inteiro.");
        }
    }

    // O formato recusa "1.000", que o Java leria como 1 em vez de mil.
    public static double converterDecimal(String texto) throws OperacaoInvalidaException {
        String numero = texto.trim();
        if (!numero.matches(FORMATO_DECIMAL)) {
            throw new OperacaoInvalidaException("Escreva um número sem sinal, sem separar os milhares"
                    + " e com até 2 casas decimais (ex.: 1500,50).");
        }
        return Double.parseDouble(numero.replace(',', '.'));
    }

    public static LocalDate converterData(String texto) throws OperacaoInvalidaException {
        String data = texto.trim();
        if (!data.matches(FORMATO_DATA)) {
            throw new OperacaoInvalidaException("Escreva a data no formato dia/mês/ano, por exemplo 05/01/2027.");
        }
        String[] partes = data.split("/");
        try {
            return LocalDate.of(Integer.parseInt(partes[2]), Integer.parseInt(partes[1]), Integer.parseInt(partes[0]));
        } catch (DateTimeException erro) {
            throw new OperacaoInvalidaException("Essa data não existe no calendário.");
        }
    }
}
