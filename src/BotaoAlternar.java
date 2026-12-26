import java.awt.event.ActionEvent;

/** Botão que fica ligado ou desligado. Ligado fica amarelo e desligado fica azul. */
public class BotaoAlternar extends Botao {

    private boolean ligado;

    public BotaoAlternar(String texto, boolean ligado) {
        super(texto);
        setLigado(ligado);
        setDefaultCapable(false); // Enter continua a ser do botão OK; para ligar e desligar há o Espaço
    }

    public boolean estaLigado() {
        return ligado;
    }

    public void setLigado(boolean ligado) {
        this.ligado = ligado;
        setDestaque(ligado);
    }

    // O Java chama este método em cada clique. Muda primeiro, para quem é avisado já ver o valor novo.
    @Override
    protected void fireActionPerformed(ActionEvent evento) {
        setLigado(!ligado);
        super.fireActionPerformed(evento);
    }
}
