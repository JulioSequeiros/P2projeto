import java.time.LocalDate;

/** Escreve valores sempre da mesma forma, no ecrã e nos ficheiros CSV. */
public class Formatacao {

    // Troca o ponto pela vírgula, para sair igual num computador em inglês.
    public static String formatarDecimal(double valor) {
        return String.format("%.2f", valor).replace('.', ',');
    }

    public static String formatarEuros(double valor) {
        return formatarDecimal(valor) + " €";
    }

    public static String formatarData(LocalDate data) {
        return String.format("%02d/%02d/%d", data.getDayOfMonth(), data.getMonthValue(), data.getYear());
    }

    public static String formatarSimNao(boolean valor) {
        if (valor) {
            return "sim";
        }
        return "não";
    }
}
