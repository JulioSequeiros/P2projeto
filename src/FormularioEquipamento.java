import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JTextField;

/** Formulário para registar um equipamento novo ou editar um que já existe. */
public class FormularioEquipamento extends Formulario {

    private AlugaMais empresa; // só é usada ao registar
    private Equipamento equipamento; // null se for um registo novo
    private String subcategoria;

    private JTextField descricao = adicionarTexto("Descrição");
    private JTextField marca = adicionarTexto("Marca");
    private JTextField modelo = adicionarTexto("Modelo");
    private JTextField anoFabrico = adicionarTexto("Ano de fabrico");
    private JTextField valorBaseDia = adicionarTexto("Valor base por dia (€)");
    private JTextField valorMercado = adicionarTexto("Valor de mercado (€)");

    // Só são criados nas subcategorias que têm estes dados.
    private JTextField potencia;
    private JComboBox<String> combustivel;
    private JTextField custoTransporteKm;
    private JTextField capacidadeCarga;
    private JCheckBox necessitaOperador;

    public FormularioEquipamento(AlugaMais empresa, String subcategoria) {
        super("Registar equipamento: " + subcategoria);
        this.empresa = empresa;
        this.subcategoria = subcategoria;
        criarCamposProprios();
    }

    public FormularioEquipamento(Equipamento equipamento) {
        super("Editar equipamento n.º " + equipamento.getNumero() + ": " + equipamento.getSubcategoria());
        this.equipamento = equipamento;
        this.subcategoria = equipamento.getSubcategoria();
        criarCamposProprios();
        preencher();
    }

    // Num registo novo ainda não há objeto, por isso compara-se o texto e não se usa instanceof.
    private void criarCamposProprios() {
        if (subcategoria.equals(FerramentaEletrica.SUBCATEGORIA)) {
            potencia = adicionarTexto("Potência (W)");
        }
        if (subcategoria.equals(MaquinaLigeira.SUBCATEGORIA) || subcategoria.equals(MaquinaPesada.SUBCATEGORIA)) {
            combustivel = new JComboBox<>(MaquinaConstrucao.COMBUSTIVEIS);
            adicionar("Combustível", combustivel);
            custoTransporteKm = adicionarTexto("Custo de transporte por KM (€)");
        }
        if (subcategoria.equals(MaquinaPesada.SUBCATEGORIA)) {
            capacidadeCarga = adicionarTexto("Capacidade de carga (kg)");
            necessitaOperador = new JCheckBox("Sim");
            adicionar("Necessita de operador", necessitaOperador);
        }
    }

    // ----- Editar: mostrar os valores atuais -----

    private void preencher() {
        descricao.setText(equipamento.getDescricao());
        marca.setText(equipamento.getMarca());
        modelo.setText(equipamento.getModelo());
        anoFabrico.setText(String.valueOf(equipamento.getAnoFabrico()));
        valorBaseDia.setText(Formatacao.formatarDecimal(equipamento.getValorBaseDia()));
        valorMercado.setText(Formatacao.formatarDecimal(equipamento.getValorMercado()));

        if (equipamento instanceof FerramentaEletrica) {
            potencia.setText(String.valueOf(((FerramentaEletrica) equipamento).getPotencia()));
        }
        if (equipamento instanceof MaquinaConstrucao) {
            MaquinaConstrucao maquina = (MaquinaConstrucao) equipamento;
            escolherCombustivel(maquina.getCombustivel());
            custoTransporteKm.setText(Formatacao.formatarDecimal(maquina.getCustoTransporteKm()));
        }
        if (equipamento instanceof MaquinaPesada) {
            capacidadeCarga.setText(Formatacao.formatarDecimal(((MaquinaPesada) equipamento).getCapacidadeCarga()));
            necessitaOperador.setSelected(equipamento.exigeOperador());
        }
    }

    // Na consola escreve-se qualquer combustível. Se não estiver na caixa, junta-se, para não ser trocado por outro.
    private void escolherCombustivel(String atual) {
        combustivel.setSelectedItem(atual);
        if (!combustivel.getSelectedItem().equals(atual)) {
            combustivel.addItem(atual);
            combustivel.setSelectedItem(atual);
        }
    }

    // ----- Guardar -----

    @Override
    protected void guardar() throws OperacaoInvalidaException {
        if (equipamento == null) {
            empresa.registarEquipamento(criarEquipamento());
        } else {
            editarEquipamento();
        }
    }

    // Os campos são lidos e validados antes de criar o equipamento. Assim, um erro não gasta um número.
    private Equipamento criarEquipamento() throws OperacaoInvalidaException {
        String textoDescricao = lerTexto(descricao);
        String textoMarca = lerTexto(marca);
        String textoModelo = lerTexto(modelo);
        int ano = lerAnoFabrico();
        double valorDia = lerPositivo(valorBaseDia);
        double mercado = lerPositivo(valorMercado);

        if (subcategoria.equals(FerramentaManual.SUBCATEGORIA)) {
            return new FerramentaManual(textoDescricao, textoMarca, textoModelo, ano, valorDia, mercado);
        }
        if (subcategoria.equals(FerramentaEletrica.SUBCATEGORIA)) {
            return new FerramentaEletrica(textoDescricao, textoMarca, textoModelo, ano, valorDia, mercado,
                    lerPotencia());
        }
        if (subcategoria.equals(MaquinaLigeira.SUBCATEGORIA)) {
            return new MaquinaLigeira(textoDescricao, textoMarca, textoModelo, ano, valorDia, mercado,
                    lerCombustivel(), lerNaoNegativo(custoTransporteKm));
        }
        return new MaquinaPesada(textoDescricao, textoMarca, textoModelo, ano, valorDia, mercado,
                lerCombustivel(), lerNaoNegativo(custoTransporteKm),
                lerNaoNegativo(capacidadeCarga), necessitaOperador.isSelected());
    }

    // Os campos comuns são lidos primeiro e só mudam no fim, depois de os próprios estarem certos.
    // Assim, um erro não deixa o equipamento meio alterado.
    private void editarEquipamento() throws OperacaoInvalidaException {
        String textoDescricao = lerTexto(descricao);
        String textoMarca = lerTexto(marca);
        String textoModelo = lerTexto(modelo);
        int ano = lerAnoFabrico();
        double valorDia = lerPositivo(valorBaseDia);
        double mercado = lerPositivo(valorMercado);
        editarDadosProprios();

        equipamento.setDescricao(textoDescricao);
        equipamento.setMarca(textoMarca);
        equipamento.setModelo(textoModelo);
        equipamento.setAnoFabrico(ano);
        equipamento.setValorBaseDia(valorDia);
        equipamento.setValorMercado(mercado);
    }

    private void editarDadosProprios() throws OperacaoInvalidaException {
        if (equipamento instanceof FerramentaEletrica) {
            ((FerramentaEletrica) equipamento).setPotencia(lerPotencia());
        } else if (equipamento instanceof MaquinaConstrucao) {
            editarMaquina((MaquinaConstrucao) equipamento);
        }
    }

    // A capacidade de carga é a última a ser lida. Se falhar, ainda nada mudou.
    private void editarMaquina(MaquinaConstrucao maquina) throws OperacaoInvalidaException {
        String textoCombustivel = lerCombustivel();
        double custoKm = lerNaoNegativo(custoTransporteKm);
        if (maquina instanceof MaquinaPesada) {
            ((MaquinaPesada) maquina).setCapacidadeCarga(lerNaoNegativo(capacidadeCarga));
            ((MaquinaPesada) maquina).setNecessitaOperador(necessitaOperador.isSelected());
        }
        maquina.setCombustivel(textoCombustivel);
        maquina.setCustoTransporteKm(custoKm);
    }

    private int lerAnoFabrico() throws OperacaoInvalidaException {
        return Validacao.validarAnoFabrico(lerInteiro(anoFabrico));
    }

    private String lerCombustivel() {
        return combustivel.getSelectedItem().toString();
    }

    private int lerPotencia() throws OperacaoInvalidaException {
        int watts = lerInteiro(potencia);
        Validacao.validarPositivo(watts, potencia.getName());
        return watts;
    }
}
