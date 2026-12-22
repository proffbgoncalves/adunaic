parser grammar AdunaicParser;


options {tokenVocab=AdunaicLexer;}

program
    : declaracaoModulo declaracao* blocoMain EOF
    ;

declaracaoModulo
    : MODULE ID SEMI
    ;

declaracao
    : declaracaoConstante
    | declaracaoVariavel
    | declaracaoStruct
    | declaracaoFuncao
    | declaracaoProcedimento
    ;

declaracaoConstante
    : CONST ID COLON tipo ASSIGN expressao SEMI
    ;

declaracaoVariavel
    : VAR ID COLON tipo (ASSIGN expressao)? SEMI
    ;

declaracaoStruct
    : STRUCT ID LBRACE campoStruct+ RBRACE
    ;

campoStruct
    : ID COLON tipo SEMI
    ;


declaracaoFuncao
    : FUNCTION ID LPAREN listaParametros? RPAREN ARROW tipo bloco SEMI
    ;


declaracaoProcedimento
    : PROCEDURE ID LPAREN listaParametros? RPAREN bloco SEMI
    ;

listaParametros
    : parametro (COMMA parametro)*
    ;

parametro
    : ID COLON tipo
    ;


tipo
    : tipoBase
    | tipoVetor
    | tipoMatriz
    ;

tipoBase
    : INT
    | FLOAT
    | STRING
    | CHAR
    | BOOL
    | ID
    ;

tipoVetor
    : tipoBase LBRACK INT_LITERAL RBRACK
    ;

tipoMatriz
    : tipoBase LBRACK INT_LITERAL RBRACK LBRACK INT_LITERAL RBRACK
    ;


expressao
    : expressaoOU
    | expressaoE
    | expressaoIgualdade
    | expressaoRelacional
    | expressaoAditiva
    | expressaoMultiplicativa
    | expressaoUnaria
    | expressaoPrimaria
    ;

expressaoOU
    : expressaoE (OR expressaoE)*
    ;

expressaoE
    : expressaoIgualdade (AND expressaoIgualdade)*
    ;

expressaoIgualdade
    : expressaoRelacional ((EQ | NEQ) expressaoRelacional)?
    ;

expressaoRelacional
    : expressaoAditiva ((LT | LE | GT | GE) expressaoAditiva)?
    ;

expressaoAditiva
    : expressaoMultiplicativa ((PLUS | MINUS) expressaoMultiplicativa)*
    ;

expressaoMultiplicativa
    : expressaoUnaria ((STAR | SLASH | PERCENT) expressaoUnaria)*
    ;

expressaoUnaria
    : (NOT | MINUS) expressaoUnaria
    | expressaoPrimaria
    ;

expressaoPrimaria
    : literal
    | chamadaFuncao
    | referencia
    | LPAREN expressao RPAREN
    ;

literal
    : INT_LITERAL
    | FLOAT_LITERAL
    | CHAR_LITERAL
    | STRING_LITERAL
    | TRUE
    | FALSE
    ;

chamadaFuncao
    : ID LPAREN listaArgumentos? RPAREN
    ;

listaArgumentos
    : expressao (COMMA expressao)*
    ;


blocoMain
    : MAIN bloco
    ;

bloco
    : LBRACE comando* RBRACE
    ;

comando
    : declaracaoVariavel
    | comandoAtribuicao
    | comandoChamada
    | comandoRead
    | comandoPrint
    | comandoIF
    | comandoSwitch
    | comandoWhile
    | comandoFor
    | comandoRepeat
    | comandoBreak
    | comandoContinue
    | comandoReturn
    ;

referencia
    : ID (
            LBRACK expressao RBRACK
            | LBRACK expressao COMMA expressao RBRACK
            | (DOT ID)+
        )?
    ;

comandoAtribuicao
    : referencia ASSIGN expressao SEMI
    ;

comandoChamada
    : chamadaFuncao SEMI
    ;

comandoRead
    : READ LPAREN referencia RPAREN SEMI
    ;

comandoPrint
    : PRINT LPAREN listaArgumentos RPAREN SEMI
    ;

comandoIF
    : IF LPAREN expressao RPAREN bloco
        (ELSE (comandoIF | bloco))?
    ;

comandoSwitch
    : SWITCH LPAREN expressao RPAREN
        LBRACE switchCase* switchDefault? RBRACE
    ;

switchCase
    : CASE literalCase bloco
    ;

switchDefault
    : DEFAULT bloco
    ;

literalCase
    : INT_LITERAL
    | CHAR_LITERAL
    | FLOAT_LITERAL
    | STRING_LITERAL
    ;

comandoWhile
    : WHILE LPAREN expressao RPAREN bloco
    ;

comandoFor
    : FOR LPAREN ID FROM expressao TO expressao (STEP expressao)? RPAREN bloco
    ;

comandoRepeat
    : REPEAT bloco UNTIL LPAREN expressao RPAREN SEMI
    ;

comandoBreak
    : BREAK SEMI
    ;

comandoContinue
    : CONTINUE SEMI
    ;

comandoReturn
    : RETURN expressao? SEMI
    ;
