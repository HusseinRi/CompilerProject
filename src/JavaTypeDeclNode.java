import java.util.List;

public class JavaTypeDeclNode extends JavaAstNode {
    private final String kind;
    private final String name;
    private final List<String> annotations;
    private final List<JavaFieldNode> fields;
    private final List<JavaMethodNode> methods;

    public JavaTypeDeclNode(int lineNumber, String kind, String name, List<String> annotations,
                            List<JavaFieldNode> fields, List<JavaMethodNode> methods) {
        super("JavaTypeDeclaration", lineNumber);
        this.kind = kind;
        this.name = name;
        this.annotations = annotations;
        this.fields = fields;
        this.methods = methods;
    }

    public String kind() { return kind; }
    public String name() { return name; }
    public List<String> annotations() { return annotations; }
    public List<JavaFieldNode> fields() { return fields; }
    public List<JavaMethodNode> methods() { return methods; }

    @Override
    public String summary() {
        return kind + " " + name + " (methods=" + methods.size() + ")";
    }
}