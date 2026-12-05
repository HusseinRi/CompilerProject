import java.util.List;

public class JavaCompilationUnitNode extends JavaAstNode {
    private final List<String> annotations;
    private final List<JavaTypeDeclNode> types;

    public JavaCompilationUnitNode(int lineNumber, List<String> annotations, List<JavaTypeDeclNode> types) {
        super("JavaCompilationUnit", lineNumber);
        this.annotations = annotations;
        this.types = types;
    }

    public List<String> annotations() { return annotations; }
    public List<JavaTypeDeclNode> types() { return types; }

    @Override
    public String summary() {
        return "Types count: " + types.size();
    }
}