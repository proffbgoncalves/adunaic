lexer grammar AdunaicLexer;

MODULE      : 'târik' ;      // târik = coluna/ordem
MAIN        : 'ôr' ;         // ôr = monte/cume → principal
CONST       : 'nâd' ;        // nâ = coisa + (-d) = fixo
VAR         : 'nâ' ;         // nâ = coisa
STRUCT      : 'khazâd' ;     // khazâd = sólido/estrutura
FUNCTION    : 'gâth' ;       // gâth = ação/fazer
PROCEDURE   : 'gâth-mar' ;   // gâth = ação/fazer + mar = mão
RETURN      : 'akhô' ;       // akhô = tornar/voltar
IF          : 'kî' ;         // kî = se/como
ELSE        : 'ukî' ;        // u- = prefixo de negação + kî = se/como
SWITCH      : 'sath' ;       // sath = caminho
CASE        : 'min' ;        // min = em/para
DEFAULT     : 'bar' ;        // bar = tudo/todo
WHILE       : 'lô' ;         // lô = tempo
FOR         : 'an' ;         // an = para/desde
FROM        : 'gil' ;        // gil = estrela/período
TO          : 'ad' ;         // ad = para/até
STEP        : 'bat' ;        // bat = caminho/passo
REPEAT      : 'dôr' ;        // dôr = pousar/retornar
UNTIL       : 'adar' ;       // adar = pai/origem → "até a origem"
BREAK       : 'bâl' ;        // bâl =  parar/cessar
CONTINUE    : 'êphal' ;      // êphal = seguinte
READ        : 'katha' ;      // katha = pedir
PRINT       : 'phazâ' ;      // phazâ = falar/dizer
TRUE        : 'sâ' ;         // sâ = assim/sim
FALSE       : 'lâ' ;         // lâ = não
INT         : 'nûm' ;        // nûm = número
FLOAT       : 'nûm-phaz' ;   // nûm = número + phaz = líquido
BOOL        : 'bân' ;        // bân = julgamento/veredito
CHAR        : 'tî' ;         // tî = marca/sinal
STRING      : 'phel' ;       // phel = palavra/língua
AND         : 'ag' ;         // ag = também/junto
OR          : 'ud' ;         // ud = ou
NOT         : 'ul' ;         // ul = não "algo" (incapacidade)
 
//setinhas, simbolos e tals (n existem do Adûnaic)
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
    : [a-zA-Z_âêîôûÂÊÎÔÛ] [a-zA-Z0-9_âêîôûÂÊÎÔÛ]*
    ;

