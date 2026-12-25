import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.util.List;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Tabela só de leitura. A primeira coluna tem sempre o número do cliente, do equipamento ou do contrato. */
public class Tabela extends JTable {

    private static final int COLUNA_NUMERO = 0;
    private static final int LARGURA_NUMERO = 70;
    private static final int LARGURA_MAXIMA = 200; // para um texto comprido não apertar as outras colunas
    private static final int MARGEM = 12;
    private static final int ALTURA_LINHA = 28;
    private static final int NENHUMA = -1; // o valor que o JTable usa quando não há linha escolhida

    private DefaultTableModel dados;

    public Tabela(String[] colunas) {
        this.dados = new DefaultTableModel(colunas, 0);
        setModel(dados);
        setDefaultEditor(Object.class, null); // não deixa escrever nas células
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        getTableHeader().setReorderingAllowed(false);
        getColumnModel().getColumn(COLUNA_NUMERO).setMaxWidth(LARGURA_NUMERO); // deixa mais espaço para os textos
        setRowHeight(ALTURA_LINHA);
        setFillsViewportHeight(true); // o fundo fica branco até ao fim
        setGridColor(Estilo.LINHA);
        pintarCabecalho();
    }

    // O aspeto do Windows não deixa mudar a cor do cabeçalho, por isso troca-se quem o desenha.
    private void pintarCabecalho() {
        DefaultTableCellRenderer cabecalho = new DefaultTableCellRenderer();
        cabecalho.setBackground(Estilo.AZUL);
        cabecalho.setForeground(Color.WHITE);
        cabecalho.setPreferredSize(new Dimension(0, ALTURA_LINHA));
        getTableHeader().setDefaultRenderer(cabecalho);
    }

    // Substitui todas as linhas e mantém a escolha, se essa linha ainda existir.
    public void mostrarLinhas(List<String[]> linhas) {
        String numeroEscolhido = "";
        if (getSelectedRow() != NENHUMA) {
            numeroEscolhido = obterNumero(getSelectedRow());
        }
        dados.setRowCount(0);
        for (String[] linha : linhas) {
            dados.addRow(linha);
        }
        ajustarColunas();
        for (int i = 0; i < getRowCount(); i++) {
            if (obterNumero(i).equals(numeroEscolhido)) {
                setRowSelectionInterval(i, i);
            }
        }
    }

    // Dá mais espaço às colunas com textos maiores.
    private void ajustarColunas() {
        FontMetrics medidas = getFontMetrics(getFont());
        for (int coluna = 0; coluna < getColumnCount(); coluna++) {
            int largura = medidas.stringWidth(getColumnName(coluna));
            for (int linha = 0; linha < getRowCount(); linha++) {
                largura = Math.max(largura, medidas.stringWidth(getValueAt(linha, coluna).toString()));
            }
            getColumnModel().getColumn(coluna).setPreferredWidth(Math.min(largura + MARGEM, LARGURA_MAXIMA));
        }
    }

    public int obterNumeroEscolhido() throws OperacaoInvalidaException {
        if (getRowCount() == 0) {
            throw new OperacaoInvalidaException("A tabela não tem linhas para escolher.");
        }
        if (getSelectedRow() == NENHUMA) {
            throw new OperacaoInvalidaException("Escolha primeiro uma linha da tabela.");
        }
        return Integer.parseInt(obterNumero(getSelectedRow()));
    }

    private String obterNumero(int linha) {
        return getValueAt(linha, COLUNA_NUMERO).toString();
    }
}
