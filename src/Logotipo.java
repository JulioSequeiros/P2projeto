import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.swing.JComponent;

/**
 * Logotipo da empresa: a cabeça de um parafuso, com a ranhura em forma de "+", e o nome ao lado.
 * É desenhado por código, por isso não precisa de ficheiros de imagem e fica nítido em qualquer tamanho.
 */
public class Logotipo extends JComponent {

    // Cantos do hexágono, num quadrado de 100 por 100.
    private static final int LADO = 100;
    private static final int[] CANTOS_X = {50, 88, 88, 50, 12, 12};
    private static final int[] CANTOS_Y = {6, 28, 72, 94, 72, 28};
    private static final int CONTORNO = 10; // arredonda os cantos

    private static final String PRIMEIRA_PALAVRA = "Aluga";
    private static final String SEGUNDA_PALAVRA = "Mais";

    private int altura;
    private Color corTexto;
    private Font letra;

    public Logotipo(int altura, Color corTexto) {
        this.altura = altura;
        this.corTexto = corTexto;
        this.letra = Estilo.criarNegrito(altura * 6 / 10);
        int larguraTexto = getFontMetrics(letra).stringWidth(PRIMEIRA_PALAVRA + SEGUNDA_PALAVRA);
        setPreferredSize(new Dimension(altura + altura / 4 + larguraTexto, altura));
    }

    // O Java chama este método quando precisa de desenhar o componente.
    @Override
    protected void paintComponent(Graphics original) {
        Graphics2D desenho = Estilo.criarDesenho(original);
        desenharSimbolo(desenho, altura);

        desenho.setFont(letra);
        int x = altura + altura / 5;
        int y = altura * 7 / 10;
        desenho.setColor(corTexto);
        desenho.drawString(PRIMEIRA_PALAVRA, x, y);
        desenho.setColor(Estilo.AMARELO);
        desenho.drawString(SEGUNDA_PALAVRA, x + desenho.getFontMetrics().stringWidth(PRIMEIRA_PALAVRA), y);
        desenho.dispose();
    }

    // Só o símbolo, para o ícone da janela.
    public static BufferedImage criarIcone(int tamanho) {
        BufferedImage imagem = new BufferedImage(tamanho, tamanho, BufferedImage.TYPE_INT_ARGB);
        Graphics2D desenho = Estilo.criarDesenho(imagem.getGraphics());
        desenharSimbolo(desenho, tamanho);
        desenho.dispose();
        return imagem;
    }

    private static void desenharSimbolo(Graphics2D original, int tamanho) {
        Graphics2D desenho = Estilo.criarDesenho(original);
        desenho.scale((double) tamanho / LADO, (double) tamanho / LADO);
        desenho.setColor(Estilo.AMARELO);
        desenho.setStroke(new BasicStroke(CONTORNO, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        desenho.fillPolygon(CANTOS_X, CANTOS_Y, CANTOS_X.length);
        desenho.drawPolygon(CANTOS_X, CANTOS_Y, CANTOS_X.length);
        desenho.setColor(Estilo.AZUL);
        desenho.fillOval(20, 20, 60, 60);
        desenho.setColor(Estilo.AMARELO);
        desenho.fillRect(43, 30, 14, 40);
        desenho.fillRect(30, 43, 40, 14);
        desenho.dispose();
    }
}
