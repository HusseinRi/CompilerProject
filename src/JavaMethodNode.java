import java.util.List;

public class JavaMethodNode extends JavaAstNode {
    private final String returnType;
    private final String name;
    private final List<String> parameters;
    private final List<String> annotations;

    public JavaMethodNode(int lineNumber, String returnType, String name, List<String> parameters, List<String> annotations) {
        super("JavaMethod", lineNumber);
        this.returnType = returnType;
        this.name = name;
        this.parameters = parameters;
        this.annotations = annotations;
    }

    public String returnType() { return returnType; }
    public String name() { return name; }
    public List<String> parameters() { return parameters; }
    public List<String> annotations() { return annotations; }

    @Override
    public String summary() {
        return name + "()";
    }
}