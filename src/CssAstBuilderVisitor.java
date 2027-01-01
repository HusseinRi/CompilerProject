import java.util.ArrayList;
import java.util.List;
import org.antlr.v4.runtime.misc.Interval;

public class CssAstBuilderVisitor extends CSSParserBaseVisitor<CssAstNode> {

    @Override
    public CssAstNode visitStylesheet(CSSParser.StylesheetContext ctx) {
        int line = ctx.getStart() != null ? ctx.getStart().getLine() : 1;
        List<CssRuleNode> rules = new ArrayList<>();
        for (CSSParser.RuleContext ruleCtx : ctx.rule_()) {
            CssAstNode node = visit(ruleCtx);
            if (node instanceof CssRuleNode ruleNode) {
                rules.add(ruleNode);
            }
        }
        return new CssStylesheetNode(line, rules);
    }

    @Override
    public CssAstNode visitRule(CSSParser.RuleContext ctx) {
        int line = ctx.getStart() != null ? ctx.getStart().getLine() : 0;
        List<String> selectors = new ArrayList<>();
        if (ctx.selectorList() != null) {
            for (CSSParser.SelectorContext selCtx : ctx.selectorList().selector()) {
                // getText() on the parse tree loses skipped whitespace: div p != divp.
                String selector = selCtx.getStart().getInputStream().getText(Interval.of(
                        selCtx.getStart().getStartIndex(), selCtx.getStop().getStopIndex()));
                selectors.add(selector.replaceAll("(?s)/\\*.*?\\*/", "").trim());
            }
        }

        List<CssDeclarationNode> declarations = new ArrayList<>();
        for (CSSParser.DeclarationContext declarationCtx : ctx.declaration()) {
            int declLine = declarationCtx.getStart() != null ? declarationCtx.getStart().getLine() : line;
            String property = declarationCtx.IDENTIFIER() != null ? declarationCtx.IDENTIFIER().getText().trim() : "";
            String value = "";
            if (declarationCtx.valueList() != null) {
                List<String> values = new ArrayList<>();

                for (CSSParser.ValueContext valueCtx : declarationCtx.valueList().value()) {
                    values.add(valueCtx.getText());
                }

                value = String.join(" ", values);
            }
            if (declarationCtx.IMPORTANT() != null) {
                value = value + " " + declarationCtx.IMPORTANT().getText().trim();
            }
            declarations.add(new CssDeclarationNode(declLine, property, value));
        }

        return new CssRuleNode(line, selectors, declarations);
    }
}
