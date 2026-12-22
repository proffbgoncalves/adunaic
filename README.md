# Linguagem de Programaçao Adûnaic

Este repositório  é completamente acadêmico. As especificação do **Analisador Léxico (Lexer)** e **Analisador Sintático (Parser)** da linguagem **Adûnaic**, desenvolvida como projeto prático da disciplina de Compiladores.

---

## Informações Acadêmicas

- **Instituição:** Instituto Federal Fluminense (IFF) — Campus Bom Jesus do Itabapoana
- **Curso:** Engenharia da Computação (6º Período)
- **Disciplina:** Compiladores
- **Professor:** Prof. Fabrício Barros Gonçalves, D.Sc.
- **Ferramenta de Geração de Compiladores:** [ANTLR v4 (ANother Tool for Language Recognition)](https://www.antlr.org/)
- **Target Runtime:** Java (JDK 17+)

---

## Sobre a Linguagem Adûnaic

A linguagem **Adûnaic** é uma linguagem de programação inspirada na língua dos humanos de Númenor do universo literário de J.R.R. Tolkien (*O Senhor dos Anéis / O Silmarillion*).

## Análise Léxica (`AdunaicLexer.g4`)

### Tabela de Palavras-Chave (Keywords)

> é importante dizer que existem dois Lexer, com e sem acentos. Isso decorre de um problema na hora de testar, onde o programa não compila os acentos corretamente sem configuração prévia.
> 
> O parser desta versão usa o lexer com acentos. A versão sem acentos está preservada em `src/main/resources/grammars/AdunaicLexerSemAcento.g4` como referência; ela não é compilada junto porque declara o mesmo nome de gramática (`AdunaicLexer`).

| Token | Palavra em Adûnaic | Significado / Equivalente em C/Java | Raiz / Etimologia |
|---|---|---|---|
| `MODULE` | `târik` | Declaração de módulo | *coluna / ordem* |
| `MAIN` | `ôr` | Bloco principal de execução | *monte / cume / ponto alto* |
| `CONST` | `nâd` | Declaração de constante | *nâ (coisa) + -d (fixo)* |
| `VAR` | `nâ` | Declaração de variável | *coisa / entidade* |
| `STRUCT` | `khazâd` | Declaração de estrutura | *sólido / estrutura / anão* |
| `FUNCTION` | `gâth` | Declaração de função (com retorno) | *ação / fazer* |
| `PROCEDURE`| `gâth-mar` | Declaração de procedimento (`void`) | *gâth (ação) + mar (mão)* |
| `RETURN` | `akhô` | Retorno de função | *tornar / voltar* |
| `IF` | `kî` | Estrutura condicional (se) | *se / como* |
| `ELSE` | `ukî` | Alternativa condicional (senão) | *u- (não) + kî (se)* |
| `SWITCH` | `sath` | Seleção de múltiplos casos | *caminho* |
| `CASE` | `min` | Ramo de correspondência | *em / para* |
| `DEFAULT` | `bar` | Ramo padrão de correspondência | *todo / padrão* |
| `WHILE` | `lô` | Laço condicional pré-testado | *tempo / duração* |
| `FOR` | `an` | Laço com passo definido | *para / desde* |
| `FROM` | `gil` | Início do intervalo (`from`) | *estrela / período* |
| `TO` | `ad` | Fim do intervalo (`to`) | *para / até* |
| `STEP` | `bat` | Incremento de iteração (`step`) | *passo / caminho* |
| `REPEAT` | `dôr` | Início de laço pós-testado | *pousar / retornar* |
| `UNTIL` | `adar` | Condição de término pós-testada | *origem / até a origem* |
| `BREAK` | `bâl` | Interrupção imediata de laço | *parar / cessar* |
| `CONTINUE` | `êphal` | Salto para próxima iteração | *seguinte / continuar* |
| `READ` | `katha` | Entrada padrão de dados (`input`) | *pedir / requisitar* |
| `PRINT` | `phazâ` | Saída padrão de dados (`print`) | *falar / dizer* |
| `TRUE` | `sâ` | Booleano verdadeiro | *assim / sim* |
| `FALSE` | `lâ` | Booleano falso | *não* |
| `INT` | `nûm` | Tipo inteiro primitivo | *número* |
| `FLOAT` | `nûm-phaz` | Tipo ponto flutuante primitivo | *nûm (número) + phaz (líquido)* |
| `BOOL` | `bân` | Tipo lógico/booleano | *julgamento / veredito* |
| `CHAR` | `tî` | Tipo caractere primitivo | *marca / sinal* |
| `STRING` | `phel` | Tipo cadeia de caracteres | *palavra / língua* |
| `AND` | `ag` | Conjunção lógica (`&&`) | *junto / também* |
| `OR` | `ud` | Disjunção lógica (`\|\|`) | *ou* |
| `NOT` | `ul` | Negação lógica (`!`) | *não-ser / incapacidade* |

