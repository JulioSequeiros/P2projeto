import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

/** Parte comum aos separadores: a pesquisa, a tabela, os botões ao lado e o que acontece quando se clica neles. */
public abstract class Painel extends JPanel implements ActionListener {

    protected static final String PESQUISAR = "Pesquisar";
    protected static final String MOSTRAR_TODOS = "Mostrar todos";

    private static final Dimension TAMANHO_CAIXA = new Dimension(900, 200);
    private static final int LARGURA_PESQUISA = 20;
    private static final int ESPACO = 10;

    private JanelaPrincipal janela;
    private Tabela tabela;
    private JLabel cabecalho = new JLabel();
    private JPanel barraPesquisa = new JPanel(new FlowLayout(FlowLayout.LEFT, ESPACO, 0));
    private JTextField campoPesquisa = new JTextField(LARGURA_PESQUISA);
    private String pesquisado = ""; // só muda ao pesquisar, e não enquanto se escreve

    public Painel(String[] colunas, String[] comandos, JanelaPrincipal janela) {
        super(new BorderLayout());
        this.janela = janela;
        this.tabela = new Tabela(colunas);
        JPanel lista = new JPanel(new BorderLayout());
        lista.add(criarTopo(), BorderLayout.NORTH);
        lista.add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(lista, BorderLayout.CENTER);
        add(criarColunaBotoes(comandos), BorderLayout.EAST);
    }

    private JPanel criarTopo() {
        campoPesquisa.setActionCommand(PESQUISAR); // carregar em Enter faz o mesmo que o botão
        campoPesquisa.addActionListener(this);
        barraPesquisa.setOpaque(false);
        barraPesquisa.add(campoPesquisa);
        barraPesquisa.add(criarBotao(PESQUISAR));
        barraPesquisa.add(criarBotao(MOSTRAR_TODOS));

        cabecalho.setFont(Estilo.criarNegrito(16));
        cabecalho.setForeground(Estilo.AZUL);
        cabecalho.setBorder(BorderFactory.createEmptyBorder(0, ESPACO, 0, ESPACO));

        JPanel topo = new JPanel(new BorderLayout(0, ESPACO));
        topo.setBackground(Estilo.FUNDO);
        topo.setBorder(BorderFactory.createEmptyBorder(ESPACO, 0, ESPACO, 0));
        topo.add(cabecalho, BorderLayout.NORTH);
        topo.add(barraPesquisa, BorderLayout.CENTER);
        return topo;
    }

    // O primeiro botão é o mais usado, por isso fica em destaque.
    private JPanel criarColunaBotoes(String[] comandos) {
        JPanel botoes = new JPanel(new GridLayout(0, 1, 0, ESPACO));
        botoes.setOpaque(false);
        for (String comando : comandos) {
            Botao botao = criarBotao(comando);
            botao.setDestaque(comando.equals(comandos[0]));
            botoes.add(botao);
        }
        JPanel coluna = new JPanel(new BorderLayout());
        coluna.setBackground(Estilo.AZUL);
        coluna.setBorder(BorderFactory.createEmptyBorder(ESPACO, ESPACO, ESPACO, ESPACO));
        coluna.add(botoes, BorderLayout.NORTH); // no topo, para os botões não esticarem
        return coluna;
    }

    private Botao criarBotao(String comando) {
        Botao botao = new Botao(comando);
        botao.addActionListener(this);
        return botao;
    }

    // Para um separador juntar um filtro seu ao lado da pesquisa.
    protected void adicionarFiltro(JComponent filtro) {
        barraPesquisa.add(filtro);
    }

    protected JanelaPrincipal getJanela() {
        return janela;
    }

    // O Java chama este método sempre que se clica num botão. O comando é o texto do botão, se não se escolher outro.
    @Override
    public void actionPerformed(ActionEvent evento) {
        String comando = evento.getActionCommand();
        try {
            if (comando.equals(MOSTRAR_TODOS)) {
                limparFiltros();
            } else if (comando.equals(PESQUISAR)) {
                pesquisado = campoPesquisa.getText().trim().toLowerCase();
            } else {
                executar(comando);
                janela.guardarDados(); // guarda logo, sem ser preciso pedir
            }
        } catch (OperacaoInvalidaException erro) {
            Dialogo.mostrarErro(this, erro.getMessage());
        }
        janela.atualizar();
    }

    protected abstract void executar(String comando) throws OperacaoInvalidaException;

    // Volta a preencher a tabela com os dados da empresa.
    public abstract void atualizar();

    // Os separadores com outros filtros também os limpam. Depois é preciso chamar atualizar().
    public void limparFiltros() {
        campoPesquisa.setText("");
        pesquisado = "";
    }

    // Mostra só as linhas que têm o texto pesquisado e, no cabeçalho, quantas são.
    protected void mostrarLinhas(String nome, List<String[]> linhas) {
        List<String[]> encontradas = new ArrayList<>();
        for (String[] linha : linhas) {
            if (passaNaPesquisa(linha)) {
                encontradas.add(linha);
            }
        }
        tabela.mostrarLinhas(encontradas);

        String quantidade = String.valueOf(encontradas.size());
        if (encontradas.size() < linhas.size()) {
            quantidade = quantidade + " de " + linhas.size();
        }
        cabecalho.setText(nome + " (" + quantidade + ")");
    }

    // Procura em todas as colunas, sem distinguir maiúsculas. Com a pesquisa vazia, passam todas as linhas.
    private boolean passaNaPesquisa(String[] linha) {
        return String.join(" ", linha).toLowerCase().contains(pesquisado);
    }

    protected int obterNumeroEscolhido() throws OperacaoInvalidaException {
        return tabela.obterNumeroEscolhido();
    }

    protected void mostrarHistorico(String titulo, List<Contrato> historico) {
        if (historico.isEmpty()) {
            Dialogo.mostrar(this, titulo, "Sem alugueres até agora.");
        } else {
            Dialogo.mostrar(this, titulo, criarCaixa(new TabelaContratos(historico)));
        }
    }

    // Põe uma tabela numa caixa com barras de deslocamento, para mostrar numa janela à parte.
    private JScrollPane criarCaixa(Tabela tabelaExtra) {
        JScrollPane caixa = new JScrollPane(tabelaExtra);
        caixa.setPreferredSize(TAMANHO_CAIXA);
        return caixa;
    }
}
