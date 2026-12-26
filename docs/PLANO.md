# Plano — "Aluga Mais" (Programação 2)

## Contexto

Trabalho prático de Programação 2: aplicação de consola em Java para gerir os
equipamentos, clientes e alugueres da empresa "Aluga Mais". Entrega até 13/01/2027.
O enunciado não define etapas numeradas, por isso
a divisão segue a ordem da descrição e da lista de funcionalidades.

**Estado:** aprovado em 24/12/2026.

## Requisitos

### Dados
- **R1.** Gerir os equipamentos, clientes e alugueres da empresa "Aluga Mais".
- **R2.** Todos os equipamentos têm número interno único, descrição, marca, modelo, ano de fabrico, estado, valor base de aluguer por dia, valor de mercado e caução.
- **R3.** O estado é disponível, alugado ou em manutenção.
- **R4.** A caução é calculada: 70% do valor de mercado. Não entra no custo do aluguer.
- **R5.** Duas categorias, cada uma com duas subcategorias: ferramentas (manuais, elétricas) e máquinas de construção (ligeiras, pesadas).
- **R6.** Ferramentas elétricas: potência (watts).
- **R7.** Máquinas ligeiras: combustível e custo de transporte por KM.
- **R8.** Máquinas pesadas: combustível, capacidade de carga, custo de transporte por KM e necessidade de operador (sim/não).

### Regras de cálculo
- **R9.** Os cálculos são feitos em dias. Dias = data de fim − data de início, com mínimo de 1.
- **R10.** Custo base = valor base por dia × número de dias.
- **R11.** Ferramentas manuais: desconto de 10% por cada 30 dias, até 30%.
- **R12.** Ferramentas elétricas: desconto de 5% por cada 30 dias, até 15%.
- **R13.** Máquinas ligeiras: custo de transporte por KM e desconto de 6% por cada 60 dias, até 18%.
- **R14.** Máquinas pesadas: custo extra de operador de 30% do valor total do aluguer e custo de transporte por KM.
- **R15.** Máquinas pesadas alugadas por mais de 90 dias: desconto fixo de 20% apenas no custo de aluguer (não se aplica ao custo do operador).

### Estados e contrato
- **R16.** Um equipamento só pode ser alugado se estiver disponível.
- **R17.** Ao criar um contrato, o equipamento passa a "alugado". Volta a "disponível" quando é devolvido.
- **R18.** O contrato tem cliente, equipamento, data de início, data de fim, número único, KM para o transporte (se aplicável), presença de operador, custo base, custo com descontos, custo de transporte e custo total.
- **R19.** Custo total = custo com descontos + custo do operador + custo de transporte.

### Funcionalidades
- **R20.** Gerir (registar, inativar e editar) clientes.
- **R21.** Gerir (registar, editar e enviar/receber de manutenção) equipamentos.
- **R22.** Apresentar os equipamentos disponíveis, agrupados por categoria.
- **R23.** Criar e terminar contratos de aluguer.
- **R24.** Consultar contratos ativos.
- **R25.** Simular o custo discriminado do aluguer de um equipamento por intervalo de tempo.
- **R26.** Consultar o histórico de alugueres de um cliente e de um equipamento.
- **R27.** Consultar o valor total de cauções depositado por tipo de equipamento.
- **R28.** Exportar um CSV com os dados dos equipamentos e dos contratos.

### Entrega
- **R29.** Todos os ficheiros necessários para compilar e executar a aplicação.
- **R30.** Relatório em PDF: análise do enunciado, abordagem de resolução, raciocínio e decisões.
- **R31.** ZIP no Moodle até 13/01/2027, com o nome `TP_P2_ERSC_Epoca_Frequencia_<n>_<n>`.
- **R32.** Grupo de dois elementos, com apresentação e discussão.

**Fatores de valorização:** legibilidade, regras de POO, qualidade do código,
facilidade de interação, qualidade do relatório, criatividade e inovação,
documentação e diagrama de classes, uso de exceções.

## Decisões do aluno

| Tema | Decisão |
|---|---|
| Matéria extra | `LocalDate`/`ChronoUnit`, `PrintWriter` e exceções aprovados |
| 30% do operador | Sobre o custo base, **antes** do desconto |
| "Por cada 30/60 dias" | Só períodos completos (45 dias = 1 período) |
| Operador | Obrigatório se a máquina necessita; se não, o cliente escolhe |
| Devolução | Sem data real nem recálculo: o custo do contrato **mantém-se** |
| Cauções | Pelas 4 subcategorias, só contratos ativos |
| Cliente | Número, nome, NIF, telefone, email, morada, ativo |
| CSV | Dois ficheiros: `equipamentos.csv` e `contratos.csv` |
| Nome da empresa | "Aluga Mais", como no enunciado |

**Terminar um contrato**
- Só fecha o contrato e volta a pôr o equipamento "disponível" (R17 e R23).
- Os custos e a caução ficam fixos ao criar o contrato. Editar depois o preço de um equipamento não altera contratos já feitos.

## Restantes dúvidas do enunciado

Propostas aceites com a aprovação do plano.

- **Restrições por subcategoria:** o enunciado anuncia-as, mas só indica a disponibilidade. Não se inventam outras. Convém perguntar ao docente.
- **Cliente inativo:** não faz novos contratos, mas mantém o histórico e os contratos em curso. Pode ser reativado (acrescentado no fim, a pedido do aluno; o enunciado não o pede).
- **NIF:** 9 algarismos e sem repetidos.
- **Persistência:** não é pedida. Acrescentada na etapa 17, a pedido do aluno.
- **Disponíveis:** agrupados pelas 2 categorias, com a subcategoria em cada linha.
- **KM:** o número introduzido é o total do transporte; aceita 0.
- **Datas:** fim anterior ao início é recusado; no mesmo dia conta 1 dia; aceitam-se datas passadas e futuras.
- **Manutenção:** só se envia um equipamento disponível e só se recebe um em manutenção.
- **Simulação:** permitida com o equipamento indisponível, porque não altera nada.
- **Edição de equipamentos:** tudo menos número, subcategoria e estado.
- **Capacidade de carga:** em kg.
- **Nome do ZIP:** `TP_P2_ERSC_Epoca_Frequencia_<n>_<n>`, como diz o modelo (o exemplo do enunciado é diferente).

## Classes

```
Equipamento (abstrata)
 ├─ Ferramenta (abstrata)
 │   ├─ FerramentaManual
 │   └─ FerramentaEletrica       + potencia
 └─ MaquinaConstrucao (abstrata) + combustivel, custoTransporteKm
     ├─ MaquinaLigeira
     └─ MaquinaPesada            + capacidadeCarga, necessitaOperador

AlugaMais 1 ── * Cliente, Equipamento, Contrato
Contrato  * ── 1 Cliente, Equipamento
Contrato  1 ── 1 CustoAluguer
Menus ──> AlugaMais, Consola
```

| Classe | Responsabilidade |
|---|---|
| `Equipamento` | Dados comuns, estado, caução, custo base. Abstratos: `calcularPercentagemDesconto(int dias)`, `getCategoria()`, `getSubcategoria()`. Transporte e operador valem 0 por omissão |
| Subclasses | Só o que lhes é próprio: atributos, desconto, transporte, operador |
| `Cliente` | Dados do cliente e se está ativo |
| `CustoAluguer` | Calcula e guarda o custo discriminado; usado no contrato e na simulação |
| `Contrato` | Liga cliente e equipamento; datas, KM, operador, custo, caução; `terminar()` |
| `AlugaMais` | Guarda os dados e aplica as regras entre objetos |
| `OperacaoInvalidaException` | Erros das regras de negócio |
| `Validacao` | Validações de textos, números, NIF e ano usadas por várias classes (acrescentada na etapa 3) |
| `ExportadorCsv` | Escreve os ficheiros CSV |
| `Consola` | Lê e valida o que o utilizador escreve |
| `Formatacao` | Escreve decimais, euros, datas e sim/não sempre da mesma forma (acrescentada na etapa 7) |
| `Seletor` | Mostra uma lista e pede um elemento pelo número; usado por vários menus (acrescentada na etapa 5) |
| `Menu` (abstrata) | Mostra as opções e repete até o utilizador sair (acrescentada na etapa 4) |
| `MenuPrincipal`, `MenuClientes`, `MenuEquipamentos`, `MenuContratos` | Herdam de `Menu`; pedem dados e mostram resultados |
| `Main` | Cria os objetos e arranca o menu |

**Coleções**
- `Map`: clientes e equipamentos por número, disponíveis por categoria, cauções por subcategoria.
- `List`: contratos, históricos, contratos ativos.
- Array: opções dos menus, campos específicos do CSV.

**Escolhas de desenho**
- Três níveis de herança, para não repetir combustível e transporte.
- Cada subclasse calcula o seu desconto, em vez de um `if` por tipo.
- Caução calculada por método, para nunca ficar desatualizada; o contrato guarda a que foi depositada.
- Estado em constantes, mudado só por métodos próprios. O `enum` está fora da matéria.
- Percentagens inteiras em constantes; `double` arredondado só ao mostrar.
- Também se usa `Scanner`, `static`, `String.format` e `instanceof` (este só para editar os dados próprios de cada subcategoria, no menu e no formulário).

## Etapas

| Etapa | Conteúdo | Requisitos |
|---|---|---|
| **1. Equipamentos** | Hierarquia, caução, estados, `OperacaoInvalidaException`, `Main` provisório | R2–R8 |
| **2. Cálculo de custos** | Desconto, transporte e operador, com os dias como número inteiro | R10–R15 |
| **3. Clientes e empresa** | `Cliente`, `AlugaMais`, registos e pesquisas | R1, parte de R20 e R21 |
| **4. Menus de clientes e equipamentos** | `Consola`, menus, manutenção, disponíveis por categoria | R20–R22 |
| **5. Contratos** | `CustoAluguer`, `Contrato`, `MenuContratos`: criar, terminar, ativos | R9, R16–R19, R23, R24 |
| **6. Consultas** | Simulação, históricos, cauções | R25–R27 |
| **7. CSV** | `ExportadorCsv`, com `;` como separador | R28 |
| **8. Entrega** | README, relatório, diagrama de classes, tabela de requisitos, PDF, ZIP | R29–R32 |

### Versão com janelas (pedida pelo aluno depois da etapa 8)

O enunciado não a pede, mas valoriza a facilidade de interação e a criatividade. A versão da consola mantém-se.

| Tema | Decisão do aluno |
|---|---|
| Biblioteca | Swing, que já vem com o JDK |
| Arranque | `Main` abre a consola e `MainGrafico` abre as janelas |
| Botões | Interface `ActionListener`, sem lambdas |
| Entrega | As duas versões vão no ZIP e no relatório |

| Etapa | Conteúdo |
|---|---|
| **9. Base e clientes** | `Conversao`, `MainGrafico`, `JanelaPrincipal`, `Painel`, `Tabela`, `Formulario`, `PainelClientes`, `FormularioCliente` |
| **10. Equipamentos** | `PainelEquipamentos`, `FormularioEquipamento`, manutenção, disponíveis por categoria |
| **11. Contratos e exportação** | `PainelContratos`, `FormularioAluguer`, `TabelaContratos`, `Dialogo`, simulação, históricos, cauções, CSV |
| **12. Entrega** | README, relatório, diagrama das janelas, tabela de requisitos, PDF, ZIP de ensaio |
| **13. Aspeto e atalhos** (pedida depois da etapa 12) | `InstanciaUnica`, `PaginaInicial`, `Cartao`, `Logotipo`, `Estilo`, contratos de um cliente ou equipamento |
| **14. Botões e pesquisa** (pedida depois da etapa 13) | `Botao`, botões à direita, logotipo que volta à página inicial, pesquisa, filtro por subcategoria |
| **15. Formulários e exportação** (pedida depois da etapa 14) | `CampoNif`, `FormularioExportar`, erros dentro do formulário, email válido, combustível numa caixa de escolha |
| **16. Pesquisa e calendário no aluguer** (pedida depois da etapa 15) | `CampoPesquisa`, `CampoData`, `Calendario`, equipamento por subcategoria |
| **17. Dados guardados e botões** (pedida depois da etapa 16) | `Armazenamento`, `BotaoAlternar`, exportar clientes, disponíveis na tabela, um só botão para inativar e reativar |
| **18. Pesquisa na caixa e perguntas** (pedida depois da etapa 17) | `CaixaPesquisa`, `EditorPesquisa`, calendário ao carregar no campo, confirmar reativar e manutenção, sem "Mostrar todos" |

Em cada etapa: implementar, usar `revisor` e `testador` em paralelo, corrigir,
voltar a testar, registar em `docs/DECISOES.md`, explicar, perguntar e esperar.

## Verificação

Compilar para uma pasta temporária com `javac -encoding UTF-8 -d <pasta> src/*.java`
e executar com `java -cp <pasta> Main`.

| Etapa | Testes principais |
|---|---|
| 1 | Mercado de 1000 € → caução de 700 €; mudanças de estado inválidas; valores negativos |
| 2 | Manual: 29 → 0%, 30 → 10%, 45 → 10%, 90 e 120 → 30%. Elétrica: 30 → 5%, 90 e 120 → 15%. Ligeira: 59 → 0%, 60 → 6%, 180 e 240 → 18%. Pesada: 90 → 0%, 91 → 20% |
| 2 | Pesada a 500 €/dia, 100 dias, 50 km a 4 €, com operador → 40 000 + 15 000 + 200 = 55 200 € |
| 3 | Números únicos, número inexistente, NIF repetido, inativar |
| 4 | Texto em vez de números, campos vazios, acentos, vírgula e ponto decimal |
| 5 | Alugar duas vezes é recusado; um erro não deixa o equipamento bloqueado; datas como 31/02 são recusadas |
| 5 | Elétrica a 20 €/dia, 30 dias → 570 €; terminar mantém os 570 € e liberta o equipamento; editar o preço não muda o contrato; terminar duas vezes é recusado |
| 6 | A simulação dá o mesmo que o contrato e não muda o estado; a caução sai do total ao terminar |
| 7 | Textos com `;`, aspas e acentos; ficheiro aberto noutro programa |
| 8 | Compilar e executar a partir do ZIP extraído |

## Em falta até à entrega

- Nome e número mecanográfico dos dois elementos do grupo, para a capa e para o nome do ZIP.
- Acentos escritos à mão na consola do IntelliJ e abertura dos três CSV no Excel.
- Leitura do relatório pelo aluno, sobretudo as dificuldades e a conclusão.
- ZIP final, com o relatório já preenchido.
