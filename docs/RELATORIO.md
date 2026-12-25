# Aluga Mais

Relatório do trabalho prático de Programação 2 — Época de Frequência

ERSC, ESTG-IPVC, 2026-2027

**Autores:**

- [Nome do aluno 1], n.º [número mecanográfico]
- [Nome do aluno 2], n.º [número mecanográfico]

## 1. Introdução

A "Aluga Mais" é uma empresa que aluga equipamentos para construção. Este trabalho consiste numa aplicação em Java, usada na consola, para gerir os seus equipamentos, clientes e alugueres.

O ponto principal do problema é que cada tipo de equipamento tem regras próprias de desconto, transporte e operador. A solução usa herança e polimorfismo para que cada classe trate só das suas regras.

A aplicação tem 23 classes e cumpre todas as funcionalidades pedidas. Este relatório explica como o enunciado foi analisado, como as classes foram organizadas, que decisões foram tomadas e como o programa foi testado.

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
| Os 30% do operador são sobre que valor? | O custo base, antes do desconto | O desconto "não se aplica ao custo do operador" |
| O operador é sempre cobrado? | É obrigatório se a máquina necessita dele; se não, o cliente escolhe | O contrato regista a "presença de operador" |
| O que é o "tipo de equipamento" nas cauções? | As 4 subcategorias, só com contratos ativos | Uma caução deixa de estar depositada quando o contrato termina |
| Devolver mais cedo ou mais tarde muda o custo? | Não, o custo do contrato mantém-se | O enunciado não prevê novo cálculo |
| Os dados ficam guardados ao fechar? | Não | Não é pedido; a exportação é só para consulta |

O enunciado também fala em "restrições de aluguer" de cada subcategoria, mas a única que indica é o equipamento estar disponível. Não foram inventadas outras.

## 3. Abordagem e estrutura das classes

O trabalho foi feito por etapas, cada uma testada antes de passar à seguinte: equipamentos, cálculo de custos, clientes e empresa, menus, contratos, consultas e exportação. Assim, os descontos e os custos já estavam testados quando se começaram a fazer os menus.

As classes dividem-se em três grupos: as que representam a empresa, as que tratam da consola e as de apoio. As da empresa não leem nem escrevem na consola.

### 3.1. Classes da empresa

`Equipamento` tem o que é comum a todos. `Ferramenta` e `MaquinaConstrucao` representam as duas categorias, e as quatro subclasses concretas representam as subcategorias. Com estes três níveis, o combustível e o transporte escrevem-se uma só vez, em `MaquinaConstrucao`.

Um `Contrato` liga um `Cliente` a um `Equipamento` e guarda o seu `CustoAluguer`. A classe `AlugaMais` guarda tudo e aplica as regras que envolvem vários objetos, como não haver dois clientes com o mesmo NIF.

![Figura 1 — Classes da empresa. O texto em itálico indica classes e métodos abstratos. Só estão os atributos e métodos principais: faltam, por exemplo, os construtores, as constantes e a maioria dos métodos get e set.](diagrama-dominio.png)

### 3.2. Classes da consola e de apoio

Todos os menus herdam de `Menu`, que mostra as opções, trata os erros e repete até o utilizador sair. Cada menu só diz o que faz em cada opção. O `MenuPrincipal` guarda e abre os outros três.

`Consola` é a única classe que lê do teclado e escreve no ecrã. `Seletor` mostra uma lista e pede um elemento pelo número.

Há ainda quatro classes de apoio:

- `Validacao` verifica textos, números, NIF e ano;
- `Formatacao` escreve decimais, euros e datas sempre da mesma forma;
- `ExportadorCsv` cria os dois ficheiros CSV;
- `OperacaoInvalidaException` leva a mensagem de erro até ao menu.

![Figura 2 — Menus e classes de apoio. Só estão os métodos e as ligações principais.](diagrama-consola.png)

### 3.3. Exemplo: criar um contrato

1. `MenuContratos` pede o cliente, o equipamento, as datas, os KM e o operador.
2. Mostra o custo e pede confirmação.
3. `AlugaMais` procura os dois objetos pelo número e cria o `Contrato`.
4. O `Contrato` verifica se o cliente está ativo e cria o `CustoAluguer`, que valida os dados e faz as contas.
5. Só depois chama `equipamento.alugar()`, que recusa um equipamento que não esteja disponível.
6. Se algum passo falhar, é lançada uma exceção, o menu mostra a mensagem e nada fica alterado.

## 4. Conceitos usados e justificação

| Conceito | Onde | Porquê | Alternativa rejeitada |
|---|---|---|---|
| Classes abstratas | `Equipamento`, `Ferramenta`, `MaquinaConstrucao`, `Menu` | Não existe um equipamento sem subcategoria; em `Menu`, o ciclo é comum e cada menu define as suas opções | Classes normais: permitiam criar um equipamento incompleto |
| Herança | Hierarquia de `Equipamento` | O que é comum escreve-se uma só vez | Quatro classes separadas: repetiam quase tudo |
| Polimorfismo | `calcularPercentagemDesconto(dias)` | Cada subcategoria aplica a sua regra | Um `if` por tipo: cada tipo novo obrigava a mudar código que já funcionava |
| Encapsulamento | Atributos `private`; validação nos `set` e em `Cliente.alterarDados` | Um objeto nunca fica com dados inválidos | Validar só nos menus: outro código podia criar objetos errados |
| Interação entre objetos | `Contrato` com `Cliente` e `Equipamento` | O contrato usa os objetos, sem copiar os dados | Guardar só os números: obrigava a procurá-los sempre |
| `Map` | Clientes e equipamentos por número; cauções por tipo | Encontra um elemento diretamente pela chave | `List`: obrigava a percorrê-la em cada pesquisa |
| `List` | Contratos e históricos | São quase sempre percorridos por ordem | `Map`: só ajudava na pesquisa por número |
| Arrays | Opções dos menus e colunas do CSV | O tamanho é fixo e conhecido | `List`: não é preciso acrescentar nem remover |
| Exceções | `OperacaoInvalidaException` | O erro traz uma mensagem e o programa continua | Devolver `boolean`: não explica o que falhou |
| Datas | `LocalDate`, `ChronoUnit` | O Java trata dos meses e dos anos bissextos | Classe própria: mais código e mais erros |
| Escrita em ficheiro | `PrintWriter` em `ExportadorCsv` | É necessária para exportar o CSV | Mostrar o CSV na consola: não era uma exportação |

O `instanceof` só é usado no menu de edição, porque cada subcategoria tem campos diferentes para perguntar.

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
- **Percentagens inteiras.** As percentagens são números inteiros em constantes, para evitar erros de arredondamento como 0,1 × 3.
- **Dois ficheiros CSV.** Os equipamentos e os contratos têm colunas diferentes. O separador é o ponto e vírgula, porque a vírgula é usada nos decimais.
- **Erros logo no campo errado.** Um NIF repetido ou uma data impossível são recusados assim que são escritos, e só esse campo é pedido outra vez.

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

Os testes foram feitos com programas de teste, que comparam os resultados com valores calculados à mão. Uns usam as classes diretamente. Outros executam a aplicação e simulam o que o utilizador escreve: na linha dos menus, cada verificação é uma execução da aplicação.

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
| **Total** | **2899** | **2891** |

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
| Texto em vez de um número | Mensagem de erro e nova pergunta |
| Exportar com o ficheiro bloqueado por outro programa | Mensagem de erro; o programa continua |

### 6.1. Falhas conhecidas

As 8 verificações que não passaram foram analisadas e aceites, porque não afetam o uso normal:

- **4 na numeração dos equipamentos:** se um registo falhar, o número pode ser saltado. Os números continuam a ser únicos.
- **1 na caução:** fica infinita com o maior número que um `double` pode guardar.
- **1 nos textos:** um texto só com espaços especiais (U+00A0) não é detetado como vazio.
- **2 no formato dos números:** num computador com formato regional árabe, os algarismos saem em árabe.

### 6.2. Limitações

- Depois de começar a preencher os dados de um cliente ou de um equipamento novo, não se pode cancelar. Num contrato, só na escolha do cliente ou do equipamento e na confirmação final.
- As parcelas mostradas podem diferir 1 cêntimo do total, porque os valores só são arredondados ao mostrar.
- Se só o ficheiro dos contratos estiver bloqueado, o dos equipamentos já foi atualizado. Basta exportar de novo.

## 7. Dificuldades

- **Interpretar o enunciado.** O operador e os períodos de desconto podiam ser lidos de várias formas. Resolveu-se escolhendo uma interpretação antes de programar e testando os valores-limite.
- **Não deixar equipamentos bloqueados.** Se o equipamento fosse alugado antes de validar as datas, um erro deixava-o "alugado" sem contrato. Por isso, o construtor de `Contrato` valida tudo primeiro e só aluga no fim.
- **Erros mostrados tarde demais.** Na primeira versão dos menus, um NIF errado só era recusado no fim e perdia-se tudo o que já estava escrito. A validação passou para cada campo.
- **Código repetido.** O ciclo dos menus, a escolha por número e a formatação dos valores apareciam em vários sítios. Deram origem às classes `Menu`, `Seletor` e `Formatacao`.
- **Equipamentos iguais.** Com dois berbequins alugados ao mesmo cliente, não se sabia que contrato terminar. O resumo passou a mostrar o número do equipamento.
- **Diferenças entre computadores.** Num computador em inglês, os decimais saíam com ponto. Agora saem com vírgula, no ecrã e no CSV.

## 8. Conclusão

A aplicação cumpre as funcionalidades pedidas: gere clientes, equipamentos e contratos, calcula os custos de cada subcategoria, faz as consultas e exporta os dados.

A herança e o polimorfismo foram os conceitos mais úteis. As regras de cada subcategoria estão na sua própria classe, e o contrato, a simulação e a exportação funcionam com qualquer equipamento sem saber de que tipo é. Para acrescentar uma subcategoria, bastaria criar uma classe nova e ajustar o menu que regista e edita equipamentos. Se ela tivesse dados próprios, seria preciso juntar também as colunas ao CSV.

Como melhoria futura, os dados podiam ser guardados em ficheiro, para não se perderem ao fechar o programa.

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
| R20 | Registar, inativar e editar clientes | `MenuClientes`, `AlugaMais` |
| R21 | Registar, editar e enviar/receber equipamentos de manutenção | `MenuEquipamentos`, `AlugaMais`, `Equipamento` |
| R22 | Disponíveis por categoria | `AlugaMais.obterDisponiveisPorCategoria` |
| R23 | Criar e terminar contratos | `AlugaMais.criarContrato` e `terminarContrato` |
| R24 | Contratos ativos | `AlugaMais.obterContratosAtivos` |
| R25 | Simular o custo discriminado | `MenuContratos.simular`, `CustoAluguer` |
| R26 | Histórico de um cliente e de um equipamento | `AlugaMais.obterHistoricoCliente` e `obterHistoricoEquipamento` |
| R27 | Total de cauções por tipo | `AlugaMais.calcularCaucoesPorTipo` |
| R28 | Exportar CSV | `ExportadorCsv`, `MenuPrincipal.exportar` |
| R29 | Ficheiros para compilar e executar | `src/`, com instruções em `README.md` |
| R30 | Relatório em PDF | Este documento |
| R31 | ZIP com o nome pedido, no Moodle | Ficheiro de entrega |
| R32 | Grupo de dois elementos | Autores, na primeira página |
