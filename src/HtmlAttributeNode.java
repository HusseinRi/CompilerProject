public class HtmlAttributeNode extends HtmlAstNode {
    private final String name;
    private final String value;
    private final boolean thymeleaf;

    public HtmlAttributeNode(int lineNumber, String name, String value, boolean thymeleaf) {
        super(thymeleaf ? "ThymeleafAttribute" : "HtmlAttribute", lineNumber);
        this.name = name;
        this.value = value;
        this.thymeleaf = thymeleaf;
    }

    public String name() { return name; }
    public String value() { return value; }
    public boolean isThymeleaf() { return thymeleaf; }

    @Override
    public String summary() {
        return name + " = " + value;
    }
}