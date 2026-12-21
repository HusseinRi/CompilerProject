
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

import java.nio.file.Path;
import java.util.List;

public class TestJavaAst {

    public static void main(String[] args) throws Exception {

        List<String> files = List.of(
                "input/ProductEntity.txt",
                "input/ProductRepository.txt",
                "input/ProductService.txt",
                "input/springController.txt");

        for (String filePath : files) {

            Path path = Path.of(filePath);

            if (!path.toFile().exists()) {
                System.out.println("الملف غير موجود بهذا الاسم: " + filePath);
                continue;
            }

            CharStream input = CharStreams.fromPath(path);

            JavaLexer lexer = new JavaLexer(input);
            CommonTokenStream tokens = new CommonTokenStream(lexer);

            JavaParser parser = new JavaParser(tokens);
            JavaParser.CompilationUnitContext tree = parser.compilationUnit();

            JavaAstBuilderVisitor visitor = new JavaAstBuilderVisitor(tokens);

            JavaCompilationUnitNode ast = (JavaCompilationUnitNode) visitor.visit(tree);

            System.out.println("=== الملف: " + filePath + " ===");
            AstPrinter.print(ast);
        }
    }
}
