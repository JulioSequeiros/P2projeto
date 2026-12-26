# Aluga Mais

Trabalho prático de Programação 2 (ERSC, ESTG-IPVC, 2026-2027).

## Objetivo

Aplicação Java para gerir os equipamentos, os clientes e os alugueres da "Aluga Mais",
uma empresa de aluguer de equipamentos para construção.

Tem duas versões: `Main` abre a da consola e `MainGrafico` a das janelas. A das janelas tem também pesquisa.

Permite:

- registar, editar, inativar e reativar clientes;
- registar e editar equipamentos, enviá-los para manutenção e recebê-los de volta;
- ver os equipamentos disponíveis, agrupados por categoria;
- criar, terminar e consultar contratos de aluguer;
- simular o custo de um aluguer, sem criar o contrato;
- ver o histórico de um cliente ou de um equipamento;
- ver o total de cauções depositadas por tipo de equipamento;
- exportar os equipamentos e os contratos para CSV.

## Como compilar e executar

É preciso o JDK. O projeto foi feito e testado com a versão 26.

### No IntelliJ IDEA

1. Abrir a pasta do projeto (**File > Open**).
2. Se for pedido, escolher um JDK instalado (**File > Project Structure > SDK**).
3. Abrir `src/Main.java` (consola) ou `src/MainGrafico.java` (janelas) e carregar no botão verde ao lado de `main`.

### Num terminal

Na pasta do projeto, onde está este ficheiro:

```
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
java -cp out MainGrafico
```

O primeiro comando compila, o segundo abre a versão da consola e o terceiro a das janelas.

Para usar a consola num terminal do Windows, executar antes `chcp 65001`. Sem isso, os acentos podem aparecer
e ficar guardados trocados.

## Como usar

- **Na consola:** escolhe-se uma opção pelo número. O `0` volta atrás ou sai e, ao pedir um cliente, um equipamento ou um contrato, cancela.
- **Nas janelas:** a página inicial tem um cartão para cada separador e o botão de exportar, e volta-se a ela carregando no logotipo. Só se pode abrir a aplicação uma vez. Cada botão faz uma operação. Para editar, terminar ou consultar um elemento, escolhe-se primeiro a linha na tabela. Para pesquisar, escreve-se parte do texto e carrega-se em Enter; com o campo vazio, volta a lista completa. Nos equipamentos, pode escolher-se só uma subcategoria. Nos clientes, "Ver contratos ativos" mostra só os contratos da pessoa escolhida. Os terminados veem-se no "Histórico" do cliente ou do equipamento.
- As datas escrevem-se como `31/01/2027`. Os decimais aceitam vírgula ou ponto.
- Os dados são guardados depois de cada operação, no ficheiro `AlugaMais/dados.ser` da pasta do utilizador. As duas versões partilham-nos, por isso só uma pode estar aberta de cada vez.
- Na consola, a exportação cria `equipamentos.csv` e `contratos.csv` na pasta onde o programa foi executado e substitui os anteriores. Nas janelas, escolhe-se o que exportar e onde guardar cada ficheiro.

Exemplo, na consola, da simulação de uma grua a 500 €/dia, com operador, durante 100 dias e com 50 KM
de transporte a 4 €/KM:

```
Simulação para o equipamento n.º 2 - Grua:
Dias: 100
Custo base: 50000,00 €
Custo com descontos (20%): 40000,00 €
Custo do operador: 15000,00 €
Custo de transporte: 200,00 €
Custo total: 55200,00 €
```

## Estrutura

| Pasta ou ficheiro | Conteúdo |
|---|---|
| `src/` | Código Java, com uma classe por ficheiro |
| `docs/RELATORIO.pdf` | Relatório, com os diagramas de classes e a tabela de requisitos |
| `P2projeto.iml` e `.idea/` | Configuração do projeto no IntelliJ |

## Classes

| Classe | O que faz |
|---|---|
| `Main` | Abre a versão da consola |
| `MainGrafico` | Abre a versão com janelas |
| `AlugaMais` | Guarda clientes, equipamentos e contratos, e aplica as regras da empresa |
| `Cliente` | Dados de um cliente e se está ativo |
| `Equipamento` (abstrata) | Dados comuns, estado, caução e custos |
| `Ferramenta` (abstrata) | Categoria das ferramentas |
| `FerramentaManual`, `FerramentaEletrica` | Desconto próprio; a elétrica tem potência |
| `MaquinaConstrucao` (abstrata) | Combustível e custo de transporte |
| `MaquinaLigeira`, `MaquinaPesada` | Desconto próprio; a pesada tem carga e operador |
| `Contrato` | Aluguer de um equipamento a um cliente |
| `CustoAluguer` | Custo discriminado, usado no contrato e na simulação |
| `Menu` (abstrata) | Parte comum a todos os menus |
| `MenuPrincipal`, `MenuClientes`, `MenuEquipamentos`, `MenuContratos` | Opções de cada menu |
| `Consola` | Lê e escreve na consola |
| `Seletor` | Mostra uma lista e pede um elemento pelo número |
| `InstanciaUnica` | Só deixa abrir a aplicação uma vez, na consola ou nas janelas |
| `JanelaPrincipal` | Janela com a página inicial e os três separadores |
| `PaginaInicial`, `Cartao` | Primeira página, com um cartão para cada separador e o botão de exportar |
| `Botao` | Botão com as cores do logotipo |
| `BotaoAlternar` | Botão que fica ligado (amarelo) ou desligado (azul) |
| `Logotipo`, `Estilo` | Desenho do logotipo; cores e letras de todas as janelas |
| `Painel` (abstrata) | Parte comum aos separadores: pesquisa, tabela, botões, erros e atualização |
| `PainelClientes`, `PainelEquipamentos`, `PainelContratos` | O que faz cada botão do separador e o que mostra a tabela |
| `Formulario` (abstrata) | Parte comum aos formulários; mostra o erro sem fechar |
| `FormularioCliente`, `FormularioEquipamento`, `FormularioAluguer` | Campos de cada formulário |
| `FormularioExportar` | Escolha do que se exporta e de onde se guarda |
| `CampoNif` | Campo que avisa quando se escrevem letras no NIF |
| `CaixaPesquisa` | Caixa de escolha que filtra as opções enquanto se escreve nela |
| `CampoPesquisa`, `EditorPesquisa` | O campo onde se escreve, dentro da `CaixaPesquisa` |
| `CampoData`, `Calendario` | Data escrita ou escolhida no calendário que abre ao carregar no campo |
| `Tabela`, `TabelaContratos` | Tabela só de leitura; a segunda tem as colunas dos contratos |
| `Dialogo` | Mostra mensagens, erros e perguntas nas janelas |
| `ExportadorCsv` | Escreve os três ficheiros CSV |
| `Armazenamento` | Guarda os dados num ficheiro e volta a lê-los |
| `Validacao` | Verifica textos, números, NIF, email e ano |
| `Conversao` | Transforma o texto escrito em números e datas |
| `Formatacao` | Escreve decimais, euros, datas e sim/não sempre da mesma forma |
| `OperacaoInvalidaException` | Erro com uma mensagem para o utilizador |
