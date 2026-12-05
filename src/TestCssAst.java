import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

import java.nio.file.Path;

public class TestCssAst {

    public static void main(String[] args) throws Exception {
        Path path = Path.of("input/style.css");
        if (!path.toFile().exists()) {
            System.out.println("الملف غير موجود: " + path);
            return;
        }

        CharStream input = CharStreams.fromPath(path);
        CSSLexer lexer = new CSSLexer(input);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        CSSParser parser = new CSSParser(tokens);

        CSSParser.StylesheetContext tree = parser.stylesheet();
        CssAstBuilderVisitor visitor = new CssAstBuilderVisitor();
        CssStylesheetNode ast = (CssStylesheetNode) visitor.visit(tree);

        System.out.println("=== شجرة CSS AST ===");
        AstPrinter.print(ast);
    }
}