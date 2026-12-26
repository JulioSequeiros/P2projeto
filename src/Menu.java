/** Parte comum a todos os menus: mostrar as opções, executar a escolhida e repetir até sair. */
public abstract class Menu {

    private String titulo;
    private String[] opcoes;
    private String textoSaida;
    private AlugaMais empresa;
    private Consola consola;

    public Menu(String titulo, String[] opcoes, String textoSaida, AlugaMais empresa, Consola consola) {
        this.titulo = titulo;
        this.opcoes = opcoes;
        this.textoSaida = textoSaida;
        this.empresa = empresa;
        this.consola = consola;
    }

    // Guarda os dados depois de cada operação. Um erro é mostrado aqui e o menu continua a funcionar.
    public void mostrar() {
        int opcao;
        do {
            opcao = consola.escolherOpcao(titulo, opcoes, textoSaida);
            try {
                executar(opcao);
                Armazenamento.guardar(empresa);
            } catch (OperacaoInvalidaException erro) {
                consola.mostrarErro(erro.getMessage());
            }
        } while (opcao != 0);
    }

    protected abstract void executar(int opcao) throws OperacaoInvalidaException;
}
