import java.time.LocalDate;
import java.util.Scanner;

/** Lê e escreve na consola. Repete a pergunta até a resposta ser válida. */
public class Consola {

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
                return Conversao.converterInteiro(lerLinha(campo));
            } catch (OperacaoInvalidaException erro) {
                mostrarErro(erro.getMessage());
            }
        }
    }

    private double lerDecimal(String campo) {
        while (true) {
            try {
                return Conversao.converterDecimal(lerLinha(campo));
            } catch (OperacaoInvalidaException erro) {
                mostrarErro(erro.getMessage());
            }
        }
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
            try {
                return Conversao.converterData(lerLinha(campo + " (dd/mm/aaaa)"));
            } catch (OperacaoInvalidaException erro) {
                mostrarErro(erro.getMessage());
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
