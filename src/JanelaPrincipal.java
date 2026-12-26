import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;

/** Janela da aplicação. Tem duas páginas: a inicial e a dos separadores, com uma parte da empresa em cada um. */
public class JanelaPrincipal extends JFrame implements ActionListener {

    public static final String CLIENTES = "Clientes";
    public static final String EQUIPAMENTOS = "Equipamentos";
    public static final String CONTRATOS = "Contratos ativos";
    public static final String EXPORTAR = "Exportar dados";

    private static final int LARGURA = 1240;
    private static final int ALTURA = 660;
    private static final Dimension TAMANHO_MINIMO = new Dimension(1080, 560); // para caberem todos os botões
    private static final int TAMANHO_ICONE = 64;
    private static final String INICIO = "Página inicial";
    private static final String SEPARADORES = "Separadores";

    private AlugaMais empresa;
    private CardLayout paginas = new CardLayout(); // mostra uma página de cada vez
    private CardLayout separadores = new CardLayout(); // e, dentro da segunda, um separador de cada vez
    private JPanel areaSeparadores = new JPanel(separadores);
    private Map<String, Painel> paineis = new LinkedHashMap<>(); // a chave é o nome do separador
    private Map<String, Botao> botoesSeparadores = new LinkedHashMap<>();
    private PaginaInicial paginaInicial;
    private PainelContratos painelContratos;

    public JanelaPrincipal(AlugaMais empresa) {
        super("Aluga Mais");
        this.empresa = empresa;
        this.paginaInicial = new PaginaInicial(empresa, this);
        this.painelContratos = new PainelContratos(empresa, this);
        juntarSeparador(CLIENTES, new PainelClientes(empresa, this));
        juntarSeparador(EQUIPAMENTOS, new PainelEquipamentos(empresa, this));
        juntarSeparador(CONTRATOS, painelContratos);

        setLayout(paginas);
        add(paginaInicial, INICIO); // a primeira a ser junta é a que aparece ao abrir
        add(criarPaginaSeparadores(), SEPARADORES);
        atualizar();

        setIconImage(Logotipo.criarIcone(TAMANHO_ICONE));
        setSize(LARGURA, ALTURA);
        setMinimumSize(TAMANHO_MINIMO);
        setLocationRelativeTo(null); // no centro do ecrã
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void juntarSeparador(String nome, Painel painel) {
        paineis.put(nome, painel);
        areaSeparadores.add(painel, nome);
        Botao botao = new Botao(nome);
        botao.addActionListener(this);
        botoesSeparadores.put(nome, botao);
    }

    private JPanel criarPaginaSeparadores() {
        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        topo.setBackground(Estilo.AZUL);
        topo.setBorder(BorderFactory.createEmptyBorder(10, 4, 10, 4));
        topo.add(criarBotaoLogotipo());
        for (Botao botao : botoesSeparadores.values()) {
            topo.add(botao);
        }
        JPanel pagina = new JPanel(new BorderLayout());
        pagina.add(topo, BorderLayout.NORTH);
        pagina.add(areaSeparadores, BorderLayout.CENTER);
        return pagina;
    }

    // Um botão sem texto nem fundo, com o logotipo lá dentro.
    private JButton criarBotaoLogotipo() {
        JButton botao = new JButton();
        botao.setLayout(new BorderLayout());
        botao.add(new Logotipo(38, Color.WHITE));
        botao.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 20));
        botao.setContentAreaFilled(false);
        botao.setFocusPainted(false);
        botao.setOpaque(false);
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botao.setToolTipText("Ir para a página inicial");
        botao.setActionCommand(INICIO);
        botao.addActionListener(this);
        return botao;
    }

    // Trata da página inicial, do logotipo e dos separadores. Os outros botões são tratados em cada painel.
    @Override
    public void actionPerformed(ActionEvent evento) {
        String comando = evento.getActionCommand();
        switch (comando) {
            case INICIO:
                paginas.show(getContentPane(), INICIO);
                break;
            case EXPORTAR:
                exportar();
                break;
            default: // o nome de um separador
                paineis.get(comando).limparFiltros();
                abrirSeparador(comando);
                break;
        }
    }

    public void abrirContratosDoCliente(Cliente cliente) {
        painelContratos.mostrarSoDoCliente(cliente);
        abrirSeparador(CONTRATOS);
    }

    // O botão do separador aberto fica em destaque.
    private void abrirSeparador(String nome) {
        for (String outro : botoesSeparadores.keySet()) {
            botoesSeparadores.get(outro).setDestaque(outro.equals(nome));
        }
        atualizar();
        separadores.show(areaSeparadores, nome);
        paginas.show(getContentPane(), SEPARADORES);
    }

    private void exportar() {
        FormularioExportar formulario = new FormularioExportar(empresa);
        if (formulario.mostrar(this)) {
            Dialogo.mostrar(this, EXPORTAR, "Dados exportados para:" + formulario.getFicheirosCriados());
        }
    }

    public void guardarDados() throws OperacaoInvalidaException {
        Armazenamento.guardar(empresa);
    }

    // Uma operação num separador pode mudar o que os outros e a página inicial mostram.
    public void atualizar() {
        paginaInicial.atualizar();
        for (Painel painel : paineis.values()) {
            painel.atualizar();
        }
    }
}
