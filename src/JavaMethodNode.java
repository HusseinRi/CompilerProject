
import java.util.List;

public class JavaMethodNode extends JavaAstNode {

    private final String returnType;
    private final String name;
    private final List<String> parameters;
    private final List<String> annotations;
    private final String body;

    // Constructor for methods with a body
    public JavaMethodNode(
            int lineNumber,
            String returnType,
            String name,
            List<String> parameters,
            List<String> annotations,
            String body) {

        super("JavaMethod", lineNumber);

        this.returnType = returnType;
        this.name = name;
        this.parameters = parameters;
        this.annotations = annotations;
        this.body = body != null ? body : "";
    }

    // Keep the old constructor for compatibility
    public JavaMethodNode(
            int lineNumber,
            String returnType,
            String name,
            List<String> parameters,
            List<String> annotations) {

        this(lineNumber, returnType, name, parameters, annotations, "");
    }

    public String returnType() {
        return returnType;
    }

    public String name() {
        return name;
    }

    public List<String> parameters() {
        return parameters;
    }

    public List<String> annotations() {
        return annotations;
    }

    public String body() {
        return body;
    }

    @Override
    public String summary() {
        return returnType + " " + name + "(" + String.join(", ", parameters) + ")";
    }
}
