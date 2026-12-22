lexer grammar AdunaicLexer;

MODULE      : 'tarik' ;      // tarik = coluna/ordem
MAIN        : 'or' ;         // or = monte/cume -> principal
CONST       : 'nad' ;        // na = coisa + (-d) = fixo
VAR         : 'na' ;         // na = coisa
STRUCT      : 'khazad' ;     // khazad = solido/estrutura
FUNCTION    : 'gath' ;       // gath = acao/fazer
PROCEDURE   : 'gath-mar' ;   // gath = acao/fazer + mar = mao
RETURN      : 'akho' ;       // akho = tornar/voltar
IF          : 'ki' ;         // ki = se/como
ELSE        : 'uki' ;        // u- = prefixo de negacao + ki = se/como
SWITCH      : 'sath' ;       // sath = caminho
CASE        : 'min' ;        // min = em/para
DEFAULT     : 'bar' ;        // bar = tudo/todo
WHILE       : 'lo' ;         // lo = tempo
FOR         : 'an' ;         // an = para/desde
FROM        : 'gil' ;        // gil = estrela/periodo
TO          : 'ad' ;         // ad = para/ate
STEP        : 'bat' ;        // bat = caminho/passo
REPEAT      : 'dor' ;        // dor = pousar/retornar
UNTIL       : 'adar' ;       // adar = pai/origem -> "ate a origem"
BREAK       : 'bal' ;        // bal =  parar/cessar
CONTINUE    : 'ephal' ;      // ephal = seguinte
READ        : 'katha' ;      // katha = pedir
PRINT       : 'phaza' ;      // phaza = falar/dizer
TRUE        : 'sa' ;         // sa = assim/sim
FALSE       : 'la' ;         // la = nao
INT         : 'num' ;        // num = numero
FLOAT       : 'num-phaz' ;   // num = numero + phaz = liquido
BOOL        : 'ban' ;        // ban = julgamento/veredito
CHAR        : 'ti' ;         // ti = marca/sinal
STRING      : 'phel' ;       // phel = palavra/lingua
AND         : 'ag' ;         // ag = também/junto
OR          : 'ud' ;         // ud = ou
NOT         : 'ul' ;         // ul = nao "algo" (incapacidade)

//setinhas, simbolos e tals (n existem do Adunaic)
ARROW       : '->' ;
EQ          : '==' ;
NEQ         : '!=' ;
LE          : '<=' ;
GE          : '>=' ;
ASSIGN      : '=' ;
LT          : '<' ; 
GT          : '>' ;
PLUS        : '+' ;
MINUS       : '-' ;
STAR        : '*' ;
SLASH       : '/' ;  
PERCENT     : '%' ;         
COLON       : ':' ;
SEMI        : ';' ;
COMMA       : ',' ;
DOT         : '.' ;
LPAREN      : '(' ;
RPAREN      : ')' ;
LBRACE      : '{' ;
RBRACE      : '}' ;
LBRACK      : '[' ;
RBRACK      : ']' ;
FLOAT_LITERAL
    : DIGIT+ '.' DIGIT+
    ;

INT_LITERAL
    : DIGIT+
    ;

CHAR_LITERAL
    : '\'' ~['\r\n] '\''
    ;

STRING_LITERAL
    : '"' ~["\r\n]* '"'
    ;

LINE_COMMENT
    : '//' ~[\r\n]* -> skip
    ;

BLOCK_COMMENT
    : '/*' .*? '*/' -> skip
    ;

WS
    : [ \t\r\n]+ -> skip
    ;

fragment DIGIT
    : [0-9]
    ;

// ID para poder usar as letras com sinal circunflexo
ID
    : [a-zA-Z_] [a-zA-Z0-9_]*
    ;

