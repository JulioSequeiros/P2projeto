# Trabalho Prático de Programação 2 — "Aluga Mais"

Aplicação Java, na consola, para gerir equipamentos, clientes e alugueres de uma
empresa de aluguer de equipamentos de construção.
O enunciado está em `Enunciado Trabalho prático.pdf` e é a única fonte de requisitos.

## Matéria permitida

- Classes e objetos
- Encapsulamento
- Interação entre objetos
- Arrays
- Coleções: `List` e `Map`
- Herança e classes abstratas

Tudo o que não estiver nesta lista só pode ser usado depois de o aluno o aprovar.

### Matéria extra aprovada pelo aluno

- Datas (`LocalDate`, `ChronoUnit`): os dias de aluguer são a diferença entre duas datas.
- Escrita em ficheiros de texto (`PrintWriter`): exportação para CSV.
- Exceções (`try/catch`, `throw`, exceção própria): fator de valorização no enunciado.
- Swing (`JFrame`, `JPanel`, `JTable`, `JOptionPane`...): versão com janelas, além da consola.
- Implementar uma interface do Java (`implements ActionListener`): cliques nos botões, sem lambdas.
- Bloquear um ficheiro (`RandomAccessFile`, `tryLock`): a aplicação só abre uma vez, na consola ou nas janelas, porque os dados são os mesmos.
- Desenho em Java (`paintComponent`, `Graphics2D`): logotipo, cartões da página inicial e botões.
- Reagir a cada tecla (`processKeyEvent`): aviso de letras no NIF e pesquisa no aluguer enquanto se escreve.
- Reagir ao rato num campo (`processMouseEvent`): abrir o calendário ou a lista ao carregar no campo.
- Guardar objetos num ficheiro (`Serializable`, `ObjectOutputStream`, `ObjectInputStream`): os dados mantêm-se depois de fechar.
- Janela do Windows para guardar (`FileDialog`): escolher onde fica o ficheiro exportado.

O plano aprovado, com as decisões sobre as dúvidas do enunciado, está em `docs/PLANO.md`.

## Convenções de código

- Tudo em português de Portugal: nomes, comentários, mensagens e documentação.
- Identificadores sem acentos nem cedilhas (`descricao`, `caucao`).
- Classes em `PascalCase`, métodos e variáveis em `camelCase`, constantes em `MAIUSCULAS_COM_UNDERSCORE`.
- Atributos sempre `private`; `get`/`set` só quando são precisos.
- Uma classe por ficheiro, em `src/`.
- Nomes claros, métodos curtos e sem código repetido.
- Percentagens e limites do enunciado em constantes, não soltos no código.
- Leitura e escrita na consola separadas das classes do domínio.
- Comentários curtos, só onde ajudam a perceber o porquê.
- Código simples, ao nível de um aluno de Programação 2: sem streams, lambdas,
  bibliotecas externas ou padrões avançados.

## Compilar e executar

Na raiz do projeto (JDK 26):

```
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
java -cp out MainGrafico
```

`Main` abre a versão da consola e `MainGrafico` a versão com janelas.

A pasta `out/` está no `.gitignore`. Nos testes, compilar para uma pasta temporária.

## Forma de trabalhar

### Preparação
1. Criar este ficheiro.
2. Usar o subagente `planeador` para listar os requisitos e propor as classes.
3. Guardar o plano em `docs/PLANO.md`, dividido por etapas.
4. Mostrar o plano e esperar pela aprovação do aluno.

### Em cada etapa
1. Implementar apenas essa etapa.
2. Usar os subagentes `revisor` e `testador` em paralelo.
3. Corrigir os problemas encontrados e voltar a testar.
4. Registar em `docs/DECISOES.md`: conceito usado, onde, porquê, alternativa
   considerada e motivo para a rejeitar.
5. Explicar o código de forma simples, fazer 2 ou 3 perguntas ao aluno para
   confirmar que percebeu e esperar antes de avançar.

### No fim
- `README.md`: objetivo, estrutura, classes, como compilar e executar.
- `docs/RELATORIO.md`: introdução, requisitos, estrutura das classes, conceitos
  usados e justificação, decisões, testes, dificuldades e conclusão. Baseado no
  `DECISOES.md` e nos testes reais.
- Tabela com cada requisito do enunciado e onde foi cumprido.

## Regras

- Não inventar requisitos nem acrescentar funcionalidades extra.
- Em caso de dúvida sobre o enunciado, perguntar ao aluno.
- Código simples, ao nível de um aluno de Programação 2.
- Escrever tudo em português de Portugal.
