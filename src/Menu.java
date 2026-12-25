/** Parte comum a todos os menus: mostrar as opções, executar a escolhida e repetir até sair. */
public abstract class Menu {

    private String titulo;
    private String[] opcoes;
    private String textoSaida;
    private Consola consola;

    public Menu(String titulo, String[] opcoes, String textoSaida, Consola consola) {
        this.titulo = titulo;
        this.opcoes = opcoes;
        this.textoSaida = textoSaida;
        this.consola = consola;
    }

    // Um erro numa operação é mostrado aqui e o menu continua a funcionar.
    public void mostrar() {
        int opcao;
        do {
            opcao = consola.escolherOpcao(titulo, opcoes, textoSaida);
            try {
                executar(opcao);
            } catch (OperacaoInvalidaException erro) {
                consola.mostrarErro(erro.getMessage());
            }
        } while (opcao != 0);
    }

    protected abstract void executar(int opcao) throws OperacaoInvalidaException;
}
