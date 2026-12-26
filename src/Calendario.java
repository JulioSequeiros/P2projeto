import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;

/** Calendário de um mês, que aparece por baixo de um campo e escreve nele o dia escolhido. */
public class Calendario extends JPopupMenu implements ActionListener {

    private static final String ANTERIOR = "<";
    private static final String SEGUINTE = ">";
    private static final String[] MESES = {"Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho", "Julho",
            "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"};
    private static final String[] DIAS_SEMANA = {"Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom"};
    private static final int LUGARES = 42; // 6 semanas, o máximo que um mês pode ocupar
    private static final int MARGEM = 8;

    private JTextField campo;
    private JLabel titulo = new JLabel("", JLabel.CENTER);
    private JPanel dias = new JPanel(new GridLayout(0, DIAS_SEMANA.length, 2, 2));
    private LocalDate primeiroDia; // dia 1 do mês que está à vista
    private LocalDate escolhido; // null se o campo não tiver uma data válida

    public Calendario(JTextField campo) {
        this.campo = campo;
        setFocusable(false); // para se poder escrever no campo com o calendário aberto
        titulo.setFont(Estilo.criarNegrito(14));
        titulo.setForeground(Estilo.AZUL);
        dias.setOpaque(false);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(criarBotaoMes(ANTERIOR), BorderLayout.WEST);
        topo.add(titulo, BorderLayout.CENTER);
        topo.add(criarBotaoMes(SEGUINTE), BorderLayout.EAST);

        JPanel conteudo = new JPanel(new BorderLayout(0, MARGEM));
        conteudo.setBackground(Color.WHITE);
        conteudo.setBorder(BorderFactory.createEmptyBorder(MARGEM, MARGEM, MARGEM, MARGEM));
        conteudo.add(topo, BorderLayout.NORTH);
        conteudo.add(dias, BorderLayout.CENTER);
        add(conteudo);
    }

    private Botao criarBotaoMes(String comando) {
        Botao botao = new Botao(comando);
        botao.setFocusable(false); // o cursor fica no campo
        botao.addActionListener(this);
        return botao;
    }

    // Abre no mês da data que está no campo. Se não houver uma data válida, abre no mês atual.
    public void abrir() {
        try {
            escolhido = Conversao.converterData(campo.getText());
            primeiroDia = escolhido.withDayOfMonth(1);
        } catch (OperacaoInvalidaException erro) {
            escolhido = null;
            primeiroDia = LocalDate.now().withDayOfMonth(1);
        }
        mostrarMes();
        show(campo, 0, campo.getHeight());
    }

    @Override
    public void actionPerformed(ActionEvent evento) {
        String comando = evento.getActionCommand();
        if (comando.equals(ANTERIOR)) {
            primeiroDia = primeiroDia.minusMonths(1);
            mostrarMes();
        } else if (comando.equals(SEGUINTE)) {
            primeiroDia = primeiroDia.plusMonths(1);
            mostrarMes();
        } else {
            LocalDate dia = primeiroDia.withDayOfMonth(Integer.parseInt(comando)); // o comando é o número do dia
            campo.setText(Formatacao.formatarData(dia));
            setVisible(false);
            campo.requestFocusInWindow();
        }
    }

    private void mostrarMes() {
        titulo.setText(MESES[primeiroDia.getMonthValue() - 1] + " de " + primeiroDia.getYear());
        dias.removeAll();
        for (String nome : DIAS_SEMANA) {
            dias.add(criarTexto(nome));
        }
        int vazios = primeiroDia.getDayOfWeek().getValue() - 1; // segunda-feira é 1
        for (int lugar = 0; lugar < LUGARES; lugar++) {
            int dia = lugar - vazios + 1;
            if (dia >= 1 && dia <= primeiroDia.lengthOfMonth()) {
                dias.add(criarBotaoDia(primeiroDia.withDayOfMonth(dia)));
            } else {
                dias.add(criarTexto(""));
            }
        }
        dias.revalidate();
        dias.repaint();
    }

    private JLabel criarTexto(String texto) {
        JLabel etiqueta = new JLabel(texto, JLabel.CENTER);
        etiqueta.setForeground(Estilo.TEXTO_SUAVE);
        return etiqueta;
    }

    // O dia escolhido fica a amarelo e o dia de hoje fica com um contorno.
    private JButton criarBotaoDia(LocalDate dia) {
        JButton botao = new JButton(String.valueOf(dia.getDayOfMonth()));
        botao.setFocusable(false);
        botao.setContentAreaFilled(false); // para se ver a cor de fundo
        botao.setOpaque(true);
        botao.setBackground(Color.WHITE);
        botao.setForeground(Estilo.AZUL);
        botao.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        if (dia.equals(LocalDate.now())) {
            botao.setBorder(BorderFactory.createLineBorder(Estilo.AZUL_CLARO));
        }
        if (dia.equals(escolhido)) {
            botao.setBackground(Estilo.AMARELO);
        }
        botao.addActionListener(this);
        return botao;
    }
}
