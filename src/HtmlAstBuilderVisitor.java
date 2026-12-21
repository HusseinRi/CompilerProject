import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.ArrayList;
import java.util.List;

public class HtmlAstBuilderVisitor extends HTMLParserBaseVisitor<HtmlAstNode> {

    @Override
    public HtmlAstNode visitDocument(HTMLParser.DocumentContext ctx) {
        int line = ctx.getStart() != null ? ctx.getStart().getLine() : 1;
        List<HtmlAstNode> children = new ArrayList<>();
        collectNodes(ctx, children, line, true);
        return new HtmlDocumentNode(line, children);
    }

    @Override
    public HtmlAstNode visitElement(HTMLParser.ElementContext ctx) {
        int line = ctx.getStart() != null ? ctx.getStart().getLine() : 1;
        String tagName = "";
        List<HtmlAttributeNode> attributes = new ArrayList<>();
        List<HtmlAstNode> children = new ArrayList<>();

        for (int i = 0; i < ctx.getChildCount(); i++) {
            ParseTree child = ctx.getChild(i);
            String ruleName = child.getClass().getSimpleName();

            if (child instanceof TerminalNode term) {

                int tokenType = term.getSymbol().getType();

                if (tokenType == HTMLLexer.TAG_NAME && tagName.isEmpty()) {
                    tagName = term.getText();
                }

                else if (tokenType == HTMLLexer.TEXT) {
                    String text = term.getText().trim();

                    if (!text.isEmpty()) {
                        int textLine = term.getSymbol().getLine();

                        children.add(new HtmlTextNode(textLine, text));
                    }
                }
            } else if (ruleName.contains("Attribute")) {
                HtmlAttributeNode attr = parseAttribute(child, line);
                if (attr != null) {
                    attributes.add(attr);
                }
            } else if (child instanceof HTMLParser.ElementContext elemCtx) {
                HtmlAstNode childNode = visit(elemCtx);
                if (childNode != null) {
                    children.add(childNode);
                }
            } else if (child instanceof ParserRuleContext prc) {
                collectNodes(prc, children, line, false);
            }
        }

        if (tagName.isEmpty()) {
            tagName = extractTagNameFallback(ctx);
        }

        return new HtmlElementNode(line, tagName, attributes, children);
    }

    private void collectNodes(ParseTree tree, List<HtmlAstNode> children, int defaultLine, boolean isTopLevel) {
        for (int i = 0; i < tree.getChildCount(); i++) {
            ParseTree child = tree.getChild(i);
            if (child instanceof HTMLParser.ElementContext elemCtx) {
                HtmlAstNode node = visit(elemCtx);
                if (node != null) {
                    children.add(node);
                }
            } else if (child instanceof TerminalNode term) {
                int tokenType = term.getSymbol().getType();
                String text = term.getText().trim();
                if (!text.isBlank() && tokenType != HTMLLexer.TAG_OPEN
                        && tokenType != HTMLLexer.TAG_CLOSE
                        && tokenType != HTMLLexer.TAG_NAME
                        && tokenType != HTMLLexer.DOCTYPE && !isTopLevel) {
                    int tLine = term.getSymbol().getLine() > 0 ? term.getSymbol().getLine() : defaultLine;
                    children.add(new HtmlTextNode(tLine, text));
                }

            } else {
                int nextLine = (child instanceof ParserRuleContext prc && prc.getStart() != null)
                        ? prc.getStart().getLine()
                        : defaultLine;
                collectNodes(child, children, nextLine, isTopLevel);
            }
        }
    }

    private HtmlAttributeNode parseAttribute(ParseTree attrTree, int defaultLine) {
        int attrLine = (attrTree instanceof ParserRuleContext prc && prc.getStart() != null)
                ? prc.getStart().getLine()
                : defaultLine;

        List<String> tokens = new ArrayList<>();
        collectTokens(attrTree, tokens);
        if (tokens.isEmpty()) {
            return null;
        }

        String name = tokens.get(0);
        String value = "";
        if (tokens.size() >= 3 && "=".equals(tokens.get(1))) {
            value = String.join("", tokens.subList(2, tokens.size()));
        } else if (tokens.size() > 1) {
            value = String.join("", tokens.subList(1, tokens.size()));
        }

        boolean isThymeleaf = name.startsWith("th:") || name.startsWith("data-th-");
        return new HtmlAttributeNode(attrLine, name, value, isThymeleaf);
    }

    private void collectTokens(ParseTree tree, List<String> out) {
        if (tree instanceof TerminalNode term) {
            String txt = term.getText();
            if (!txt.isBlank()) {
                out.add(txt);
            }
            return;
        }
        for (int i = 0; i < tree.getChildCount(); i++) {
            collectTokens(tree.getChild(i), out);
        }
    }

    private String extractTagNameFallback(ParseTree tree) {
        if (tree instanceof TerminalNode term && term.getSymbol().getType() == HTMLLexer.TAG_NAME) {
            return term.getText();
        }
        for (int i = 0; i < tree.getChildCount(); i++) {
            String found = extractTagNameFallback(tree.getChild(i));
            if (!found.isEmpty()) {
                return found;
            }
        }
        return "unknown";
    }
}