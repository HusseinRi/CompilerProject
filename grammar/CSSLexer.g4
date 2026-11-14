lexer grammar CSSLexer;

// Comments and whitespace

COMMENT: '/*' .*? '*/' -> skip;

WS: [ \t\r\n]+ -> skip;

// Structural symbols

LBRACE: '{';
RBRACE: '}';
COLON: ':';
SEMICOLON: ';';
COMMA: ',';
EQUALS: '=';
// Selector symbols

DOT: '.';
HASH: '#';
STAR: '*';
GT: '>';
PLUS: '+';
TILDE: '~';
LBRACKET: '[';
RBRACKET: ']';

// Parentheses

LPAREN: '(';
RPAREN: ')';

// CSS values

IMPORTANT: '!important';

COLOR:
	'#' HEX_DIGIT HEX_DIGIT HEX_DIGIT
	| '#' HEX_DIGIT HEX_DIGIT HEX_DIGIT HEX_DIGIT
	| '#' HEX_DIGIT HEX_DIGIT HEX_DIGIT HEX_DIGIT HEX_DIGIT HEX_DIGIT
	| '#' HEX_DIGIT HEX_DIGIT HEX_DIGIT HEX_DIGIT HEX_DIGIT HEX_DIGIT HEX_DIGIT HEX_DIGIT;

PERCENTAGE: NUMBER_VALUE '%';

DIMENSION: NUMBER_VALUE [a-zA-Z]+;

NUMBER: NUMBER_VALUE;

STRING:
	'"' ('\\' . | ~["\\])* '"'
	| '\'' ( '\\' . | ~['\\])* '\'';

// Identifiers: selectors, property names and keywords

IDENTIFIER: '-'? [a-zA-Z_] [a-zA-Z0-9_-]*;

// Fragments

fragment NUMBER_VALUE:
	[+-]? ([0-9]+ '.' [0-9]* | '.' [0-9]+ | [0-9]+);

fragment HEX_DIGIT: [0-9a-fA-F];