import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Cores, letras e preparação dos desenhos, para o aspeto ser igual em todas as janelas. */
public class Estilo {

    public static final Color AZUL = new Color(31, 45, 61);
    public static final Color AZUL_CLARO = new Color(56, 75, 98);
    public static final Color AMARELO = new Color(245, 166, 35);
    public static final Color VERMELHO = new Color(190, 40, 40);
    public static final Color FUNDO = new Color(243, 245, 248);
    public static final Color LINHA = new Color(208, 214, 222);
    public static final Color TEXTO_SUAVE = new Color(90, 102, 115);

    private static final String LETRA = "Segoe UI";

    public static Font criarLetra(int tamanho) {
        return new Font(LETRA, Font.PLAIN, tamanho);
    }

    public static Font criarNegrito(int tamanho) {
        return new Font(LETRA, Font.BOLD, tamanho);
    }

    // Prepara um desenho com os contornos e as letras suaves. Usa-se uma cópia para não alterar o original.
    public static Graphics2D criarDesenho(Graphics original) {
        Graphics2D desenho = (Graphics2D) original.create();
        desenho.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        desenho.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return desenho;
    }
}
