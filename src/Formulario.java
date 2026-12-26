import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.MenuSelectionManager;

/** Parte comum aos formulários: os campos, a mensagem de erro e os botões OK e Cancelar. */
public abstract class Formulario extends JPanel implements ActionListener {

    private static final String OK = "OK";
    private static final String CANCELAR = "Cancelar";
    private static final int COLUNAS = 2; // o nome do campo e o sítio onde se escreve
    private static final int ESPACO = 8;
    private static final int MARGEM = 16;
    private static final int LARGURA_TEXTO = 25;
    private static final int LARGURA_MENSAGEM = 40;
    private static final int LINHAS_MENSAGEM = 3; // espaço guardado para o erro, para a janela não mudar de tamanho

    private String titulo;
    private JPanel campos = new JPanel(new GridLayout(0, COLUNAS, ESPACO, ESPACO));
    private JTextArea mensagem = new JTextArea(LINHAS_MENSAGEM, LARGURA_MENSAGEM);
    private Botao botaoOk = criarBotao(OK);
    private JDialog janela;
    private boolean guardado = false;

    public Formulario(String titulo) {
        super(new BorderLayout(ESPACO, ESPACO));
        this.titulo = titulo;
        setBorder(BorderFactory.createEmptyBorder(MARGEM, MARGEM, MARGEM, MARGEM));

        // Um JTextArea parte as mensagens compridas em duas linhas, o que um JLabel não faz.
        mensagem.setFont(Estilo.criarNegrito(13));
        mensagem.setForeground(Estilo.VERMELHO);
        mensagem.setOpaque(false);
        mensagem.setEditable(false);
        mensagem.setFocusable(false);
        mensagem.setLineWrap(true);
        mensagem.setWrapStyleWord(true);

        botaoOk.setDestaque(true);
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, ESPACO, 0));
        botoes.add(botaoOk);
        botoes.add(criarBotao(CANCELAR));

        add(campos, BorderLayout.NORTH);
        add(mensagem, BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);
    }

    private Botao criarBotao(String comando) {
        Botao botao = new Botao(comando);
        botao.addActionListener(this);
        return botao;
    }

    // Só volta daqui quando a janela fecha. Devolve false se o utilizador cancelar.
    public boolean mostrar(Component pai) {
        janela = new JDialog(JOptionPane.getFrameForComponent(pai), titulo, true); // true: bloqueia a de trás
        janela.setContentPane(this);
        janela.getRootPane().setDefaultButton(botaoOk); // Enter faz o mesmo que OK
        janela.getRootPane().registerKeyboardAction(this, CANCELAR,
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        janela.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        janela.setResizable(false);
        janela.pack();
        janela.setLocationRelativeTo(pai);
        janela.setVisible(true);
        return guardado;
    }

    // Se houver um erro, a janela fica aberta com a mensagem e com o que já estava escrito.
    @Override
    public void actionPerformed(ActionEvent evento) {
        if (evento.getActionCommand().equals(CANCELAR)) {
            cancelar();
            return;
        }
        MenuSelectionManager.defaultManager().clearSelectedPath(); // fecha um calendário que tenha ficado aberto
        try {
            guardar();
            guardado = true;
            janela.dispose();
        } catch (OperacaoInvalidaException erro) {
            mostrarMensagem(erro.getMessage());
        }
    }

    // Com uma lista ou um calendário aberto, Esc fecha só isso e não o formulário.
    private void cancelar() {
        MenuSelectionManager abertos = MenuSelectionManager.defaultManager();
        if (abertos.getSelectedPath().length > 0) {
            abertos.clearSelectedPath();
        } else {
            janela.dispose();
        }
    }

    public void mostrarMensagem(String texto) {
        mensagem.setText(texto);
    }

    public String getMensagem() {
        return mensagem.getText();
    }

    protected JDialog getJanela() {
        return janela;
    }

    // Lê os campos e usa-os. Lança um erro se algum estiver errado.
    protected abstract void guardar() throws OperacaoInvalidaException;

    protected JTextField adicionarTexto(String nome) {
        JTextField campo = new JTextField(LARGURA_TEXTO);
        adicionar(nome, campo);
        return campo;
    }

    protected CampoData adicionarData(String nome) {
        CampoData campo = new CampoData();
        adicionar(nome, campo);
        return campo;
    }

    // Para um formulário sem campos: uma explicação e, por baixo, os componentes lado a lado.
    protected void adicionarLadoALado(String explicacao, JComponent[] componentes) {
        JPanel linha = new JPanel(new GridLayout(1, 0, ESPACO, 0));
        for (JComponent componente : componentes) {
            linha.add(componente);
        }
        campos.setLayout(new BorderLayout(0, ESPACO));
        campos.add(new JLabel(explicacao), BorderLayout.NORTH);
        campos.add(linha, BorderLayout.CENTER);
    }

    protected void adicionar(String nome, JComponent campo) {
        campo.setName(nome); // para as mensagens de erro dizerem qual é o campo
        campos.add(new JLabel(nome));
        campos.add(campo);
    }

    // ----- Leitura dos campos: devolvem o valor já validado ou lançam um erro -----

    protected String lerTexto(JTextField campo) throws OperacaoInvalidaException {
        return Validacao.validarTexto(campo.getText(), campo.getName());
    }

    protected int lerInteiro(JTextField campo) throws OperacaoInvalidaException {
        try {
            return Conversao.converterInteiro(campo.getText());
        } catch (OperacaoInvalidaException erro) {
            throw criarErro(campo, erro);
        }
    }

    protected double lerPositivo(JTextField campo) throws OperacaoInvalidaException {
        return Validacao.validarPositivo(lerDecimal(campo), campo.getName());
    }

    protected double lerNaoNegativo(JTextField campo) throws OperacaoInvalidaException {
        return Validacao.validarNaoNegativo(lerDecimal(campo), campo.getName());
    }

    protected LocalDate lerData(JTextField campo) throws OperacaoInvalidaException {
        try {
            return Conversao.converterData(campo.getText());
        } catch (OperacaoInvalidaException erro) {
            throw criarErro(campo, erro);
        }
    }

    // Junta o nome do campo à mensagem, para se saber qual está errado.
    private OperacaoInvalidaException criarErro(JTextField campo, OperacaoInvalidaException erro) {
        return new OperacaoInvalidaException(campo.getName() + ": " + erro.getMessage());
    }

    private double lerDecimal(JTextField campo) throws OperacaoInvalidaException {
        try {
            return Conversao.converterDecimal(campo.getText());
        } catch (OperacaoInvalidaException erro) {
            throw criarErro(campo, erro);
        }
    }
}
