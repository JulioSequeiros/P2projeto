# Aluga Mais

Trabalho prático de Programação 2 (ERSC, ESTG-IPVC, 2026-2027).

## Objetivo

Aplicação Java, na consola, para gerir os equipamentos, os clientes e os alugueres
da "Aluga Mais", uma empresa de aluguer de equipamentos para construção.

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
3. Abrir `src/Main.java` e carregar no botão verde ao lado de `main`.

### Num terminal

Na pasta do projeto, onde está este ficheiro:

```
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

No terminal do Windows, executar antes `chcp 65001`. Sem isso, os acentos podem aparecer
e ficar guardados trocados.

## Como usar

- Escolhe-se uma opção pelo número. O `0` volta atrás ou sai.
- Ao pedir um cliente, um equipamento ou um contrato, o `0` cancela.
- As datas escrevem-se como `31/01/2027`. Os decimais aceitam vírgula ou ponto.
- Os dados ficam só em memória: **perdem-se ao fechar o programa**.
- A exportação cria `equipamentos.csv` e `contratos.csv` na pasta onde o programa foi executado e substitui os anteriores.

Exemplo da simulação de uma grua a 500 €/dia, com operador, durante 100 dias e com 50 KM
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
| `Main` | Cria os objetos e abre o menu principal |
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
| `ExportadorCsv` | Escreve os dois ficheiros CSV |
| `Validacao` | Verifica textos, números, NIF e ano |
| `Formatacao` | Escreve decimais, euros, datas e sim/não sempre da mesma forma |
| `OperacaoInvalidaException` | Erro com uma mensagem para o utilizador |
