lexer grammar JavaLexer;

// Java Keywords
PACKAGE: 'package';
IMPORT: 'import';
STATIC: 'static';
CLASS: 'class';
INTERFACE: 'interface';
PUBLIC: 'public';
PRIVATE: 'private';
PROTECTED: 'protected';
FINAL: 'final';
ABSTRACT: 'abstract';
EXTENDS: 'extends';
IMPLEMENTS: 'implements';
SUPER: 'super';
VOID: 'void';
RETURN: 'return';
NEW: 'new';
THIS: 'this';
IF: 'if';
ELSE: 'else';
FOR: 'for';
WHILE: 'while';
TRUE: 'true';
FALSE: 'false';
NULL: 'null';

// Data types
INT: 'int';
LONG: 'long';
DOUBLE: 'double';
FLOAT: 'float';
BOOLEAN: 'boolean';
CHAR: 'char';
BYTE: 'byte';
SHORT: 'short';

// Operators
ASSIGN: '=';
PLUS: '+';
MINUS: '-';
MULTIPLY: '*';
DIVIDE: '/';
MODULO: '%';
EQUAL: '==';
NOT_EQUAL: '!=';
LESS_THAN: '<';
GREATER_THAN: '>';
LESS_EQUAL: '<=';
GREATER_EQUAL: '>=';

// Punctuation
AT: '@';
DOT: '.';
COMMA: ',';
SEMICOLON: ';';
COLON: ':';
LPAREN: '(';
RPAREN: ')';
LBRACE: '{';
RBRACE: '}';
LBRACK: '[';
RBRACK: ']';
QUESTION: '?';

// Literals
STRING_LITERAL: '"' ( '\\' . | ~["\\\r\n])* '"';

CHAR_LITERAL: '\'' ( '\\' . | ~['\\\r\n]) '\'';

NUMBER: [0-9]+ ('.' [0-9]+)?;

// Identifiers
IDENTIFIER: [a-zA-Z_$] [a-zA-Z0-9_$]*;

// Comments
LINE_COMMENT: '//' ~[\r\n]* -> skip;

BLOCK_COMMENT: '/*' .*? '*/' -> skip;

// Whitespace
WS: [ \t\r\n]+ -> skip;