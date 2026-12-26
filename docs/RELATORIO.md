# Aluga Mais

Relatório do trabalho prático de Programação 2 — Época de Frequência

ERSC, ESTG-IPVC, 2026-2027

**Autores:**

- [Nome do aluno 1], n.º [número mecanográfico]
- [Nome do aluno 2], n.º [número mecanográfico]

## 1. Introdução

A "Aluga Mais" é uma empresa que aluga equipamentos para construção. Este trabalho consiste numa aplicação em Java para gerir os seus equipamentos, clientes e alugueres. Tem duas versões, uma na consola e outra com janelas, com as mesmas funcionalidades. A das janelas tem também pesquisa.

O ponto principal do problema é que cada tipo de equipamento tem regras próprias de desconto, transporte e operador. A solução usa herança e polimorfismo para que cada classe trate só das suas regras.

A aplicação tem 52 classes e cumpre todas as funcionalidades pedidas. Este relatório explica como o enunciado foi analisado, como as classes foram organizadas, que decisões foram tomadas e como o programa foi testado.

## 2. Análise do enunciado e requisitos

O enunciado foi dividido em requisitos numerados:

| Grupo | Requisitos | Conteúdo |
|---|---|---|
| Dados | R1 a R8 | Equipamentos, estados, caução, categorias e atributos próprios |
| Cálculo | R9 a R15 | Dias, custo base, descontos, transporte e operador |
| Contratos | R16 a R19 | Disponibilidade, estados, dados do contrato e total |
| Funcionalidades | R20 a R28 | Gestão, consultas, simulação e exportação |
| Entrega | R29 a R32 | Ficheiros, relatório, ZIP e grupo |

A lista completa, com o sítio onde cada um foi cumprido, está no anexo.

### 2.1. Regras de cálculo

O custo base é o valor por dia multiplicado pelo número de dias. O número de dias é a diferença entre a data de fim e a de início, com o mínimo de 1. O total soma o custo com descontos, o operador e o transporte. A caução é 70% do valor de mercado e não entra no custo.

| Subcategoria | Desconto | Extras |
|---|---|---|
| Ferramenta manual | 10% por cada 30 dias, até 30% | Nenhum |
| Ferramenta elétrica | 5% por cada 30 dias, até 15% | Nenhum |
| Máquina ligeira | 6% por cada 60 dias, até 18% | Transporte por KM |
| Máquina pesada | 20% acima de 90 dias | Transporte por KM e operador (30%) |

### 2.2. Dúvidas de interpretação

O enunciado deixa alguns pontos em aberto. Foram estas as interpretações escolhidas:

| Dúvida | Interpretação | Motivo |
|---|---|---|
| "Por cada 30 dias" conta períodos incompletos? | Não: 45 dias são 1 período | É o sentido mais direto de "por cada" |
| O operador custa 30% do "valor total do aluguer". Que valor é esse? | O custo base, antes do desconto | O desconto "não se aplica ao custo do operador", por isso usa-se o valor antes do desconto |
| O operador é sempre cobrado? | É obrigatório se a máquina necessita dele; se não, o cliente escolhe | O contrato regista a "presença de operador" |
| O que é o "tipo de equipamento" nas cauções? | As 4 subcategorias, só com contratos ativos | Uma caução deixa de estar depositada quando o contrato termina |
| Devolver mais cedo ou mais tarde muda o custo? | Não, o custo do contrato mantém-se | O enunciado não prevê novo cálculo |
| Os dados ficam guardados ao fechar? | Sim, depois de cada operação | Não é pedido, mas sem isso perdia-se o trabalho ao fechar |

O enunciado também fala em "restrições de aluguer" de cada subcategoria, mas a única que indica é o equipamento estar disponível. Não foram inventadas outras.

## 3. Abordagem e estrutura das classes

O trabalho foi feito por etapas, cada uma testada antes de passar à seguinte: equipamentos, cálculo de custos, clientes e empresa, menus, contratos, consultas e exportação. Assim, os descontos e os custos já estavam testados quando se começaram a fazer os menus. A versão com janelas foi feita no fim, também por etapas.

As classes dividem-se em quatro grupos: as que representam a empresa, as que tratam da consola, as que tratam das janelas e as de apoio. As da empresa não leem nem mostram nada ao utilizador. Por isso, as duas versões usam as mesmas regras e os mesmos cálculos.

### 3.1. Classes da empresa

A Figura 1 mostra estas classes. `Equipamento` tem o que é comum a todos. `Ferramenta` e `MaquinaConstrucao` representam as duas categorias, e as quatro subclasses concretas representam as subcategorias. Com estes três níveis, o combustível e o transporte escrevem-se uma só vez, em `MaquinaConstrucao`.

Um `Contrato` liga um `Cliente` a um `Equipamento` e guarda o seu `CustoAluguer`. A classe `AlugaMais` guarda tudo e aplica as regras que envolvem vários objetos, como não haver dois clientes com o mesmo NIF.

### 3.2. Classes da consola e de apoio

A Figura 2 mostra estas classes. Todos os menus herdam de `Menu`, que mostra as opções, trata os erros e repete até o utilizador sair. Cada menu só diz o que faz em cada opção. O `MenuPrincipal` guarda e abre os outros três.

`Consola` é a única classe que lê e escreve na consola. `Seletor` mostra uma lista e pede um elemento pelo número.

Há ainda seis classes de apoio, usadas também pelas janelas:

- `Validacao` verifica textos, números, NIF, email e ano;
- `Conversao` transforma o texto escrito em números e datas;
- `Formatacao` escreve decimais, euros e datas sempre da mesma forma;
- `ExportadorCsv` cria os ficheiros CSV;
- `Armazenamento` guarda a empresa num ficheiro e volta a lê-la;
- `OperacaoInvalidaException` leva a mensagem de erro até ao menu ou à janela.

![Figura 1 — Classes da empresa. O itálico indica classes e métodos abstratos, e o sublinhado indica métodos `static`. Só estão os atributos e métodos principais: faltam, por exemplo, os construtores, as constantes e a maioria dos métodos get e set.](diagrama-dominio.png)

![Figura 2 — Menus e classes de apoio. Só estão os atributos, os métodos e as ligações principais.](diagrama-consola.png)

### 3.3. Classes das janelas

As janelas foram feitas com Swing, que já vem com o Java. `Main` abre a versão da consola e `MainGrafico` abre a versão com janelas.

A aplicação abre numa página inicial (Figura 4), com um cartão para cada separador e o botão de exportar. O logotipo, no topo dos separadores, volta a essa página. `InstanciaUnica` só deixa abrir a aplicação uma vez.

A organização, na Figura 3, é parecida com a dos menus. `JanelaPrincipal` tem a página inicial e três separadores, e todos os separadores herdam de `Painel`, que cria os botões, faz a pesquisa, trata os erros e atualiza a tabela. Cada separador só diz o que faz cada botão e o que mostra a tabela. Nos clientes, o botão "Ver contratos ativos" abre o separador dos contratos só com os da pessoa escolhida (Figura 5). Nos equipamentos, uma caixa de escolha mostra só uma subcategoria.

Os formulários herdam de `Formulario`. Se houver um erro, o formulário fica aberto, com a mensagem a vermelho e o que já estava escrito. A Figura 6 mostra o formulário de um contrato. `CampoNif` avisa logo que se escreve uma letra no NIF. Num aluguer, escreve-se dentro de uma `CaixaPesquisa` para filtrar os clientes e os equipamentos da subcategoria escolhida, e carregar num `CampoData` abre um `Calendario`. `FormularioExportar` deixa escolher o que se exporta e onde se guarda. `Tabela` mostra as listas e `Dialogo` mostra as mensagens e as perguntas. `BotaoAlternar` é um botão que fica ligado ou desligado. `Logotipo`, `Cartao`, `Botao` e `Estilo` tratam do aspeto.

Estas classes herdam de classes do Swing, que já sabem desenhar-se no ecrã: `JanelaPrincipal` de `JFrame`, `Painel`, `PaginaInicial` e `Formulario` de `JPanel`, `Tabela` de `JTable`, `CampoNif`, `CampoData` e `CampoPesquisa` de `JTextField`, `CaixaPesquisa` de `JComboBox`, `Calendario` de `JPopupMenu`, `Cartao` e `Botao` de `JButton` e `Logotipo` de `JComponent`.

![Figura 3 — Classes das janelas. Só estão os atributos, os métodos e as ligações principais.](diagrama-janelas.png)

![Figura 4 — Página inicial, com dados de exemplo.](janela-inicial.png)

![Figura 5 — Contratos ativos de um cliente, abertos a partir do separador dos clientes.](janela-contratos.png)

![Figura 6 — Formulário para criar um contrato e pergunta de confirmação. O operador está bloqueado porque a máquina escolhida o exige.](janela-criar-contrato.png)

### 3.4. Exemplo: criar um contrato

Na consola:

1. `MenuContratos` pede o cliente, o equipamento, as datas, os KM e o operador.
2. Mostra o custo e pede confirmação.
3. `AlugaMais` procura os dois objetos pelo número e cria o `Contrato`.
4. O `Contrato` verifica se o cliente está ativo e cria o `CustoAluguer`, que valida os dados e faz as contas.
5. Só depois chama `equipamento.alugar()`, que recusa um equipamento que não esteja disponível.
6. Se algum passo falhar, é lançada uma exceção, o menu ou o separador mostra a mensagem e nada fica alterado.

Nas janelas, `FormularioAluguer` substitui o primeiro passo e `PainelContratos` pede a confirmação. A partir do passo 3, o código é o mesmo.

## 4. Conceitos usados e justificação

| Conceito | Onde | Porquê | Alternativa rejeitada |
|---|---|---|---|
| Classes abstratas | `Equipamento`, `Ferramenta`, `MaquinaConstrucao`, `Menu`, `Painel`, `Formulario` | Não existe um equipamento sem subcategoria; nas outras três, a parte comum escreve-se uma vez e cada subclasse define o resto | Classes normais: permitiam criar um equipamento incompleto |
| Herança | Hierarquias de `Equipamento`, `Menu`, `Painel` e `Formulario`; `Tabela` herda de `JTable`; `Cartao` e `Botao` herdam de `JButton` | O que é comum escreve-se uma só vez | Classes separadas: repetiam quase tudo |
| Polimorfismo | `calcularPercentagemDesconto(dias)` | Cada subcategoria aplica a sua regra | Um `if` por tipo: cada tipo novo obrigava a mudar código que já funcionava |
| Encapsulamento | Atributos `private`; validação nos `set` e em `Cliente.alterarDados` | Um objeto nunca fica com dados inválidos | Validar só nos menus: outro código podia criar objetos errados |
| Interação entre objetos | `Contrato` com `Cliente` e `Equipamento` | O contrato usa os objetos, sem copiar os dados | Guardar só os números: obrigava a procurá-los sempre |
| `Map` | Clientes e equipamentos por número; cauções por tipo; separadores por nome | Encontra um elemento diretamente pela chave | `List`: obrigava a percorrê-la em cada pesquisa |
| `List` | Contratos e históricos | São quase sempre percorridos por ordem | `Map`: só ajudava na pesquisa por número |
| Arrays | Opções dos menus, colunas das tabelas e do CSV | O tamanho é fixo e conhecido | `List`: não é preciso acrescentar nem remover |
| Exceções | `OperacaoInvalidaException` | O erro traz uma mensagem e o programa continua | Devolver `boolean`: não explica o que falhou |
| Datas | `LocalDate`, `ChronoUnit` | O Java trata dos meses e dos anos bissextos | Classe própria: mais código e mais erros |
| Escrita em ficheiro | `PrintWriter` em `ExportadorCsv` | É necessária para exportar o CSV | Mostrar o CSV na consola: não era uma exportação |
| Swing | `JanelaPrincipal`, `Painel`, `Tabela`, `Formulario` | Já vem com o Java | JavaFX: tinha de ser instalado em cada computador |
| Interface `ActionListener` | `Painel`, `JanelaPrincipal`, `Formulario` | O Java chama `actionPerformed` quando se clica num botão ou se muda uma escolha | Lambdas: mais difíceis de explicar e fora da matéria |
| Desenho | `paintComponent`, em `Logotipo`, `Cartao` e `Botao` | O logotipo não precisa de um ficheiro de imagem | PNG: o comando para compilar não o copiava |
| Bloqueio de um ficheiro | `InstanciaUnica` | A aplicação só abre uma vez, para uma não apagar o que a outra guardou | Ocupar uma porta: outro programa podia estar a usá-la |
| Guardar objetos num ficheiro | `Armazenamento`; `Serializable` nas classes da empresa | Guarda tudo de uma vez, com as ligações entre os objetos | Ficheiros de texto: era preciso converter cada linha |

O `instanceof` só é usado para editar equipamentos, no menu e no formulário, porque cada subcategoria tem campos diferentes para perguntar.

O polimorfismo vê-se bem no cálculo do desconto. Em `Equipamento` a conta está escrita uma só vez, sem saber de que tipo é o equipamento:

```
public double calcularCustoComDescontos(int dias) {
    return calcularCustoBase(dias) * (100 - calcularPercentagemDesconto(dias)) / 100;
}
```

Cada subclasse responde com a sua percentagem. Para 100 dias, uma ferramenta manual devolve 30 e uma máquina pesada devolve 20.

## 5. Decisões

- **Valores fixos no contrato.** O custo e a caução são guardados quando o contrato é criado. Mudar depois o preço do equipamento não altera contratos já feitos.
- **Caução calculada.** No equipamento, a caução não é um atributo: é sempre 70% do valor de mercado atual, por isso nunca fica desatualizada.
- **Estado sem `set`.** O estado só muda por `alugar()`, `devolver()`, `enviarParaManutencao()` e `receberDeManutencao()`. Não é possível alugar um equipamento em manutenção.
- **A mesma classe para simular e contratar.** `CustoAluguer` só faz contas e não altera o equipamento. Com os mesmos dados, a simulação dá o mesmo valor que o contrato.
- **Inativar em vez de apagar.** Um cliente inativo não faz novos contratos, mas mantém o histórico e os contratos em curso.
- **Reativar um cliente.** O enunciado só pede para o inativar. A opção foi acrescentada porque um cliente inativado por engano, ou que voltasse mais tarde, nunca mais podia fazer contratos. Também não podia ser registado de novo, porque o NIF já existia.
- **Versão com janelas.** O enunciado não a pede, mas valoriza a facilidade de interação. A da consola manteve-se. As duas partilham os mesmos dados guardados.
- **Guardar os dados.** O enunciado não o pede. A empresa é guardada inteira num ficheiro depois de cada operação. Escreve-se primeiro num ficheiro novo e só depois se apaga o antigo, para uma falha a meio não estragar os dados. Se o ficheiro estiver estragado, a aplicação avisa e não abre, para não o substituir.
- **Contratos de um cliente.** Dos clientes passa-se logo para os contratos ativos da pessoa escolhida. O título diz de quem são, e pesquisar com o campo vazio volta à lista completa.
- **Exportar.** O enunciado pede os equipamentos e os contratos; juntaram-se os clientes. Na consola, os três ficheiros ficam na pasta do programa. Nas janelas, escolhe-se o que exportar e onde guardar, na janela do próprio Windows.
- **Pesquisa.** Está em `Painel`, por isso serve para os clientes, os equipamentos e os contratos. Procura o texto em todas as colunas da tabela.
- **Logotipo.** É a cabeça de um parafuso com a ranhura em "+", para juntar a construção e o "Mais" do nome.
- **Percentagens inteiras.** As percentagens são números inteiros em constantes, para evitar erros de arredondamento como 0,1 × 3.
- **Um ficheiro CSV para cada tipo.** Os clientes, os equipamentos e os contratos têm colunas diferentes. O separador é o ponto e vírgula, porque a vírgula é usada nos decimais.
- **Erros sem perder o que foi escrito.** Na consola, um NIF repetido ou uma data impossível são recusados logo, e só esse campo é pedido outra vez. Nas janelas, o erro aparece dentro do formulário, que não fecha.

### 5.1. Exemplo de cálculo

Grua a 500 €/dia, com operador, durante 100 dias e com 50 KM a 4 €/KM:

| Parcela | Conta | Valor |
|---|---|---|
| Custo base | 500 × 100 | 50 000 € |
| Custo com descontos | 50 000 × 80% | 40 000 € |
| Operador | 30% de 50 000 | 15 000 € |
| Transporte | 50 × 4 | 200 € |
| **Total** | 40 000 + 15 000 + 200 | **55 200 €** |

Uma consequência das regras do enunciado é que mais dias podem custar menos. Esta grua, com os mesmos 50 KM, custa 58 700 € por 90 dias e 50 250 € por 91, porque o desconto de 20% só começa depois dos 90 dias.

## 6. Testes

Os testes foram feitos com programas de teste, que comparam os resultados com os valores esperados. Uns usam as classes diretamente. Outros executam a aplicação e simulam o que o utilizador faz: escrevem na consola ou, nas janelas, preenchem os campos e carregam nos botões. Na linha dos menus, cada verificação é uma execução da aplicação.

| Parte testada | Verificações | Passaram |
|---|---|---|
| Equipamentos | 149 | 143 |
| Cálculo de custos | 215 | 215 |
| Clientes e empresa | 135 | 135 |
| Menus de clientes e equipamentos | 402 | 402 |
| Contratos | 326 | 326 |
| Consultas | 445 | 445 |
| Exportação para CSV | 1102 | 1100 |
| Reativar clientes | 125 | 125 |
| Janelas: base e clientes | 516 | 516 |
| Janelas: equipamentos | 5187 | 5187 |
| Janelas: contratos, consultas e exportação | 1858 | 1858 |
| Janelas: página inicial, contratos de um cliente e pesquisa | 4662 | 4662 |
| Janelas: erros nos formulários, email e escolha do que exportar | 3152 | 3152 |
| Janelas: pesquisa, subcategoria e calendário no aluguer, e perguntas de confirmação | 5006 | 5006 |
| Janelas: guardar cada operação, botões que ligam e desligam e exportar clientes | 767 | 767 |
| Dados partilhados entre a consola e as janelas | 657 | 657 |
| Falhas ao guardar e ao ler | 123 | 122 |
| Abrir a aplicação duas vezes | 123 | 123 |
| **Total** | **24 950** | **24 941** |

As verificações da consola foram repetidas depois de guardar os dados em ficheiro, com os mesmos resultados. As últimas correções foram só nos formulários das janelas: a largura da caixa de pesquisa, o Enter e o fecho do calendário. Depois delas repetiram-se as verificações das janelas, dos dados partilhados e das duas aberturas, mas não as da consola nem as das falhas ao guardar.

Alguns dos casos testados:

| Caso | Resultado |
|---|---|
| Ferramenta manual: 29, 30, 45, 90 e 120 dias | Descontos de 0%, 10%, 10%, 30% e 30% |
| Máquina pesada: 90 e 91 dias | Descontos de 0% e 20% |
| Berbequim a 20 €/dia, 30 dias | 570 € |
| Alugar um equipamento já alugado | Recusado |
| Compilar e executar a partir do ZIP extraído, em Git Bash, PowerShell e cmd | Funciona |
| Data 31/02 ou fim anterior ao início | Recusada |
| Editar o preço depois de criar o contrato | O contrato mantém o valor |
| Terminar um contrato | O equipamento fica disponível e a caução sai do total |
| Reativar um cliente inativo | Volta a poder fazer contratos e mantém o histórico |
| Texto em vez de um número | Mensagem de erro; a consola pergunta outra vez e o formulário das janelas fica aberto |
| Email "rui@x" ou NIF com letras | Recusado, com a razão |
| Exportar com o ficheiro bloqueado por outro programa | Mensagem de erro; o programa continua |
| Carregar em Cancelar, em Não ou no X de um formulário ou de uma pergunta | Nada muda |
| Criar contratos com escolhas ao acaso, 382 vezes | Os 66 contratos criados tinham o cliente e o equipamento que estavam à vista |
| Pesquisar "MARTINS" e "martins" | Encontra a mesma cliente |
| Abrir a aplicação duas vezes | A segunda termina sem mexer nos dados |
| Fechar e voltar a abrir | Os clientes, equipamentos e contratos continuam lá |
| Terminar o programa à força, 24 vezes, enquanto guardava | Abriu sempre com a última versão guardada ou com a seguinte |
| Ficheiro de dados vazio, cortado ou de outro tipo | Mensagem de erro; o ficheiro não é alterado |
| Mesmos dados na consola e nas janelas | Custos, históricos, cauções e CSV iguais |

### 6.1. Falhas conhecidas

As 9 verificações que não passaram foram analisadas e aceites, porque não afetam o uso normal:

- **4 na numeração dos equipamentos:** se um registo falhar, o número pode ser saltado. Os números continuam a ser únicos.
- **1 na caução:** fica infinita com o maior número que um `double` pode guardar.
- **1 nos textos:** um texto só com espaços especiais (U+00A0) não é detetado como vazio.
- **2 no formato dos números:** num computador com formato regional árabe, os algarismos saem em árabe.
- **1 nos dados guardados:** se um valor do ficheiro for alterado por fora, a aplicação pode abri-lo com esse valor errado. Só deteta estragos que impeçam a leitura.

### 6.2. Limitações

- Na consola, depois de começar a preencher os dados de um cliente ou de um equipamento novo, não se pode cancelar. Num contrato, só na escolha do cliente ou do equipamento e na confirmação final.
- As parcelas mostradas podem diferir 1 cêntimo do total, porque os valores só são arredondados ao mostrar.
- Se um dos ficheiros CSV estiver bloqueado, os anteriores já foram atualizados. Basta exportar de novo.
- Nas janelas, os textos compridos aparecem cortados nas tabelas e nas caixas de escolha.
- A pesquisa distingue os acentos: "joao" não encontra "João". Procurar "ativo" também encontra "Inativo".
- Nas janelas, responder "Não" à confirmação de um contrato perde os dados do formulário.
- Ao passar da data de início para a de fim com a tecla Tab, o calendário fica aberto até se escrever, carregar noutro sítio ou fazer OK.

## 7. Dificuldades

- **Interpretar o enunciado.** O operador e os períodos de desconto podiam ser lidos de várias formas. Resolveu-se escolhendo uma interpretação antes de programar e testando os valores-limite.
- **Não deixar equipamentos bloqueados.** Se o equipamento fosse alugado antes de validar as datas, um erro deixava-o "alugado" sem contrato. Por isso, o construtor de `Contrato` valida tudo primeiro e só aluga no fim.
- **Erros mostrados tarde demais.** Na primeira versão dos menus, um NIF errado só era recusado no fim e perdia-se tudo o que já estava escrito. A validação passou para cada campo.
- **Código repetido.** O ciclo dos menus, a escolha por número e a formatação dos valores apareciam em vários sítios. Deram origem às classes `Menu`, `Seletor` e `Formatacao`.
- **Equipamentos iguais.** Com dois berbequins alugados ao mesmo cliente, não se sabia que contrato terminar. O resumo passou a mostrar o número do equipamento.
- **Formulários das janelas.** Ao abrir, o cursor ficava no botão OK, e não no primeiro campo. Além disso, a confirmação de um contrato só mostrava os custos, sem dizer o cliente nem o equipamento. As duas coisas foram corrigidas.
- **Diferenças entre computadores.** Num computador em inglês, os decimais saíam com ponto. Agora saem com vírgula, no ecrã e no CSV.

## 8. Conclusão

A aplicação cumpre as funcionalidades pedidas: gere clientes, equipamentos e contratos, calcula os custos de cada subcategoria, faz as consultas e exporta os dados. Pode ser usada na consola ou com janelas.

A herança e o polimorfismo foram os conceitos mais úteis. As regras de cada subcategoria estão na sua própria classe, e o contrato, a simulação e a exportação funcionam com qualquer equipamento sem saber de que tipo é. Separar as classes da empresa das que falam com o utilizador também compensou: a versão com janelas foi feita sem mudar as regras nem os cálculos. Para acrescentar uma subcategoria, seria preciso criar uma classe nova e ajustar o menu, o separador e o formulário dos equipamentos. Se ela tivesse dados próprios, seria preciso juntar também as colunas ao CSV.

Como melhoria futura, a pesquisa podia ignorar os acentos.

## Anexo — Requisitos e onde foram cumpridos

| N.º | Requisito | Onde |
|---|---|---|
| R1 | Gerir equipamentos, clientes e alugueres | `AlugaMais` |
| R2 | Dados do equipamento, com número único | `Equipamento` |
| R3 | Estados: disponível, alugado, em manutenção | `Equipamento` (constantes e `mudarEstado`) |
| R4 | Caução de 70% do valor de mercado, fora do custo | `Equipamento.calcularCaucao` |
| R5 | Duas categorias, com duas subcategorias cada | `Ferramenta`, `MaquinaConstrucao` e as suas subclasses |
| R6 | Elétricas: potência | `FerramentaEletrica` |
| R7 | Ligeiras: combustível e transporte por KM | `MaquinaConstrucao`, herdada por `MaquinaLigeira` |
| R8 | Pesadas: combustível, carga, transporte e operador | `MaquinaConstrucao` e `MaquinaPesada` |
| R9 | Dias entre as datas, com o mínimo de 1 | `CustoAluguer.calcularDias` |
| R10 | Custo base = valor por dia × dias | `Equipamento.calcularCustoBase` |
| R11 | Desconto das manuais | `FerramentaManual.calcularPercentagemDesconto` |
| R12 | Desconto das elétricas | `FerramentaEletrica.calcularPercentagemDesconto` |
| R13 | Ligeiras: desconto e transporte | `MaquinaLigeira.calcularPercentagemDesconto`, `MaquinaConstrucao.calcularCustoTransporte` |
| R14 | Pesadas: operador e transporte | `MaquinaPesada.calcularCustoOperador`, `MaquinaConstrucao.calcularCustoTransporte` |
| R15 | Pesadas: 20% acima de 90 dias, fora do operador | `MaquinaPesada.calcularPercentagemDesconto` e `calcularCustoOperador` |
| R16 | Só se aluga um equipamento disponível | `Equipamento.alugar` |
| R17 | Mudança de estado ao criar e ao devolver | `Contrato` (construtor e `terminar`) |
| R18 | Dados do contrato | `Contrato`, `CustoAluguer` |
| R19 | Total = com descontos + operador + transporte | `CustoAluguer.calcularTotal` |
| R20 | Registar, inativar e editar clientes | `AlugaMais`; `MenuClientes`, `PainelClientes` e `FormularioCliente` |
| R21 | Registar, editar e enviar/receber equipamentos de manutenção | `AlugaMais`, `Equipamento`; `MenuEquipamentos`, `PainelEquipamentos` e `FormularioEquipamento` |
| R22 | Disponíveis por categoria | `AlugaMais.obterDisponiveisPorCategoria`; `MenuEquipamentos` e `PainelEquipamentos` |
| R23 | Criar e terminar contratos | `AlugaMais.criarContrato` e `terminarContrato`; `MenuContratos`, `PainelContratos` e `FormularioAluguer` |
| R24 | Contratos ativos | `AlugaMais.obterContratosAtivos`; `MenuContratos` e `PainelContratos` |
| R25 | Simular o custo discriminado | `CustoAluguer`; `MenuContratos.simular` e `PainelContratos.simular` |
| R26 | Histórico de um cliente e de um equipamento | `AlugaMais.obterHistoricoCliente` e `obterHistoricoEquipamento`; `MenuContratos`, `PainelClientes` e `PainelEquipamentos` |
| R27 | Total de cauções por tipo | `AlugaMais.calcularCaucoesPorTipo`; `MenuContratos` e `PainelContratos` |
| R28 | Exportar CSV | `ExportadorCsv`; `MenuPrincipal.exportar` e `FormularioExportar` |
| R29 | Ficheiros para compilar e executar | `src/`, com instruções em `README.md` |
| R30 | Relatório em PDF | Este documento |
| R31 | ZIP com o nome pedido, no Moodle | Ficheiro de entrega |
| R32 | Grupo de dois elementos | Autores, na primeira página |
