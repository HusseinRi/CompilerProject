import java.util.List;

public class JavaFieldNode extends JavaAstNode {
    private final String type;
    private final String name;
    private final List<String> annotations;

    public JavaFieldNode(int lineNumber, String type, String name, List<String> annotations) {
        super("JavaField", lineNumber);
        this.type = type;
        this.name = name;
        this.annotations = annotations;
    }

    public String type() { return type; }
    public String name() { return name; }
    public List<String> annotations() { return annotations; }

    @Override
    public String summary() {
        return type + " " + name;
    }
}