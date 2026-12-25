import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Primeira página da aplicação: o logotipo, um cartão para cada separador e o botão de exportar. */
public class PaginaInicial extends JPanel {

    private static final int ESPACO = 24;

    private AlugaMais empresa;
    private Cartao clientes = new Cartao(JanelaPrincipal.CLIENTES, "cliente ativo", "clientes ativos",
            "Registar, editar e ver contratos");
    private Cartao equipamentos = new Cartao(JanelaPrincipal.EQUIPAMENTOS, "equipamento disponível",
            "equipamentos disponíveis",
            "Registar, editar e manutenção");
    private Cartao contratos = new Cartao(JanelaPrincipal.CONTRATOS, "contrato em curso", "contratos em curso",
            "Criar, terminar e simular custos");

    // Quem trata dos cliques é a janela, que é quem sabe mudar de página.
    public PaginaInicial(AlugaMais empresa, ActionListener janela) {
        super(new BorderLayout());
        this.empresa = empresa;
        setBackground(Estilo.FUNDO);
        add(criarTopo(), BorderLayout.NORTH);

        JPanel cartoes = new JPanel(new FlowLayout(FlowLayout.CENTER, ESPACO, 0));
        cartoes.setOpaque(false);
        for (Cartao cartao : new Cartao[]{clientes, equipamentos, contratos}) {
            cartao.addActionListener(janela);
            cartoes.add(cartao);
        }
        JPanel centro = new JPanel(new GridBagLayout()); // põe os cartões a meio da página
        centro.setOpaque(false);
        centro.add(cartoes);
        add(centro, BorderLayout.CENTER);

        Botao exportar = new Botao(JanelaPrincipal.EXPORTAR);
        exportar.addActionListener(janela);
        JPanel fundo = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, ESPACO));
        fundo.setOpaque(false);
        fundo.add(exportar);
        add(fundo, BorderLayout.SOUTH);
    }

    private JPanel criarTopo() {
        JPanel linhaLogotipo = new JPanel();
        linhaLogotipo.setOpaque(false);
        linhaLogotipo.add(new Logotipo(84, Color.WHITE));

        JLabel frase = new JLabel("Aluguer de equipamentos para construção", JLabel.CENTER);
        frase.setFont(Estilo.criarLetra(17));
        frase.setForeground(Color.WHITE);

        JPanel topo = new JPanel(new BorderLayout());
        topo.setBackground(Estilo.AZUL);
        topo.setBorder(BorderFactory.createEmptyBorder(ESPACO, 0, ESPACO, 0));
        topo.add(linhaLogotipo, BorderLayout.CENTER);
        topo.add(frase, BorderLayout.SOUTH);
        return topo;
    }

    public void atualizar() {
        clientes.mostrarNumero(empresa.obterClientesAtivos().size());
        equipamentos.mostrarNumero(empresa.obterEquipamentosPorEstado(Equipamento.DISPONIVEL).size());
        contratos.mostrarNumero(empresa.obterContratosAtivos().size());
    }
}
