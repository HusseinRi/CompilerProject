parser grammar HTMLParser;

options {
	tokenVocab = HTMLLexer;
}

document: (DOCTYPE | element | TEXT)* EOF;

element:
	TAG_OPEN opening=TAG_NAME attribute* TAG_CLOSE (element | TEXT)* TAG_END_OPEN closing=TAG_NAME TAG_CLOSE
	{$opening.text.equalsIgnoreCase($closing.text)}?
	| TAG_OPEN TAG_NAME attribute* TAG_SLASH TAG_CLOSE;

attribute: thymeleafAttribute | htmlAttribute;

thymeleafAttribute: TH_ATTRIBUTE (EQUALS STRING)?;

htmlAttribute: ATTRIBUTE_NAME (EQUALS STRING)?;
