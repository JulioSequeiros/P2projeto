import java.util.NoSuchElementException;

/** Ponto de partida da aplicação "Aluga Mais". */
public class Main {

    public static void main(String[] args) {
        Consola consola = new Consola();
        if (!InstanciaUnica.reservar()) {
            consola.mostrarErro("A Aluga Mais já está aberta. Feche-a primeiro, porque os dados são os mesmos.");
            return;
        }
        try {
            new MenuPrincipal(Armazenamento.carregar(), consola).mostrar();
            consola.mostrar("Até à próxima!");
        } catch (OperacaoInvalidaException erro) {
            consola.mostrarErro(erro.getMessage());
        } catch (NoSuchElementException erro) {
            // O Scanner lança este erro se a consola for fechada a meio.
            consola.mostrar("A entrada de dados foi fechada. O programa vai terminar.");
        }
    }
}
