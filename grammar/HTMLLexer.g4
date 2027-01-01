lexer grammar HTMLLexer;

// Default mode: outside tags

HTML_COMMENT: '<!--' .*? '-->' -> skip;

DOCTYPE: '<!' [dD][oO][cC][tT][yY][pP][eE] ~[>]* '>';

TAG_END_OPEN: '</' -> pushMode(TAG_NAME_MODE);

TAG_OPEN: '<' -> pushMode(TAG_NAME_MODE);

TEXT: ~[<]+;

// Read the tag name first

mode TAG_NAME_MODE;

TAG_NAME: [a-zA-Z] [a-zA-Z0-9-]* -> mode(TAG_ATTR_MODE);

TAG_NAME_WS: [ \t\r\n]+ -> skip;

// Read attributes after the tag name

mode TAG_ATTR_MODE;

TAG_SLASH: '/';

TAG_CLOSE: '>' -> popMode;

EQUALS: '=';

TH_ATTRIBUTE: 'th:' [a-zA-Z] [a-zA-Z0-9_-]*;

ATTRIBUTE_NAME: [a-zA-Z_:] [a-zA-Z0-9_:.-]*;

STRING:
	'"' ('\\' . | ~["\\])* '"'
	| '\'' ( '\\' . | ~['\\])* '\'';

TAG_ATTR_WS: [ \t\r\n]+ -> skip;
