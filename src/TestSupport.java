import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

/**
 * دوال مشتركة للاختبارات الثلاثة المطلوبة (عرض المنتجات، إضافة منتج، تفاصيل
 * منتج).
 * تقرأ ملفات حقيقية من مجلد input وتمرّرها على Lexer -> Parser -> Visitor
 * ثم تطبع AST وجدول الرموز وتحليل العلاقات.
 */
public class TestSupport {

    // كل القوالب الموجودة في المشروع
    static final Set<String> ALL_TEMPLATES = Set.of("products.html", "add-product.html", "product-details.html");

    static JavaCompilationUnitNode parseJava(String file) throws Exception {
        JavaLexer lexer = new JavaLexer(CharStreams.fromPath(Path.of(file)));
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        JavaParser parser = new JavaParser(tokens);
        JavaParser.CompilationUnitContext tree = parser.compilationUnit();
        return (JavaCompilationUnitNode) new JavaAstBuilderVisitor(tokens).visit(tree);
    }

    static HtmlDocumentNode parseHtml(String file) throws Exception {
        HTMLLexer lexer = new HTMLLexer(CharStreams.fromPath(Path.of(file)));
        HTMLParser parser = new HTMLParser(new CommonTokenStream(lexer));
        return (HtmlDocumentNode) new HtmlAstBuilderVisitor().visit(parser.document());
    }

    static CssStylesheetNode parseCss(String file) throws Exception {
        CSSLexer lexer = new CSSLexer(CharStreams.fromPath(Path.of(file)));
        CSSParser parser = new CSSParser(new CommonTokenStream(lexer));
        return (CssStylesheetNode) new CssAstBuilderVisitor().visit(parser.stylesheet());
    }

    /** يشغّل سيناريو كامل من ملفات حقيقية: AST ثم Symbol Table ثم العلاقات. */
    static void runScenario(String title, List<String> javaFiles, String htmlFile, String cssFile) throws Exception {
        System.out.println("################ " + title + " ################");

        SymbolTable table = new SymbolTable();
        SymbolTableBuilder builder = new SymbolTableBuilder();

        for (String file : javaFiles) {
            JavaCompilationUnitNode ast = parseJava(file);
            System.out.println("=== AST: " + file + " ===");
            AstPrinter.print(ast);
            builder.addNodes(table, Path.of(file).getFileName().toString(), "GLOBAL", List.of(ast));
        }

        HtmlDocumentNode htmlAst = parseHtml(htmlFile);
        System.out.println("=== AST: " + htmlFile + " ===");
        AstPrinter.print(htmlAst);
        builder.addNodes(table, Path.of(htmlFile).getFileName().toString(), "templates", List.of(htmlAst));

        CssStylesheetNode cssAst = parseCss(cssFile);
        System.out.println("=== AST: " + cssFile + " ===");
        AstPrinter.print(cssAst);
        builder.addNodes(table, Path.of(cssFile).getFileName().toString(), "static", List.of(cssAst));

        table.printTable();

        RelationshipAnalyzer analyzer = new RelationshipAnalyzer();
        List<RelationshipEntry> links = analyzer.analyze(table, ALL_TEMPLATES);
        analyzer.printRelationships();

        long problems = links.stream()
                .filter(r -> r.getStatus().startsWith("MISSING") || r.getStatus().equals("METHOD_MISMATCH"))
                .count();
        System.out.println("Total links in [" + title + "]: " + links.size() + " | problems: " + problems);
    }
}
