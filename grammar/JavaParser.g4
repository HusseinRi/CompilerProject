parser grammar JavaParser;

options {
	tokenVocab = JavaLexer;
}

compilationUnit:
	packageDeclaration? importDeclaration* (
		classDeclaration
		| interfaceDeclaration
	)* EOF;
packageDeclaration: PACKAGE qualifiedName SEMICOLON;

importDeclaration:
	IMPORT STATIC? qualifiedName (DOT MULTIPLY)? SEMICOLON;

classDeclaration:
	annotation* modifier* CLASS IDENTIFIER (EXTENDS typeType)? (
		IMPLEMENTS typeType (COMMA typeType)*
	)? classBody;
interfaceDeclaration:
	annotation* modifier* INTERFACE IDENTIFIER (
		EXTENDS typeType (COMMA typeType)*
	)? interfaceBody;

interfaceBody: LBRACE interfaceMember* RBRACE;

interfaceMember:
	annotation* modifier* (
		interfaceMethodDeclaration
		| methodDeclaration
	);

interfaceMethodDeclaration:
	typeTypeOrVoid IDENTIFIER LPAREN formalParameters? RPAREN SEMICOLON;
classBody: LBRACE classMember* RBRACE;

classMember:
	annotation* modifier* (
		methodDeclaration
		| fieldDeclaration
		| constructorDeclaration
		| classDeclaration
		| interfaceDeclaration
	);

annotation: AT qualifiedName (LPAREN argumentList? RPAREN)?;

modifier:
	PUBLIC
	| PRIVATE
	| PROTECTED
	| STATIC
	| FINAL
	| ABSTRACT;

qualifiedName: IDENTIFIER (DOT IDENTIFIER)*;

methodDeclaration:
	typeTypeOrVoid IDENTIFIER LPAREN formalParameters? RPAREN methodBody;

constructorDeclaration:
	IDENTIFIER LPAREN formalParameters? RPAREN methodBody;

typeTypeOrVoid: typeType | VOID;

typeType: primitiveType | qualifiedName typeArguments?;

typeArguments:
	LESS_THAN typeArgument (COMMA typeArgument)* GREATER_THAN;

typeArgument: QUESTION ((EXTENDS | SUPER) typeType)? | typeType;

primitiveType:
	INT
	| LONG
	| DOUBLE
	| FLOAT
	| BOOLEAN
	| CHAR
	| BYTE
	| SHORT;

formalParameters: formalParameter (COMMA formalParameter)*;

formalParameter: annotation* typeType IDENTIFIER;

methodBody: block;

fieldDeclaration: typeType variableDeclarators SEMICOLON;

variableDeclarators:
	variableDeclarator (COMMA variableDeclarator)*;

variableDeclarator: IDENTIFIER (ASSIGN expression)?;

block: LBRACE statement* RBRACE;

statement:
	block
	| localVariableDeclaration SEMICOLON
	| returnStatement
	| expressionStatement
	| ifStatement;

localVariableDeclaration: typeType variableDeclarators;

returnStatement: RETURN expression? SEMICOLON;

expressionStatement: expression SEMICOLON;

ifStatement:
	IF LPAREN expression RPAREN statement (ELSE statement)?;

expression:
	primary (
		DOT IDENTIFIER (LPAREN argumentList? RPAREN)?
		| LPAREN argumentList? RPAREN
	)* (ASSIGN expression)?;

primary:
	IDENTIFIER
	| STRING_LITERAL
	| CHAR_LITERAL
	| NUMBER
	| TRUE
	| FALSE
	| NULL
	| THIS
	| NEW IDENTIFIER LPAREN argumentList? RPAREN
	| LPAREN expression RPAREN;

argumentList: expression (COMMA expression)*;