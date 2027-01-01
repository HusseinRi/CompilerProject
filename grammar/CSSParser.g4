parser grammar CSSParser;

options {
	tokenVocab = CSSLexer;
}

// Complete CSS file
stylesheet: rule* EOF;

// A CSS rule consists of selectors and declarations
// Only the final declaration may omit its semicolon.
rule: selectorList LBRACE (declaration SEMICOLON)* declaration? RBRACE;

// One or more selectors separated by commas
selectorList: selector (COMMA selector)*;

// Selector
selector: selectorPart+;

selectorPart:
	DOT IDENTIFIER
	| HASH IDENTIFIER
	| STAR
	| IDENTIFIER
	| GT
	| PLUS
	| TILDE
	| LBRACKET IDENTIFIER (EQUALS IDENTIFIER)? RBRACKET;

// Property and value
declaration: IDENTIFIER COLON valueList IMPORTANT?;

// One or more values
valueList: value+;

value:
	COLOR
	| PERCENTAGE
	| DIMENSION
	| NUMBER
	| STRING
	| IDENTIFIER
	| HASH
	| LPAREN
	| RPAREN;
