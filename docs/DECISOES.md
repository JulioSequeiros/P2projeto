# Registo de decisões

## Etapa 1 — Equipamentos (R2 a R8)

| Conceito | Onde | Porquê | Alternativa | Motivo para a rejeitar |
|---|---|---|---|---|
| Classe abstrata | `Equipamento`, `Ferramenta`, `MaquinaConstrucao` | Não existe um "equipamento" genérico: é sempre de uma das 4 subcategorias | Classes normais | Permitia criar um equipamento sem subcategoria |
| Herança em três níveis | Hierarquia de `Equipamento` | Segue as categorias do enunciado e escreve o que é comum uma só vez | Quatro subclasses diretas de `Equipamento` | Repetia combustível e transporte em `MaquinaLigeira` e `MaquinaPesada` |
| Métodos abstratos | `getCategoria()`, `getSubcategoria()` | Cada classe diz o que é; o Java obriga a responder | Atributo `String tipo` | Podia ser preenchido com um valor errado |
| Encapsulamento | Atributos `private` e setters com validação | Um objeto nunca fica com dados inválidos | Validar só no menu | Outro código podia criar objetos inválidos |
| Estado sem setter | `alugar()`, `devolver()`, `enviarParaManutencao()`, `receberDeManutencao()` | Só permitem as mudanças que fazem sentido | `setEstado(String)` | Permitia passar de "Em manutenção" para "Alugado" |
| Constantes | Estados, percentagem da caução, ano mínimo | Evitam erros de escrita e números soltos | `enum` para o estado | Fora da matéria e não é exigido |
| Valor calculado | `calcularCaucao()` | Está sempre de acordo com o valor de mercado atual | Atributo `caucao` | Ficava desatualizada ao editar o valor de mercado |
| Atributo `static` | `proximoNumero` | É partilhado por todos, por isso cada equipamento recebe um número diferente | Pedir o número ao utilizador | Exigia verificar repetidos |
| Exceção própria | `OperacaoInvalidaException` | O erro traz uma mensagem clara e não pode ser ignorado | Devolver `boolean` | Não explica o erro, e um construtor não devolve valores |

### Escolhas que o enunciado não define

- **Numeração:** os números são únicos, mas podem ter saltos. Se falhar a validação de um campo da subclasse, o número já foi usado. Evitá-lo complicava o código sem ganho.
- **Ano de fabrico:** entre 1900 e o ano atual.
- **Zeros:** o valor por dia, o valor de mercado e a potência têm de ser maiores do que zero. O custo por KM e a capacidade de carga aceitam zero.

### Revisão e testes

- **Revisor:** nenhum problema crítico ou médio.
- **Testador:** 161 verificações, 155 passaram e 6 falharam.
- **Corrigido:**
  - mensagem de erro que não servia para valores infinitos;
  - capacidade de carga que aparecia arredondada às unidades;
  - zero recusado no custo por KM e na capacidade de carga.
- **Novo teste, depois das correções:** 149 verificações, 143 passaram e 6 falharam. São menos porque se retiraram as 8 que esperavam a recusa do zero.
- **Falhas aceites (as mesmas 6):**
  - 4 são saltos na numeração;
  - 1 é a caução infinita com o maior valor possível de um `double`;
  - 1 é um texto só com espaços especiais (U+00A0), que não é detetado como vazio.

## Etapa 2 — Cálculo de custos (R10 a R15)

| Conceito | Onde | Porquê | Alternativa | Motivo para a rejeitar |
|---|---|---|---|---|
| Método abstrato | `calcularPercentagemDesconto(int dias)` | Cada subcategoria tem a sua regra e é obrigada a defini-la | `if` por tipo em `Equipamento` | Um tipo novo obrigava a mexer em código que já funciona |
| Polimorfismo | `calcularCustoComDescontos(int dias)` | A conta está escrita uma vez e usa o desconto do objeto em causa | Uma conta completa em cada subclasse | Repetia quatro vezes a mesma fórmula |
| Redefinição de métodos (`@Override`) | Transporte em `MaquinaConstrucao`, operador em `MaquinaPesada` | Valem 0 por omissão e só muda quem os cobra | Métodos abstratos | As ferramentas teriam métodos só para devolver 0 |
| Método `protected` partilhado | `calcularPercentagemPorPeriodos(...)` | Três subcategorias usam a mesma conta com números diferentes | Escrever a conta em cada uma | Código repetido |
| Constantes | Dias e percentagens em cada subclasse | As regras do enunciado leem-se no início da classe | Números soltos nas contas | Difíceis de perceber e de alterar |
| Percentagens inteiras | Todas as contas de percentagem | Evitam erros como 0.1 × 3 = 0.30000000000000004 | Decimais (0.1, 0.3) | Podiam dar pequenos erros nas percentagens |

### Interpretação do enunciado

- **Períodos:** só contam os completos. Com 45 dias há 1 período de 30, porque a divisão de inteiros em Java deita fora a parte decimal.
- **Operador:** 30% do custo base, antes do desconto, porque o enunciado diz que o desconto "não se aplica ao custo do operador".
- **Operador obrigatório:** se a máquina necessita de operador, ele é sempre cobrado. Se não necessita, só é cobrado quando o cliente o pede. Desde a etapa 5, quem garante esta regra é `CustoAluguer`.
- **Mais dias podem custar menos:** na pesada do exemplo, 90 dias custam 58 700 € e 91 dias custam 50 250 €. Resulta das regras do enunciado.

### Revisão e testes

- **Revisor:** nenhum problema crítico ou médio.
- **Testador:** 215 verificações, todas passaram. As 36 linhas do `Main` também coincidem com os valores calculados à mão.
- **Corrigido:**
  - nomes que não diziam que o valor é uma percentagem;
  - `Main` provisório sem os casos de 240 dias e de operador opcional.
- **Novo teste, depois das correções:** as mesmas 215 verificações passaram.
- **Para a etapa 5:**
  - recusar dias e KM inválidos, que por agora são aceites;
  - o contrato tem de registar operador presente quando a máquina o exige.

## Etapa 3 — Clientes e empresa (R1, parte de R20 e R21)

| Conceito | Onde | Porquê | Alternativa | Motivo para a rejeitar |
|---|---|---|---|---|
| `Map` | `clientes` e `equipamentos` em `AlugaMais` | Cada objeto procura-se diretamente pelo seu número | `List` percorrida com um ciclo | Obrigava a percorrer a lista em cada pesquisa |
| `LinkedHashMap` | Os mesmos dois `Map` | Mantém a ordem de registo nas listagens | `HashMap` | Não garante nenhuma ordem |
| Interação entre objetos | `AlugaMais` usa `Cliente` e `Equipamento` | A regra do NIF único precisa de conhecer todos os clientes | Verificar o NIF dentro de `Cliente` | Um cliente só conhece os seus próprios dados |
| Encapsulamento das coleções | `obterClientes()`, `obterEquipamentos()` | Devolvem uma cópia da lista: apagar dela não apaga da empresa | Devolver o próprio `Map` | Qualquer classe podia apagar clientes |
| Um método para alterar tudo | `Cliente.alterarDados(...)` | Valida todos os campos antes de guardar | Um `set` por campo | Um erro a meio deixava o cliente com metade dos dados novos |
| Atributo `ativo` | `Cliente.inativar()` | O cliente inativo continua guardado, com o seu histórico | Apagar o cliente | Perdia-se o histórico pedido no R26 |
| Métodos `static` | `Validacao` | `Cliente` e `Equipamento` precisam das mesmas validações, mas um não herda do outro | Copiar os métodos para `Cliente` | Código repetido |

### Escolhas que o enunciado não define

- **Registo:** `registarCliente` recebe os dados e cria o cliente. `registarEquipamento` recebe o equipamento já criado, porque há 4 subcategorias com dados diferentes.
- **Campos do cliente:** todos obrigatórios. Do telefone e do email só se verifica que não estão vazios.
- **NIF:** 9 algarismos, sem repetidos, mesmo que o outro cliente esteja inativo.
- **Cliente inativo:** os seus dados podem ser editados, mas continua inativo. Para o ativar, existe uma opção própria, acrescentada depois da etapa 8.

### Revisão e testes

- **Revisor:** nenhum problema crítico ou médio.
- **Testador:** 135 verificações, todas passaram.
- **Corrigido:**
  - verificação do NIF repetido, que estava escrita duas vezes;
  - ciclo que valida o NIF, que era difícil de ler;
  - classe `Validacao`, que faltava no plano.
- **Novo teste, depois das correções:** etapa 3 com 135 de 135, etapa 2 com 215 de 215 e etapa 1 com as mesmas 6 falhas aceites.
- **Para a etapa 4:** os menus têm de editar clientes com `AlugaMais.editarCliente`, porque só esse método verifica o NIF repetido.

## Etapa 4 — Menus de clientes e equipamentos (R20 a R22)

| Conceito | Onde | Porquê | Alternativa | Motivo para a rejeitar |
|---|---|---|---|---|
| Classe abstrata | `Menu`, com o método abstrato `executar(int opcao)` | Mostrar opções, tratar erros e repetir é igual em todos os menus | Copiar o ciclo para cada menu | Código repetido em três ou quatro classes |
| Separação de responsabilidades | `Consola` lê e escreve; os menus pedem dados; `AlugaMais` aplica as regras | Cada classe tem uma só tarefa, e as regras testam-se sem menus | Tudo no `Main` | Classe enorme e difícil de testar |
| `Map` com listas | `obterDisponiveisPorCategoria()` | Junta cada categoria à lista dos seus equipamentos | Uma lista por categoria, com `if` | Uma categoria nova obrigava a mudar o método |
| Array | Opções dos menus | São fixas e conhecidas à partida | `List` | Não é preciso acrescentar nem remover opções |
| `instanceof` | `editarDadosProprios`, só no menu | Cada subcategoria tem campos diferentes para perguntar | Métodos de leitura dentro dos equipamentos | Misturava a consola com as classes do domínio |
| Exceções (`try/catch`) | `Menu.mostrar()` e leituras da `Consola` | Um erro mostra uma mensagem e o programa continua | Verificar tudo com `if` | Mais código e fácil de esquecer um caso |
| Reutilizar validações | `Consola` e menus usam `Validacao` | O erro aparece logo no campo errado, com a mesma regra das classes | Validar só no fim | O utilizador perdia tudo o que já tinha escrito |

### Escolhas que o enunciado não define

- **Editar clientes e equipamentos:** os clientes editam-se por `AlugaMais`, porque o NIF tem de ser comparado com o dos outros. Os equipamentos usam os seus próprios `set`, porque nenhum campo depende de outros equipamentos.
- **Números decimais:** até 2 casas, com vírgula ou ponto. "1.000" é recusado, porque o Java o leria como 1.
- **Inativar:** pede confirmação, para evitar enganos. Na altura não existia reativação, que foi acrescentada depois da etapa 8.
- **Manutenção:** cada opção mostra só os equipamentos a que se aplica.
- **Acentos escritos pelo utilizador:** a entrada é lida em UTF-8. O IntelliJ só define a codificação da saída.

### Revisão e testes

- **Primeira versão:** 302 execuções da aplicação, todas passaram. O revisor não encontrou problemas críticos, mas apontou 3 médios de facilidade de uso.
- **Corrigido:**
  - um NIF errado ou repetido só era recusado no fim, e perdia-se o formulário todo;
  - a manutenção listava equipamentos que não se podiam escolher;
  - "1.000" era lido como 1 €, sem aviso;
  - não se podia cancelar ao pedir um número;
  - o ciclo dos menus estava repetido (passou para `Menu`);
  - a leitura dos acentos não estava preparada para o IntelliJ.
- **Novo teste, depois das correções:** 402 execuções, todas passaram. Etapas 1 a 3 sem alterações, com as mesmas 6 falhas aceites.
- **Por confirmar:** acentos escritos à mão na consola do IntelliJ.

## Etapa 5 — Contratos (R9, R16 a R19, R23, R24)

| Conceito | Onde | Porquê | Alternativa | Motivo para a rejeitar |
|---|---|---|---|---|
| Interação entre objetos | `Contrato` guarda um `Cliente` e um `Equipamento` | Usa os dados e os métodos deles, sem os copiar | Guardar só os números | Obrigava a procurar o cliente e o equipamento sempre que são precisos |
| Classe própria para os custos | `CustoAluguer` | O contrato e a simulação (etapa 6) usam as mesmas contas | Fazer as contas em `Contrato` | A simulação teria de as repetir |
| Valores fixos | `custo` e `caucao` em `Contrato` | Editar depois o preço não altera um contrato já feito | Recalcular sempre a partir do equipamento | Contratos antigos mudavam de valor |
| Validar antes de alugar | Construtor de `Contrato` | Se algum dado estiver errado, o equipamento continua disponível | Alugar primeiro | Um erro deixava o equipamento bloqueado |
| Polimorfismo | `temTransporte()`, `aceitaOperador()`, `exigeOperador()` | Cada equipamento diz o que se pode pedir no aluguer | `instanceof` em `CustoAluguer` | Uma subcategoria nova obrigava a mudar `CustoAluguer` |
| Datas | `LocalDate` e `ChronoUnit.DAYS.between` | O Java trata dos meses e dos anos bissextos | Classe `Data` própria | Mais código e mais risco de erros |
| `List` | `contratos` em `AlugaMais` | Os contratos são quase sempre percorridos: ativos, históricos, cauções e CSV | `Map`, como nos clientes | Só ajudava a terminar um contrato, que era a única pesquisa por número nesta etapa |
| Composição | `Seletor`, usado por três menus | Escolher por número escreve-se uma vez e só aceita o que está na lista | Copiar para cada menu | Código repetido |

### Escolhas que o enunciado não define

- **Terminar:** pede confirmação, porque um contrato não se pode reabrir. O custo mantém-se.
- **Transporte e operador:** o menu só os pergunta quando se aplicam. `CustoAluguer` recusa KM numa ferramenta e operador fora das máquinas pesadas.
- **Datas:** no formato dia/mês/ano, com ano de 4 algarismos. Datas que não existem, como 31/02, são recusadas.
- **Nome do cliente e descrição do equipamento:** se forem editados, o contrato mostra os novos. Só os valores em euros ficam fixos.
- **Arredondamento:** só ao mostrar. As parcelas podem diferir 1 cêntimo do total.

### Revisão e testes

- **Primeira versão:** 288 testes, todos passaram. O revisor não encontrou problemas críticos e apontou 1 médio.
- **Corrigido:**
  - ao criar um contrato, um número fora da lista só era recusado no fim, depois de preencher tudo;
  - terminar um contrato não pedia confirmação;
  - o ano 0000 era aceite;
  - a regra do operador obrigatório estava em `MaquinaPesada` e em `CustoAluguer` (ficou só em `CustoAluguer`);
  - métodos sem uso (`estaDisponivel`, `getNecessitaOperador`) foram apagados.
- **Novo teste, depois das correções:** 324 testes da etapa 5 (170 às classes e 154 aos menus), todos passaram.
- **Etapas anteriores:** sem falhas novas; mantêm-se as 6 aceites da etapa 1. Na etapa 2, 5 valores esperados mudaram para 0, porque a regra do operador obrigatório mudou de classe.
- **Limitação conhecida:** não se pode cancelar a meio das datas ou dos KM, só na confirmação final.

## Etapa 6 — Consultas (R25 a R27)

| Conceito | Onde | Porquê | Alternativa | Motivo para a rejeitar |
|---|---|---|---|---|
| Reutilizar uma classe | A simulação cria um `CustoAluguer`, tal como o contrato | As contas são as mesmas e dão sempre o mesmo resultado | Escrever as contas no menu | Código repetido, com risco de valores diferentes |
| Objeto que não altera outros | `CustoAluguer` só calcula; quem aluga é `Contrato` | Simular não muda o estado do equipamento | Criar um contrato e apagá-lo a seguir | Gastava um número e alugava o equipamento |
| `Map<String, Double>` | `calcularCaucoesPorTipo()` | Há um total por subcategoria | Quatro variáveis, uma por tipo | Uma subcategoria nova obrigava a mudar o método |
| `List` | `obterHistoricoCliente()`, `obterHistoricoEquipamento()` | O histórico é percorrido por ordem | Guardar uma lista de contratos em cada cliente e equipamento | Cada contrato ficava em três sítios, que podiam deixar de bater certo |

### Escolhas que o enunciado não define

- **Cauções:** soma-se a caução guardada em cada contrato, e não a atual do equipamento. Só aparecem os tipos com contratos ativos.
- **Histórico:** inclui os contratos ativos e os terminados. Os clientes inativos também se podem consultar.
- **Simulação:** permitida com qualquer equipamento, mesmo alugado ou em manutenção.
- **Arredondamento das cauções:** só ao mostrar o total, como nos custos.
- **Repetição aceite:** criar e simular leem os mesmos quatro dados. Juntá-los exigia uma classe só para os transportar.

### Revisão e testes

- **Primeira versão:** 441 testes, todos passaram. O revisor não encontrou problemas críticos e apontou 1 médio.
- **Corrigido:**
  - o resumo do contrato não distinguia dois equipamentos iguais (passou a mostrar os números do cliente e do equipamento);
  - a simulação falava de um contrato que não existe;
  - faltavam títulos na simulação, nos históricos e nas cauções.
- **Novo teste, depois das correções:** 445 testes da etapa 6 (311 às classes e 134 aos menus), todos passaram.
- **Todas as etapas juntas:** 1672 testes, 1666 passaram. As 6 falhas são as aceites na etapa 1.

## Etapa 7 — Exportar CSV (R28)

| Conceito | Onde | Porquê | Alternativa | Motivo para a rejeitar |
|---|---|---|---|---|
| Classe própria | `ExportadorCsv` | Escrever ficheiros é uma tarefa à parte | Exportar em `AlugaMais` | Misturava as regras da empresa com o formato dos ficheiros |
| Escrita em ficheiro | `PrintWriter` | Escreve texto linha a linha, de forma simples | Mostrar o CSV na consola | Não era uma exportação |
| Tratamento de exceções | `IOException` passa a `OperacaoInvalidaException` | O menu já sabe mostrar esse erro e continuar | Deixar o programa terminar | Perdiam-se os dados por o ficheiro estar aberto noutro programa |
| Array e polimorfismo | `obterCamposEspecificos()` | Todas as subcategorias devolvem 5 campos, para as colunas baterem certo | `instanceof` no exportador | Uma subcategoria nova obrigava a mudar o exportador |
| `super` | `MaquinaPesada` completa os campos de `MaquinaConstrucao` | Cada classe preenche só o que é seu | Preencher tudo em cada subclasse | Código repetido |
| Métodos `static` | `Formatacao` | Decimais, euros e datas saem sempre iguais, no ecrã e no CSV | `String.format` em cada classe | Código repetido, e o separador decimal mudava com a língua do computador |

### Escolhas que o enunciado não define

- **Dois ficheiros:** `equipamentos.csv` e `contratos.csv`, porque as colunas são diferentes.
- **Separador:** ponto e vírgula, porque a vírgula é usada nos números decimais.
- **Acentos:** os ficheiros começam com uma marca UTF-8, para os programas de folha de cálculo os lerem bem.
- **Textos com `;`, aspas ou mudança de linha:** ficam entre aspas, como é regra no formato CSV.
- **Ficheiros anteriores:** são substituídos, e a mensagem avisa.
- **Limitação conhecida:** se só `contratos.csv` não puder ser escrito, `equipamentos.csv` já foi atualizado. Basta exportar de novo.
- **Limitação aceite:** num computador com formato regional árabe, os algarismos dos decimais e das datas saem em árabe. Em português, inglês, francês e alemão da Suíça sai tudo igual.

### Revisão e testes

- **Primeira versão:** 1854 verificações da etapa 7, todas passaram. O revisor confirmou os requisitos R1 a R28, sem problemas críticos.
- **Corrigido:**
  - os decimais saíam com ponto num computador em inglês;
  - havia código de formatação repetido (passou para `Formatacao`);
  - as posições dos campos do CSV eram números soltos (passaram a constantes);
  - havia quatro getters sem uso (apagados).
- **Novo teste, etapas 1 a 7:** 2774 verificações, 2766 passaram. As 8 falhas são as 6 aceites na etapa 1 e 2 do formato árabe. Com o formato inglês dos Estados Unidos, os resultados foram os mesmos.
- **Depois deste teste** só mudaram o texto da mensagem da exportação e um comentário, verificados com uma exportação à parte.
- **Por confirmar:** abrir os ficheiros no Excel e escrever acentos à mão na consola do IntelliJ.

## Etapa 8 — Entrega (R29 a R32)

| Decisão | Porquê | Alternativa | Motivo para a rejeitar |
|---|---|---|---|
| Dois diagramas de classes | As classes da empresa e as da consola leem-se em separado | Um só diagrama | As 23 classes numa página ficavam ilegíveis |
| Relatório em `RELATORIO.md` e PDF | O texto edita-se no `.md` e o PDF é gerado a partir dele | Só PDF | Era difícil de corrigir |
| ZIP só com o necessário | O enunciado pede os ficheiros para compilar e executar e o relatório em PDF | Pasta inteira do projeto | Levava ficheiros de trabalho e compilados |

### Revisão e testes

- **ZIP de ensaio:** extraído, compilado e executado em Git Bash, PowerShell e cmd, sem falhas. Tem 28 ficheiros e nenhum dado pessoal.
- **Etapas 1 a 7, com o código do ZIP:** 2774 verificações, 2766 passaram. As 8 falhas são as já aceites.
- **Por etapa:** 149, 215, 135, 402, 326, 445 e 1102.
  - A etapa 5 passou de 324 para 326 com dois testes a equipamentos com a mesma descrição.
  - A etapa 7 passou de 1854 para 1102 porque os ficheiros em formato inglês passaram a ser comparados inteiros, e não campo a campo.
- **Corrigido depois da revisão:** legendas e ligações dos diagramas, explicação das classes de apoio, limitações ao cancelar e exemplo do README. O código não mudou.
- **Por confirmar:** abrir os CSV no Excel, escrever acentos na consola do IntelliJ e repetir a verificação no ZIP final.

## Depois da etapa 8 — Reativar clientes

O enunciado só pede para registar, inativar e editar clientes (R20). Esta opção não é um requisito: foi acrescentada por decisão do aluno.

| Conceito | Onde | Porquê | Alternativa | Motivo para a rejeitar |
|---|---|---|---|---|
| Encapsulamento | `Cliente.reativar()` | O cliente só muda de situação por métodos próprios, que recusam reativar um cliente já ativo | `setAtivo(boolean)` | Aceitava inativar ou reativar duas vezes, sem aviso |
| Método na empresa | `AlugaMais.reativarCliente(numero)` | Procura o cliente pelo número, tal como `inativarCliente` | Chamar `reativar()` diretamente no menu | Ficava diferente das outras operações sobre clientes |
| Opção no menu | `MenuClientes`, opção 4 | Fica ao lado de "Inativar cliente" | Reativar ao editar o cliente | Misturava a correção de dados com a mudança de situação |

- **Porquê:** um cliente inativado por engano nunca mais podia fazer contratos. Também não podia ser registado de novo, porque o NIF já existia.
- **Confirmação:** reativar não a pede, porque se desfaz com "Inativar cliente". Inativar continua a pedi-la, mas já não avisa que é definitivo.
- **Menu:** "Listar clientes" passou da opção 4 para a 5.

### Revisão e testes

- **Revisor:** nenhum problema crítico ou médio.
- **Corrigido:**
  - reativar um cliente já ativo mostrava "Erro: ...", e inativar um já inativo mostrava uma mensagem simples (ficaram iguais);
  - uma frase do relatório não explicava o que o cliente inativo deixava de poder fazer.
- **Aceite:** "Inativar" e "Reativar" mostram todos os clientes, porque cada linha diz se o cliente está ativo ou inativo.
- **Novo teste, depois das correções:** 125 verificações da reativação (81 às classes e 44 aos menus), todas passaram.
- **Etapas 1 a 7:** as mesmas 2774 verificações, 2766 passaram. As 8 falhas são as já aceites. Nos testes dos menus só mudaram o número da opção "Listar clientes" e a pergunta de inativar.
- **Total:** 2899 verificações, 2891 passaram.

## Etapa 9 — Janelas: base e clientes

O enunciado não pede janelas. Foram acrescentadas por decisão do aluno, e a versão da consola mantém-se.

| Conceito | Onde | Porquê | Alternativa | Motivo para a rejeitar |
|---|---|---|---|---|
| Swing | `JanelaPrincipal`, `Painel`, `Formulario`, `Tabela` | Já vem com o JDK | JavaFX | Tinha de ser instalado em cada computador |
| Duas classes de arranque | `Main` e `MainGrafico` | A versão da consola fica como estava | Uma pergunta ao iniciar | Obrigava a passar pela consola para abrir as janelas |
| Reutilizar as classes da empresa | `PainelClientes` usa `AlugaMais` | As regras são as mesmas nas duas versões | Repetir as regras nas janelas | Código repetido, que podia deixar de bater certo |
| Classe abstrata | `Painel`, com `executar(comando)` e `atualizar()` | Botões, erros e atualização são iguais em todos os separadores, como em `Menu` | Escrever tudo em cada separador | Código repetido em três classes |
| Classe abstrata | `Formulario`, com `guardar()` | Depois de um erro, volta a abrir com o que já estava escrito | Fechar o formulário e mostrar o erro | O utilizador tinha de escrever tudo outra vez |
| Interface `ActionListener` | `Painel.actionPerformed` | O Java chama este método quando se clica num botão | Lambdas | Fora da matéria e mais difíceis de explicar |
| Herança de classes do Java | `Tabela` herda de `JTable` | Acrescenta só o que falta: ser de leitura e devolver o número escolhido | Configurar um `JTable` em cada separador | Código repetido |
| Métodos `static` | `Conversao` | A consola e as janelas leem números e datas com as mesmas regras | Copiar os formatos para as janelas | Código repetido |

- **`Consola`:** os formatos dos números e das datas passaram para `Conversao`. As mensagens são as mesmas.
- **`Cliente`:** novo método `obterSituacao()`, como em `Contrato`. O texto já existia em `toString()`.
- **Dados:** cada versão guarda os seus em memória. Não os partilham.
- **Atualizar tudo:** depois de cada clique, a janela atualiza todos os separadores. É simples e nunca mostra dados antigos.
- **Linha escolhida:** mantém-se depois de atualizar. A tabela procura-a pelo número, e não pela posição.
- **Mensagens e formulários:** usam `JOptionPane`, que já traz a janela e os botões. Uma janela própria (`JDialog`) dava mais código.
- **Cursor no primeiro campo:** o formulário abre sem botão inicial. Por isso, o Enter dentro de um campo não carrega em OK.
- **`catch (Exception)` em `MainGrafico`:** mudar o aspeto pode lançar quatro exceções diferentes, e nenhuma impede o programa de funcionar.

### Limitações aceites

- Fechar a janela perde os dados sem aviso, tal como "Sair" na consola.
- As janelas são criadas diretamente em `main`. O Swing recomenda `invokeLater`, que precisa de lambdas ou da interface `Runnable`, fora da matéria aprovada.
- Um texto muito comprido aparece cortado na tabela. Vê-se todo ao alargar a coluna ou a janela.
- Um texto que comece por `<html>` aparece formatado na tabela. O valor guardado está certo.

### Revisão e testes

- **Revisor:** nenhum problema crítico e 1 médio.
- **Corrigido:**
  - o formulário abria com o cursor no botão OK, e não no primeiro campo;
  - com a tabela vazia, a mensagem pedia para escolher uma linha;
  - um número ou uma data com espaços nas pontas seria recusado nas janelas (`Conversao` passou a retirá-los);
  - a condição para inativar era difícil de ler;
  - a coluna do número ocupava espaço a mais.
- **Novo teste, depois das correções:** 564 verificações (444 às janelas e 120 a `Conversao`), todas passaram.
- **Consola:** as mesmas 2899 verificações, 2891 passaram. As 8 falhas são as já aceites.

## Etapa 10 — Janelas: equipamentos

| Conceito | Onde | Porquê | Alternativa | Motivo para a rejeitar |
|---|---|---|---|---|
| Herança | `PainelEquipamentos` herda de `Painel` | Só diz o que faz cada botão e o que mostra a tabela | Copiar `PainelClientes` | Repetia os botões, os erros e a atualização |
| Um formulário para as 4 subcategorias | `FormularioEquipamento` | Os seis campos comuns escrevem-se uma vez; os próprios só aparecem quando se aplicam | Um formulário por subcategoria | Quatro classes quase iguais, em vez de uma |
| Validar antes de alterar | `editarEquipamento()` | Um erro num campo não deixa o equipamento meio alterado | Mudar um campo de cada vez | Os primeiros campos ficavam mudados e os outros não |
| Leitura na classe comum | `lerTexto`, `lerInteiro`, `lerPositivo` e `lerNaoNegativo`, em `Formulario` | Cada mensagem de erro diz qual é o campo | Tratar os erros em cada campo | Código repetido |
| Constante em cada subclasse | `SUBCATEGORIA` | O menu, a janela e a classe usam o mesmo texto | Escrever o texto em cada sítio | Bastava um erro de escrita para deixar de funcionar |
| `Map` com listas | "Disponíveis por categoria" mostra uma tabela por cada chave | Reutiliza `obterDisponiveisPorCategoria()` | Separar as categorias na janela | Repetia o que `AlugaMais` já faz |

- **Subcategoria:** escolhe-se antes de abrir o formulário e não se pode mudar ao editar, como na consola.
- **Editar:** mostra todos os campos de uma vez. Na consola, escolhe-se um campo de cada vez.
- **Ver detalhes:** mostra os dados próprios da subcategoria, que não cabem na tabela.
- **Manutenção:** escolhe-se o equipamento na tabela. Se o estado não o permitir, aparece o erro.
- **`instanceof` no formulário:** só para ler e mudar os dados próprios, como no menu da consola. Num registo novo ainda não há objeto, por isso compara-se a subcategoria escolhida.
- **`get` dos dados próprios:** tinham sido apagados na etapa 7 por não terem uso. Voltaram, porque o formulário tem de mostrar os valores atuais.
- **Repetição aceite:** registar e editar leem os mesmos seis campos. Juntá-los exigia uma classe só para os transportar.

### Limitações aceites

- Um texto com " | " ou muito comprido aparece mal em "Ver detalhes". O valor guardado está certo.
- A lista das 4 subcategorias está no menu e na janela. Uma subcategoria nova obriga a mudar as duas.

### Revisão e testes

- **Primeira versão:** 5310 verificações do separador, todas passaram. O revisor não encontrou problemas críticos e apontou 3 médios.
- **Corrigido:**
  - ao editar uma máquina pesada, o erro da capacidade de carga aparecia antes dos campos anteriores;
  - o formulário ia buscar os valores ao array do CSV (passou a usar `get`);
  - "Não há equipamentos disponíveis" aparecia como erro;
  - na caixa "Necessita de operador" só se podia clicar no quadrado;
  - ao estreitar a janela, os botões podiam ficar escondidos (passou a haver um tamanho mínimo).
- **Novo teste, depois das correções:** 5326 verificações da etapa 10 e 564 da etapa 9, todas passaram.
- **Consola:** as mesmas 2899 verificações, 2891 passaram. As 8 falhas são as já aceites.

## Etapa 11 — Janelas: contratos, consultas e exportação

| Conceito | Onde | Porquê | Alternativa | Motivo para a rejeitar |
|---|---|---|---|---|
| Um formulário para dois usos | `FormularioAluguer` | Criar um contrato e simular pedem os mesmos dados; só o cliente é diferente | Dois formulários | Código repetido |
| Dois construtores | `FormularioAluguer(equipamentos)` e `FormularioAluguer(clientes, equipamentos)` | O primeiro serve para simular e o segundo para criar um contrato | Um só, com `null` em vez dos clientes | Menos claro para quem o usa |
| Polimorfismo | `ajustarCampos()` | Pergunta ao equipamento se tem transporte e operador, sem saber de que tipo é | `instanceof` | Uma subcategoria nova obrigava a mudar o formulário |
| Interface `ActionListener` | `FormularioAluguer` e `JanelaPrincipal` | A caixa de escolha e o botão de exportar também avisam quem os trata | Outro tipo de aviso do Swing | Mais uma interface para aprender |
| Herança e método `static` | `TabelaContratos` herda de `Tabela` e tem `criarLinhas` | Os dois históricos criam esta tabela; o separador, que já tem a sua, usa só as colunas e as linhas | Criar as linhas em cada painel | Código repetido em três sítios |
| Métodos `static` | `Dialogo` | Mensagens, erros e perguntas aparecem sempre da mesma forma | `JOptionPane` em cada classe | Código repetido |
| Reutilizar uma classe | `CustoAluguer` na simulação e na confirmação | O valor confirmado é o mesmo que fica no contrato | Fazer as contas na janela | Risco de valores diferentes |

- **Separador "Contratos ativos":** só mostra os ativos. Os terminados veem-se nos históricos, como na consola.
- **Históricos:** abrem-se no separador do cliente ou do equipamento, depois de escolher a linha.
- **Operador obrigatório:** a caixa aparece marcada e bloqueada, com o texto "Obrigatório nesta máquina".
- **KM:** o campo fica bloqueado quando o equipamento não tem transporte.
- **Mensagem da exportação:** passou para `ExportadorCsv.MENSAGEM`, para as duas versões mostrarem o mesmo texto.
- **`mostrarHistorico` em `Painel`:** serve só para os clientes e os equipamentos, mas assim não se repete nos dois.
- **`obterIdentificacao()`:** novo em `Cliente` e `Equipamento`. O texto "número - nome" estava repetido em sete classes.
- **Confirmar o contrato:** a pergunta mostra o cliente, o equipamento, as datas e os custos, porque o formulário já fechou.

### Limitações aceites

- Responder "Não" à confirmação perde os dados do formulário, como na consola.
- Uma descrição muito comprida (cerca de 200 letras) deixa o formulário do aluguer mais largo do que o ecrã.
- Escolher outra vez um equipamento na caixa desmarca o operador quando ele é facultativo. O custo do operador, na confirmação, mostra se ficou incluído.
- Os nomes compridos aparecem cortados na tabela dos contratos.

### Revisão e testes

- **Primeira versão:** 1733 verificações da etapa 11, todas passaram. O revisor não encontrou problemas críticos e apontou 2 médios.
- **Melhorado:**
  - a confirmação do contrato só mostrava os custos;
  - o texto "número - nome" estava repetido (passou para `obterIdentificacao()`);
  - terminar um contrato não dava nenhum aviso;
  - a mensagem da tabela vazia dizia "ainda", mesmo depois de já ter havido contratos;
  - o mesmo `catch` estava repetido três vezes em `Formulario` (passou para `criarErro`).
- **Novo teste, depois das melhorias:** 1853 verificações da etapa 11, 5326 da etapa 10 e 564 da etapa 9, todas passaram.
- **Consola:** as mesmas 2899 verificações, 2891 passaram. As 8 falhas são as já aceites.
- **Mesmo resultado nas duas versões:** com os mesmos dados, os custos, os históricos, as cauções e os CSV são iguais.
- **Erros postos de propósito numa cópia (na primeira versão):** 6, todos detetados pelos testes.

## Etapa 12 — Entrega com as duas versões

| Decisão | Porquê | Alternativa | Motivo para a rejeitar |
|---|---|---|---|
| Um terceiro diagrama, só com as janelas | Cada figura mostra uma parte do programa | Juntar as janelas ao diagrama da consola | Ficava com demasiadas classes numa só figura |
| Duas imagens das janelas no relatório | Mostram a tabela, os botões, um formulário e a confirmação | Uma imagem de cada janela | Ocupavam várias páginas e eram parecidas |
| Requisitos com as classes das duas versões | Vê-se onde cada funcionalidade está na consola e nas janelas | Uma tabela por versão | As regras são as mesmas, por isso repetia quase tudo |

- **Imagens:** foram tiradas da aplicação, com clientes e equipamentos inventados.
- **ZIP:** tem as duas versões, e compilam-se com o mesmo comando.

### Revisão e testes

- **Revisor:** nenhum problema crítico, 6 médios e 12 menores, todos na documentação.
- **Corrigido:**
  - o relatório descrevia a validação da consola como se fosse igual nas janelas;
  - faltava a frase do enunciado que cria a dúvida do operador ("valor total do aluguer");
  - dizia que todos os valores esperados tinham sido calculados à mão, o que era um exagero;
  - faltava explicar que as janelas herdam de classes do Swing;
  - faltavam os formulários e alguns separadores na tabela de requisitos;
  - as ligações e as legendas dos diagramas.
- **ZIP de ensaio:** 42 ficheiros, sem dados pessoais. Extraído, compilado e executado em Git Bash, PowerShell e cmd, com `Main` e `MainGrafico`, sem falhas.
- **Percurso completo com o código do ZIP:** 50 verificações na consola e 58 nas janelas, todas passaram. Os CSV das duas versões são iguais.
- **Consola, com o código do ZIP:** as mesmas 2899 verificações, 2891 passaram. As 8 falhas são as já aceites.
- **Janelas:** as verificações das etapas 9 a 11 não foram repetidas, porque o código não mudou desde então.
- **Por confirmar:** abrir os CSV no Excel, escrever acentos na consola do IntelliJ e repetir a verificação no ZIP final.

## Etapa 13 — Página inicial, logotipo e atalhos

Pedida pelo aluno depois da etapa 12, só para a versão com janelas. O enunciado não a pede.

A etapa 14 mudou parte disto: saiu o atalho dos equipamentos, a barra do filtro passou a título e o botão de exportar foi para a página inicial.

| Conceito | Onde | Porquê | Alternativa | Motivo para a rejeitar |
|---|---|---|---|---|
| Bloquear um ficheiro | `InstanciaUnica` | A aplicação só abre uma vez; o Windows liberta o ficheiro ao fechar, mesmo depois de um erro | Ocupar uma porta (`ServerSocket`) | Se outro programa usasse a porta, a aplicação não abria |
| Atributo `static` | `InstanciaUnica.ficheiro` | O ficheiro fica reservado enquanto a aplicação estiver aberta | Variável dentro do método | O Java podia fechar o ficheiro e o bloqueio perdia-se |
| Desenhar um componente | `Logotipo` e `Cartao`, em `paintComponent` | Não são precisos ficheiros de imagem, e o comando para compilar fica igual | Ficheiro PNG | O `javac` não o copia para `out/` |
| Herança | `Cartao` herda de `JButton` | Muda só o desenho; o clique e o teclado já funcionam | Um `JPanel` com o rato tratado à mão | Mais uma interface e não funcionava com o teclado |
| `CardLayout` | `JanelaPrincipal` | Mostra uma página de cada vez: a inicial ou a dos separadores | Duas janelas | Obrigava a abrir e a fechar janelas |
| Constantes | `Estilo` | As cores e as letras são iguais em todo o lado | Escrever as cores em cada classe | Mudar uma cor obrigava a mudar vários ficheiros |
| `DefaultTableCellRenderer` | Cabeçalho azul, em `Tabela` | O aspeto do Windows não deixa mudar a cor do cabeçalho; assim troca-se quem o desenha | Deixar o cabeçalho normal | Não ficava com as cores da marca |
| Interação entre objetos | `PainelClientes` pede a `JanelaPrincipal` para abrir os contratos do cliente | Só a janela conhece os três separadores | `PainelClientes` conhecer `PainelContratos` | Os separadores ficavam dependentes uns dos outros |

- **Contratos de um cliente:** o botão "Contratos ativos", nos clientes, abre esse separador só com os contratos da pessoa escolhida. "Mostrar todos" retira o filtro.
- **Ideias acrescentadas:** o mesmo atalho nos equipamentos, os números nos cartões e "Criar contrato" com esse cliente ou equipamento já escolhido.
- **Abrir pela página inicial** mostra sempre todos os contratos. Ao mudar de separador, o filtro mantém-se, e a barra por cima da tabela avisa.
- **Símbolo:** a cabeça de um parafuso com a ranhura em "+", para juntar a construção e o "Mais" do nome.
- **Exportar:** o botão passou do fundo para o topo da página dos separadores.
- **Contrato que não passa no filtro:** depois de o criar, o filtro sai, para o contrato novo não ficar escondido.
- **Cliente inativo:** com o filtro nesse cliente, "Criar contrato" dá um erro. Sem isso, o formulário abria com outra pessoa escolhida.
- **Tamanho mínimo da janela:** passou a 1080 por 520, para caberem os oito botões dos equipamentos.
- **Consola:** não mudou.

### Limitações aceites

- Se a pasta temporária não estiver acessível, não se sabe se a aplicação já está aberta, e ela abre na mesma.
- O filtro de um equipamento mostra um contrato, no máximo, porque um equipamento alugado não pode ser alugado outra vez.
- Com um nome de cerca de 100 letras e a janela no tamanho mínimo, o botão "Mostrar todos" fica tapado. O cartão "Contratos ativos" também retira o filtro.
- Com o filtro num equipamento que não está disponível, "Criar contrato" abre com outro. A confirmação mostra qual é.

### Revisão e testes

- **Revisor:** nenhum problema crítico, 3 médios e 8 menores.
- **Corrigido:**
  - com o filtro num cliente inativo, o formulário abria com outra pessoa escolhida;
  - um contrato novo podia ficar escondido pelo filtro;
  - o equipamento do filtro não vinha escolhido no formulário;
  - o texto das cauções não dizia que contava todos os clientes;
  - com o número 1, os cartões diziam "1 clientes ativos";
  - as posições do desenho dos cartões não tinham nome (passaram a constantes);
  - com a janela muito baixa, os cartões encolhiam até desaparecer.
- **Etapa 13, depois das correções:** 2878 verificações, todas passaram. Incluem abrir a aplicação duas vezes, ao mesmo tempo e depois de terminada à força.
- **Etapas 9, 10 e 11:** as mesmas 564, 5326 e 1853 verificações, todas passaram. Só se adaptaram à página inicial, aos botões novos, aos tamanhos e ao texto das cauções.
- **Consola:** as mesmas 2899 verificações, 2891 passaram. As 8 falhas são as já aceites.
- **Erros postos de propósito numa cópia:** 3, todos detetados pelos testes.

## Etapa 14 — Botões e pesquisa

Pedida pelo aluno depois da etapa 13, só para a versão com janelas. O enunciado não a pede.

| Conceito | Onde | Porquê | Alternativa | Motivo para a rejeitar |
|---|---|---|---|---|
| Herança | `Botao` herda de `JButton` | Muda só o desenho; serve para os separadores, a coluna da direita e a página inicial | Mudar as cores de cada `JButton` | O aspeto do Windows não deixa mudar o fundo |
| Classe abstrata | Pesquisa em `Painel` | Escreve-se uma vez e serve para os três separadores | Uma pesquisa em cada separador | Código repetido |
| Redefinir um método | `limparFiltros()` | Os equipamentos limpam também a subcategoria e os contratos limpam o cliente; `super` limpa o texto | Um método diferente em cada um | "Mostrar todos" tinha de saber em que separador está |
| `Map` | Painéis e botões dos separadores, em `JanelaPrincipal` | Pelo nome encontra-se o painel a abrir e o botão a pôr em destaque | Um atributo para cada um | Três `case` iguais; um separador novo obrigava a mudar vários métodos |
| `CardLayout` | Separadores | Permite usar os botões da marca | `JTabbedPane` com cores | O aspeto do Windows não deixa mudar as cores |
| `ActionListener` | Enter, "Pesquisar" e caixa da subcategoria | Já estava aprovado | Pesquisar a cada letra (`DocumentListener`) | Mais uma interface fora da matéria |

- **Logotipo:** está dentro de um botão sem texto. Assim o clique e o teclado já funcionam, sem tratar do rato à mão.
- **Topo:** "Página inicial" deu lugar ao logotipo e "Exportar para CSV" passou para a página inicial.
- **Equipamentos:** saiu o atalho para os contratos, e com ele o filtro por equipamento. O registo e a manutenção ficaram, porque o enunciado os pede.
- **"Ver contratos ativos":** era "Contratos ativos", mas esse nome já está no botão do separador.
- **Pesquisa:** procura em todas as colunas da linha, sem distinguir maiúsculas. O título diz quantas linhas aparecem.
- **Filtros:** abrir um separador mostra sempre tudo. Depois de um registo também, para o elemento novo não ficar escondido.
- **Colunas das tabelas:** a largura passou a depender do texto, para se distinguir "Ferramenta manual" de "Ferramenta elétrica".
- **Tamanho:** a janela abre com 1240 por 660, no mínimo 1080 por 560.
- **Consola:** não mudou, por isso não tem pesquisa.

### Limitações aceites

- A pesquisa distingue os acentos: "jose" não encontra "José".
- Pesquisar "ativo" também encontra "Inativo", porque o texto está lá dentro.
- Uma coluna alargada à mão volta à largura calculada depois de cada operação.
- Um nome de cliente muito comprido (cerca de 80 letras com a janela no mínimo) corta o título e esconde a quantidade.
- A pesquisa não encontra a potência nem o combustível, porque só aparecem em "Ver detalhes".

### Revisão e testes

- **Revisor:** nenhum problema crítico, 2 médios e 7 menores.
- **Corrigido:**
  - um texto escrito sem carregar em Enter filtrava a tabela ao usar outro botão;
  - `JanelaPrincipal` repetia o mesmo `case` para cada separador (passou a usar um `Map`);
  - o botão "Contratos do cliente" parecia incluir os contratos terminados (passou a "Ver contratos ativos");
  - comentários pouco claros, nomes repetidos como texto e um resto do `JTabbedPane`.
- **Etapas 13 e 14, depois das correções:** 4724 verificações, todas passaram. As da etapa 13 foram adaptadas à interface nova.
- **Etapas 9, 10 e 11:** as mesmas 564, 5326 e 1853 verificações, adaptadas à interface nova, todas passaram.
- **Consola:** as mesmas 2899 verificações, 2891 passaram. As 8 falhas são as já aceites.
- **Erros postos de propósito numa cópia:** 3, todos detetados pelos testes.

## Etapa 15 — Formulários e exportação

Pedida pelo aluno depois da etapa 14.

| Conceito | Onde | Porquê | Alternativa | Motivo para a rejeitar |
|---|---|---|---|---|
| Classe abstrata | `Formulario` com uma janela própria (`JDialog`) | O erro aparece lá dentro e a janela não fecha; serve para todos os formulários | `JOptionPane`, como antes | Fecha sempre ao carregar em OK |
| Herança | `CampoNif` herda de `JTextField` e redefine `processKeyEvent` | Avisa enquanto se escreve | `DocumentListener` ou `KeyListener` | Mais uma interface fora da matéria |
| Validação num só sítio | `Validacao.validarEmail`, usada em `Cliente` | Vale nas duas versões, e nenhum cliente fica com um email errado | Validar só no formulário | A consola aceitava emails errados |
| Constante com um array | `MaquinaConstrucao.COMBUSTIVEIS` | As opções são fixas | Escrever as opções no formulário | Os dados da máquina pertencem à máquina |
| Reutilizar o que há | `FormularioExportar` herda de `Formulario` | Erros, OK e Cancelar já estavam feitos | Uma janela à parte | Código repetido |
| `FileDialog` | `Dialogo.escolherFicheiroCsv` | É a janela do Windows: já é conhecida e pergunta antes de substituir | `JFileChooser` | Era preciso perguntar antes de substituir, e tinha um aspeto diferente das outras janelas do Windows |

- **Email:** texto, `@`, texto, um ponto e pelo menos duas letras. Não se verifica se o endereço existe.
- **Combustíveis:** gasóleo, gasolina, GPL e eletricidade. O enunciado não dá uma lista. Na consola continua a escrever-se.
- **Exportar:** só equipamentos e contratos, como no enunciado. O botão passou a "Exportar dados".
- **Cancelar ao guardar:** os sítios escolhem-se todos antes de escrever. Assim, ao cancelar, nenhum ficheiro é criado.
- **Consola:** só mudaram a validação do email e a mensagem do NIF com letras. A exportação ficou igual.

### Limitações aceites

- A janela de guardar aparece na língua do Windows.
- Se os equipamentos forem escritos e os contratos falharem, o primeiro ficheiro fica criado, como na consola.
- Um email estranho mas com a forma certa, como "-@x.pt", é aceite.

### Revisão e testes

- **Revisor:** nenhum problema crítico, 1 médio e 6 menores.
- **Corrigido:**
  - a mensagem de "ficheiro aberto noutro programa" aparecia cortada na janela de exportar;
  - o aviso do NIF podia apagar o erro de outro campo ou não voltar a aparecer;
  - emails como "ana..silva@empresa.pt" eram aceites;
  - código repetido em `MenuClientes`, e a mensagem da consola passou de `ExportadorCsv` para `MenuPrincipal`;
  - encontrado pelo testador: com nomes de ficheiro compridos, a mensagem ainda perdia a última linha.
- **Etapa 15, depois das correções:** 3137 verificações, todas passaram.
- **Etapas 13 e 14:** as mesmas 4724 verificações, adaptadas à interface nova, todas passaram.
- **Etapas 9, 10 e 11:** 564, 5202 e 1853 verificações, todas passaram. A etapa 10 tem menos 124, porque já não se pode escrever um combustível errado.
- **Consola:** as mesmas 2899 verificações, 2891 passaram. As 8 falhas são as já aceites.
- **Erros postos de propósito numa cópia:** 3, todos detetados pelos testes.

## Etapa 16 — Pesquisa e calendário no aluguer

Pedida pelo aluno depois da etapa 15. Vale para criar um contrato e para simular um custo, porque o formulário é o mesmo.

| Conceito | Onde | Porquê | Alternativa | Motivo para a rejeitar |
|---|---|---|---|---|
| Herança | `CampoPesquisa` herda de `JTextField` e redefine `processKeyEvent` | Filtra enquanto se escreve, com a mesma técnica de `CampoNif` | Carregar num botão "Pesquisar" | Mais um passo num formulário já comprido |
| Uma classe para dois usos | `CampoPesquisa`, no cliente e no equipamento | Só conhece textos, por isso serve para os dois | Uma pesquisa para cada um | Código repetido |
| `Map` de listas | `FormularioAluguer.equipamentosPorSubcategoria` | Pela subcategoria encontra-se logo a lista dos seus equipamentos | Percorrer todos a cada escolha | Repetia a mesma procura |
| Herança | `Calendario` herda de `JPopupMenu` | Aparece por baixo do campo e fecha ao clicar fora | O calendário do Windows | O Java não lhe chega sem bibliotecas externas |
| Datas | `Calendario`, com `lengthOfMonth` e `getDayOfWeek` | O Java sabe os dias de cada mês e os anos bissextos | Fazer essas contas | Mais código e mais erros |
| Composição | `CampoData` junta um campo e um botão | O formulário trata os dois como um só | Pôr o botão em `FormularioAluguer` | Repetia-se em cada data |

- **Limite de 10:** a lista mostra 10 linhas de cada vez. As outras aparecem com a barra de deslocamento, para se poder chegar a todos.
- **Pesquisa do cliente:** pelo número, nome ou NIF. O NIF também distingue clientes com o mesmo nome.
- **Pesquisa do equipamento:** pelo número, descrição, marca ou modelo, dentro da subcategoria escolhida.
- **Escolha sempre à vista:** o formulário abre sem cliente nem equipamento escolhidos. Escrever na pesquisa nunca muda a escolha, para não ficar outro cliente sem se notar. Escolhe-se na lista, ou com Enter quando só resta uma opção.
- **Subcategorias:** só aparecem as que têm equipamentos para escolher.
- **Datas:** continuam a poder escrever-se.
- **Esc:** com uma lista ou um calendário aberto, fecha só isso e não o formulário.
- **Consola:** não mudou.

### Limitações aceites

- A pesquisa distingue os acentos, como nos separadores.
- Os textos muito compridos aparecem cortados na caixa. A pergunta de confirmação mostra-os inteiros.
- Voltar a escolher a mesma subcategoria limpa o equipamento, os KM e o operador.
- As setas só percorrem a lista depois de passar para ela com Tab.

### Revisão e testes

- **Revisor:** nenhum problema crítico, 4 médios e 9 menores.
- **Corrigido:**
  - corrigir um erro de escrita na pesquisa podia deixar escolhido outro cliente ou equipamento;
  - o primeiro cliente já vinha escolhido;
  - "Com operador" desmarcava-se durante a pesquisa;
  - Esc fechava o formulário com o calendário aberto;
  - encontrado pelo testador: um texto com um só resultado trocava a escolha. Por isso, escrever deixou de escolher;
  - encontrado pelo testador: os nomes com mais de 20 letras apareciam cortados. Agora cabem cerca de 33.
- **Etapa 16, depois das correções:** 5651 verificações, todas passaram. Na primeira passagem e numa das quatro repetições houve falhas, em que listas abertas se fecharam sozinhas. A causa provável é outro programa ter ficado à frente durante o teste, mas não ficou provado.
- **Etapas 11 e 13 a 15:** 1858, 4732 e 3152 verificações, adaptadas ao formulário novo, todas passaram.
- **Etapas 9 e 10 e consola:** repetidas antes da última correção, que não mexe no que elas usam: 564, 5202 e 2899 verificações. As 8 falhas da consola são as já aceites.
- **Erros postos de propósito numa cópia:** 3, todos detetados pelos testes.

## Etapa 17 — Dados guardados e botões

Pedida pelo aluno depois da etapa 16.

| Conceito | Onde | Porquê | Alternativa | Motivo para a rejeitar |
|---|---|---|---|---|
| Guardar objetos | `Armazenamento`, com `Serializable` | Guarda a empresa inteira, com as ligações entre os objetos | Ficheiros de texto | Era preciso converter cada linha e voltar a ligar os contratos |
| Guardar numa classe abstrata | `Painel.actionPerformed` e `Menu.mostrar` | Todas as operações passam por ali, por isso nenhuma fica por guardar | Guardar em cada operação | Código repetido e fácil de esquecer |
| Método `static` | `continuarDepoisDe`, em `Cliente`, `Equipamento` e `Contrato` | O contador é da classe e não vai para o ficheiro | Deixar o contador em 1 | Os números repetiam-se |
| Herança | `BotaoAlternar` herda de `Botao` | Só junta o estar ligado ou desligado; o desenho já existia | `JToggleButton` | Obrigava a repetir o desenho |
| Arrays com a mesma ordem | `FormularioExportar` | Os três botões tratam-se num ciclo | Três atributos | O mesmo código três vezes |

- **Escrever num ficheiro novo:** só depois de estar completo é que o antigo é apagado. Se o computador se desligar a meio, um dos dois está inteiro.
- **Ficheiro estragado:** a aplicação avisa e não abre. Se começasse vazia, a primeira operação apagava os dados antigos.
- **Mesmo ficheiro para as duas versões:** só uma pode estar aberta, senão a última a guardar apagava o que a outra fez. O ficheiro reservado passou para a pasta dos dados.
- **Segunda abertura:** nas janelas termina sem aviso, como o aluno pediu. Na consola aparece uma linha, porque não há outra forma de perceber porque não abriu.
- **Combustível escrito na consola:** se não estiver na caixa das janelas, é juntado ao editar, para não ser trocado por outro.
- **Custos dos contratos:** vão para o ficheiro já calculados, por isso continuam fixos.
- **Disponíveis por categoria:** o botão filtra a própria tabela, com os da mesma categoria juntos. Por isso há uma coluna "Categoria".
- **Inativar / Reativar:** pergunta antes de inativar; reativar não precisa.
- **Exportar clientes:** o enunciado só pede equipamentos e contratos.

### Limitações aceites

- O ficheiro de dados não se lê num editor de texto.
- Ao mudar o nome de um atributo, é preciso mudar também o `serialVersionUID`. Senão, os ficheiros antigos leem-se com esse atributo vazio, sem aviso.
- Um valor alterado por fora no ficheiro de dados pode ser lido sem erro. Só são detetados os estragos que impedem a leitura.

### Revisão e testes

- **Revisor:** 1 problema crítico, 5 médios e 7 menores.
- **Corrigido:**
  - duas falhas seguidas ao guardar podiam apagar a única cópia dos dados;
  - editar um equipamento na consola só guardava ao voltar;
  - editar nas janelas trocava um combustível escrito na consola;
  - um contrato terminado só era guardado depois de fechar a mensagem;
  - encontrado pelo testador: na janela de exportar, Enter desligava "Clientes" em vez de fazer OK;
  - encontrado pelo testador: um tipo raro de ficheiro estragado não mostrava a mensagem de erro.
- **Etapa 17:** 1668 verificações, 1667 passaram. A que falha é a do valor alterado por fora.
- **Etapas 9 a 16:** 21 026 verificações nas janelas, adaptadas aos botões novos, todas passaram. Os testes das listas de pesquisa falham se houver várias janelas de teste ao mesmo tempo, também na etapa 16. Por isso contaram-se um de cada vez.
- **Consola:** as mesmas 2899 verificações, 2891 passaram. As 8 falhas são as já aceites.
- **Depois das duas últimas correções:** repetiram-se só as verificações da exportação, dos botões, do teclado, de guardar e de abrir duas vezes.
- **Erros postos de propósito numa cópia:** 4, todos detetados pelos testes.

## Etapa 18 — Pesquisa na caixa e perguntas

Pedida pelo aluno depois da etapa 17.

| Conceito | Onde | Porquê | Alternativa | Motivo para a rejeitar |
|---|---|---|---|---|
| Herança | `CaixaPesquisa` herda de `JComboBox` | A lista, a seta e o teclado já vêm feitos; só se junta a filtragem | Um campo e uma caixa separados, como na etapa 16 | O aluno quis escrever na própria caixa |
| Interação entre objetos | `CampoPesquisa` avisa a `CaixaPesquisa` | O campo sabe quando se escreve; a caixa sabe que opções mostrar | Tudo numa classe | O Java usa dois componentes: a caixa e o campo lá dentro |
| Reagir ao rato (`processMouseEvent`) | `CampoData` e `CampoPesquisa` | Carregar no campo abre o calendário ou a lista | Um botão com aspeto de campo | Deixava de se poder escrever a data |
| Redefinir um método | `pesquisar`, em `PainelContratos` | Só os contratos têm um filtro de cliente para tirar | Um `if` em `Painel` | `Painel` não sabe o que é um cliente |

- **Escrever nunca escolhe:** ao escrever, a caixa fica sem escolha até se carregar numa opção, usar as setas ou carregar em Enter com uma só opção. Assim, não se cria um contrato para a pessoa errada.
- **Sem "Mostrar todos":** pesquisar com o campo vazio mostra tudo. Nos contratos, também deixa de mostrar só os de um cliente.
- **Perguntas:** reativar um cliente e enviar para manutenção passaram a pedir confirmação. Se o equipamento não estiver disponível, aparece logo o erro, sem perguntar.
- **Ano de fabrico:** continua a escrever-se, por decisão do aluno. O enunciado pede só o ano, e não uma data.

### Limitações aceites

- Ao passar da data de início para a de fim com Tab, o calendário fica aberto até se escrever, carregar noutro sítio ou fazer OK. Um dia escolhido nele vai para a data de início.
- Se a pesquisa não encontrar nada, carregar no campo abre uma lista vazia.
- Um nome com mais de cerca de 33 letras não cabe inteiro na caixa. Vê-se o início, onde está o número.

### Revisão e testes

- **Revisor:** nenhum problema crítico, 2 médios e 7 menores.
- **Corrigido:**
  - o calendário da data de início ficava aberto ao escrever na outra data;
  - carregar nos botões do calendário tirava o cursor do campo;
  - encontrado pelo testador: um nome comprido alargava o formulário, que podia sair do ecrã;
  - encontrado pelo testador: com um só resultado e a lista fechada, Enter fazia OK antes de escolher e mostrava um erro. Agora só escolhe;
  - encontrado pelo testador: o calendário ficava aberto depois de um OK com erro.
- **Etapa 18:** 3695 verificações, todas passaram. Incluem 382 pedidos de OK ao acaso, que criaram 66 contratos, todos com o cliente e o equipamento que estavam à vista.
- **Etapas 9 a 17, nas janelas:** 17 453 verificações, todas passaram. Os testes da pesquisa antiga foram substituídos pelos novos.
- **Falhas por acaso:** quando outro programa ficou à frente a meio de um teste, o Windows fechou a lista ou o calendário. Esses testes foram repetidos sozinhos e passaram; na versão anterior acontecia o mesmo.
- **Dados partilhados e duas aberturas:** 657 e 123 verificações, todas passaram.
- **Antes das três correções do testador:** consola, 2891 de 2899, e falhas ao guardar, 122 de 123. As falhas são as já aceites e o código dessas partes não mudou.
- **Erros postos de propósito numa cópia:** 3, todos detetados pelos testes.
