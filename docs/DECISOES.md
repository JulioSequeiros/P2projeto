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
| `List` | `contratos` em `AlugaMais` | Os contratos são quase sempre percorridos: ativos, históricos, cauções e CSV | `Map`, como nos clientes | Só ajudava a terminar um contrato, que é a única pesquisa por número |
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
