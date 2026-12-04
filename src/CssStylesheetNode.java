import java.util.List;

public class CssStylesheetNode extends CssAstNode {
    private final List<CssRuleNode> rules;

    public CssStylesheetNode(int lineNumber, List<CssRuleNode> rules) {
        super("CssStylesheet", lineNumber);
        this.rules = rules;
    }

    public List<CssRuleNode> rules() { return rules; }

    @Override
    public String summary() {
        return "Rules count: " + rules.size();
    }
}