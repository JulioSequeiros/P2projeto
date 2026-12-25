import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Color;
import javax.swing.JButton;

/** Botão grande da página inicial, com o nome da página, um número e uma explicação. */
public class Cartao extends JButton {

    private static final Dimension TAMANHO = new Dimension(270, 230);
    private static final int CANTO = 18;

    // Altura a que fica cada parte, a contar do topo do cartão.
    private static final int Y_TITULO = 44;
    private static final int Y_TRACO = 58;
    private static final int Y_NUMERO = 126;
    private static final int Y_LEGENDA = 152;
    private static final int Y_EXPLICACAO = 196;
    private static final int LARGURA_TRACO = 48;
    private static final int ALTURA_TRACO = 4;

    private String explicacao;
    private String singular;
    private String plural;
    private int numero;

    public Cartao(String titulo, String singular, String plural, String explicacao) {
        super(titulo);
        this.singular = singular;
        this.plural = plural;
        this.explicacao = explicacao;
        setPreferredSize(TAMANHO);
        setMinimumSize(TAMANHO); // para não encolher quando a janela é baixa
        setContentAreaFilled(false); // o fundo e o contorno são desenhados aqui
        setBorderPainted(false);
    }

    public void mostrarNumero(int numero) {
        this.numero = numero;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics original) {
        Graphics2D desenho = Estilo.criarDesenho(original);
        int largura = getWidth() - 1;
        int altura = getHeight() - 1;
        // O contorno fica amarelo com o rato por cima e no último cartão usado, com o rato ou com o teclado.
        Color contorno = Estilo.LINHA;
        if (getModel().isRollover() || isFocusOwner()) {
            contorno = Estilo.AMARELO;
        }
        desenho.setColor(contorno);
        desenho.fillRoundRect(0, 0, largura, altura, CANTO, CANTO);
        desenho.setColor(Color.WHITE);
        desenho.fillRoundRect(2, 2, largura - 4, altura - 4, CANTO, CANTO);
        desenho.setColor(Estilo.AMARELO);
        desenho.fillRect((largura - LARGURA_TRACO) / 2, Y_TRACO, LARGURA_TRACO, ALTURA_TRACO);

        String legenda = plural;
        if (numero == 1) {
            legenda = singular;
        }
        escrever(desenho, getText(), Estilo.criarNegrito(22), Estilo.AZUL, Y_TITULO);
        escrever(desenho, String.valueOf(numero), Estilo.criarNegrito(52), Estilo.AZUL, Y_NUMERO);
        escrever(desenho, legenda, Estilo.criarNegrito(14), Estilo.AZUL, Y_LEGENDA);
        escrever(desenho, explicacao, Estilo.criarLetra(13), Estilo.TEXTO_SUAVE, Y_EXPLICACAO);
        desenho.dispose();
    }

    // Escreve um texto ao centro do cartão.
    private void escrever(Graphics2D desenho, String texto, Font letra, Color cor, int y) {
        desenho.setFont(letra);
        desenho.setColor(cor);
        desenho.drawString(texto, (getWidth() - desenho.getFontMetrics().stringWidth(texto)) / 2, y);
    }
}
