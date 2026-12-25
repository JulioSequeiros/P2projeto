import java.util.NoSuchElementException;

/** Ponto de partida da aplicação "Aluga Mais". */
public class Main {

    public static void main(String[] args) {
        AlugaMais empresa = new AlugaMais();
        Consola consola = new Consola();
        MenuPrincipal menu = new MenuPrincipal(empresa, consola);

        try {
            menu.mostrar();
            consola.mostrar("Até à próxima!");
        } catch (NoSuchElementException erro) {
            // O Scanner lança este erro se a consola for fechada a meio.
            consola.mostrar("A entrada de dados foi fechada. O programa vai terminar.");
        }
    }
}
