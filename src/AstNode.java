public abstract class AstNode {
    private final String nodeName;
    private final int lineNumber;

    protected AstNode(String nodeName, int lineNumber) {
        this.nodeName = nodeName;
        this.lineNumber = lineNumber;
    }

    public String getNodeName() {
        return nodeName;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    // دالة مجردة لتطبيق Polymorphism عند طباعة أو معالجة أي عقدة في الشجرة
    public abstract String summary();

    @Override
    public String toString() {
        return String.format("[%s | Line: %d] %s", nodeName, lineNumber, summary());
    }
}