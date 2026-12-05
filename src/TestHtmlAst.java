import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

import java.nio.file.Path;

public class TestHtmlAst {

    public static void main(String[] args) throws Exception {
        Path path = Path.of("input/add-product.html");
        if (!path.toFile().exists()) {
            System.out.println("الملف غير موجود: " + path);
            return;
        }

        CharStream input = CharStreams.fromPath(path);
        HTMLLexer lexer = new HTMLLexer(input);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        HTMLParser parser = new HTMLParser(tokens);

        HTMLParser.DocumentContext tree = parser.document();
        HtmlAstBuilderVisitor visitor = new HtmlAstBuilderVisitor();
        HtmlDocumentNode doc = (HtmlDocumentNode) visitor.visit(tree);

        System.out.println("=== شجرة HTML/Thymeleaf AST ===");
        AstPrinter.print(doc);
    }
}