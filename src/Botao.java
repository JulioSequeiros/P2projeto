import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;

/** Botão com as cores do logotipo. Em destaque fica amarelo; os outros ficam azuis. */
public class Botao extends JButton {

    private static final int CANTO = 12;

    private boolean destaque;

    public Botao(String texto) {
        super(texto);
        setFont(Estilo.criarNegrito(13));
        setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16)); // espaço à volta do texto
        setContentAreaFilled(false); // o fundo é desenhado aqui
        setFocusPainted(false);
        setOpaque(false); // para se ver o fundo da janela nos cantos redondos
        setDestaque(false);
    }

    public void setDestaque(boolean destaque) {
        this.destaque = destaque;
        if (destaque) {
            setForeground(Estilo.AZUL);
        } else {
            setForeground(Color.WHITE);
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics original) {
        Color fundo = Estilo.AZUL_CLARO;
        Color contorno = Estilo.AMARELO;
        if (destaque) {
            fundo = Estilo.AMARELO;
            contorno = Color.WHITE;
        }
        Graphics2D desenho = Estilo.criarDesenho(original);
        desenho.setColor(fundo);
        desenho.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, CANTO, CANTO);
        // O contorno aparece com o rato por cima e no último botão usado, com o rato ou com o teclado.
        if (getModel().isRollover() || isFocusOwner()) {
            desenho.setColor(contorno);
            desenho.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, CANTO, CANTO);
        }
        desenho.dispose();
        super.paintComponent(original); // escreve o texto por cima do fundo
    }
}
