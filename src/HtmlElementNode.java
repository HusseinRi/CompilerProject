import java.util.List;

public class HtmlElementNode extends HtmlAstNode {
    private final String tagName;
    private final List<HtmlAttributeNode> attributes;
    private final List<HtmlAstNode> children;

    public HtmlElementNode(int lineNumber, String tagName, List<HtmlAttributeNode> attributes, List<HtmlAstNode> children) {
        super("HtmlElement", lineNumber);
        this.tagName = tagName;
        this.attributes = attributes;
        this.children = children;
    }

    public String tagName() { return tagName; }
    public List<HtmlAttributeNode> attributes() { return attributes; }
    public List<HtmlAstNode> children() { return children; }

    @Override
    public String summary() {
        return "<" + tagName + "> (attrs=" + attributes.size() + ", children=" + children.size() + ")";
    }
}