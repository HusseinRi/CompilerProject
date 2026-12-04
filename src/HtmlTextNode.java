public class HtmlTextNode extends HtmlAstNode {
    private final String text;

    public HtmlTextNode(int lineNumber, String text) {
        super("HtmlText", lineNumber);
        this.text = text;
    }

    public String text() { return text; }

    @Override
    public String summary() {
        return "\"" + text + "\"";
    }
}