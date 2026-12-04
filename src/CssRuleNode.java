import java.util.List;

public class CssRuleNode extends CssAstNode {
    private final List<String> selectors;
    private final List<CssDeclarationNode> declarations;

    public CssRuleNode(int lineNumber, List<String> selectors, List<CssDeclarationNode> declarations) {
        super("CssRule", lineNumber);
        this.selectors = selectors;
        this.declarations = declarations;
    }

    public List<String> selectors() { return selectors; }
    public List<CssDeclarationNode> declarations() { return declarations; }

    @Override
    public String summary() {
        return String.join(", ", selectors) + " (" + declarations.size() + " declarations)";
    }
}