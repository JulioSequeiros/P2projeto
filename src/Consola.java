import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Scanner;

/** Lê e escreve na consola. Repete a pergunta até a resposta ser válida. */
public class Consola {

    // Algarismos e, opcionalmente, vírgula ou ponto com 1 ou 2 casas decimais.
    private static final String FORMATO_DECIMAL = "[0-9]+([.,][0-9]{1,2})?";

    // Dia/mês/ano, com o ano escrito com 4 algarismos (a partir de 1000).
    private static final String FORMATO_DATA = "[0-9]{1,2}/[0-9]{1,2}/[1-9][0-9]{3}";

    private Scanner scanner = new Scanner(System.in);

    public void mostrar(String texto) {
        System.out.println(texto);
    }

    public void mostrarErro(String mensagem) {
        System.out.println("Erro: " + mensagem);
    }

    // Devolve o número da opção escolhida, ou 0 para sair do menu.
    public int escolherOpcao(String titulo, String[] opcoes, String textoSaida) {
        mostrar("");
        mostrar("=== " + titulo + " ===");
        for (int i = 0; i < opcoes.length; i++) {
            mostrar((i + 1) + " - " + opcoes[i]);
        }
        mostrar("0 - " + textoSaida);

        int opcao = lerInteiro("Opção");
        while (opcao < 0 || opcao > opcoes.length) {
            mostrarErro("Escolha uma opção entre 0 e " + opcoes.length + ".");
            opcao = lerInteiro("Opção");
        }
        return opcao;
    }

    public String lerTexto(String campo) {
        String texto = lerLinha(campo);
        while (texto.isEmpty()) {
            mostrarErro("Este campo não pode ficar vazio.");
            texto = lerLinha(campo);
        }
        return texto;
    }

    // Usado ao editar: se o utilizador só carregar em Enter, mantém o valor atual.
    public String lerTextoOuManter(String campo, String valorAtual) {
        String texto = lerLinha(campo + " [" + valorAtual + "]");
        if (texto.isEmpty()) {
            return valorAtual;
        }
        return texto;
    }

    public int lerInteiro(String campo) {
        while (true) {
            try {
                return Integer.parseInt(lerLinha(campo));
            } catch (NumberFormatException erro) {
                mostrarErro("Escreva um número inteiro.");
            }
        }
    }

    // O formato recusa "1.000", que o Java leria como 1 em vez de mil.
    private double lerDecimal(String campo) {
        String texto = lerLinha(campo);
        while (!texto.matches(FORMATO_DECIMAL)) {
            mostrarErro("Escreva um número sem sinal, sem separar os milhares e com até 2 casas decimais"
                    + " (ex.: 1500,50).");
            texto = lerLinha(campo);
        }
        return Double.parseDouble(texto.replace(',', '.'));
    }

    public int lerInteiroPositivo(String campo) {
        while (true) {
            try {
                int valor = lerInteiro(campo);
                Validacao.validarPositivo(valor, campo);
                return valor;
            } catch (OperacaoInvalidaException erro) {
                mostrarErro(erro.getMessage());
            }
        }
    }

    public double lerPositivo(String campo) {
        while (true) {
            try {
                return Validacao.validarPositivo(lerDecimal(campo), campo);
            } catch (OperacaoInvalidaException erro) {
                mostrarErro(erro.getMessage());
            }
        }
    }

    public double lerNaoNegativo(String campo) {
        while (true) {
            try {
                return Validacao.validarNaoNegativo(lerDecimal(campo), campo);
            } catch (OperacaoInvalidaException erro) {
                mostrarErro(erro.getMessage());
            }
        }
    }

    public LocalDate lerData(String campo) {
        while (true) {
            String texto = lerLinha(campo + " (dd/mm/aaaa)");
            if (texto.matches(FORMATO_DATA)) {
                String[] partes = texto.split("/");
                try {
                    return LocalDate.of(Integer.parseInt(partes[2]), Integer.parseInt(partes[1]),
                            Integer.parseInt(partes[0]));
                } catch (DateTimeException erro) {
                    mostrarErro("Essa data não existe no calendário.");
                }
            } else {
                mostrarErro("Escreva a data no formato dia/mês/ano, por exemplo 05/01/2027.");
            }
        }
    }

    public boolean lerSimNao(String pergunta) {
        while (true) {
            String resposta = lerLinha(pergunta + " (s/n)").toLowerCase();
            if (resposta.equals("s") || resposta.equals("sim")) {
                return true;
            }
            if (resposta.equals("n") || resposta.equals("não") || resposta.equals("nao")) {
                return false;
            }
            mostrarErro("Responda s ou n.");
        }
    }

    private String lerLinha(String campo) {
        System.out.print(campo + ": ");
        return scanner.nextLine().trim();
    }
}
