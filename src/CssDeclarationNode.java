public class CssDeclarationNode extends CssAstNode {
    private final String property;
    private final String value;

    public CssDeclarationNode(int lineNumber, String property, String value) {
        super("CssDeclaration", lineNumber);
        this.property = property;
        this.value = value;
    }

    public String property() { return property; }
    public String value() { return value; }

    @Override
    public String summary() {
        return property + ": " + value;
    }
}