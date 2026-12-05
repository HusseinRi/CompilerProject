import java.util.List;

public class HtmlDocumentNode extends HtmlAstNode {
    private final List<HtmlAstNode> children;

    public HtmlDocumentNode(int lineNumber, List<HtmlAstNode> children) {
        super("HtmlDocument", lineNumber);
        this.children = children;
    }

    public List<HtmlAstNode> children() {
        return children;
    }

    @Override
    public String summary() {
        return "Children count: " + children.size();
    }
}