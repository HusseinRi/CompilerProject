
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class TestFullIntegration {

        public static void main(String[] args) throws Exception {

                SymbolTable table = new SymbolTable();
                SymbolTableBuilder builder = new SymbolTableBuilder();

                // 1. Analyze Java files and build AST
                List<String> javaFiles = List.of(
                                "input/ProductEntity.txt",
                                "input/ProductRepository.txt",
                                "input/ProductService.txt",
                                "input/springController.txt");

                for (String file : javaFiles) {

                        Path path = Path.of(file);
                        CharStream input = CharStreams.fromPath(path);

                        JavaLexer lexer = new JavaLexer(input);
                        CommonTokenStream tokens = new CommonTokenStream(lexer);

                        JavaParser parser = new JavaParser(tokens);
                        JavaParser.CompilationUnitContext tree = parser.compilationUnit();

                        JavaAstBuilderVisitor javaVisitor = new JavaAstBuilderVisitor(tokens);

                        JavaCompilationUnitNode ast = (JavaCompilationUnitNode) javaVisitor.visit(tree);

                        System.out.println("=== AST: " + file + " ===");
                        AstPrinter.print(ast);

                        builder.addNodes(
                                        table,
                                        path.getFileName().toString(),
                                        "GLOBAL",
                                        List.of(ast));
                }

                // 2. Analyze HTML files and build AST
                List<String> htmlFiles = List.of(
                                "input/add-product.html",
                                "input/product-details.html",
                                "input/products.html");

                HtmlAstBuilderVisitor htmlVisitor = new HtmlAstBuilderVisitor();

                for (String file : htmlFiles) {

                        Path path = Path.of(file);
                        CharStream input = CharStreams.fromPath(path);

                        HTMLLexer lexer = new HTMLLexer(input);
                        CommonTokenStream tokens = new CommonTokenStream(lexer);

                        HTMLParser parser = new HTMLParser(tokens);
                        HTMLParser.DocumentContext tree = parser.document();

                        HtmlDocumentNode ast = (HtmlDocumentNode) htmlVisitor.visit(tree);

                        System.out.println("=== AST: " + file + " ===");
                        AstPrinter.print(ast);

                        builder.addNodes(
                                        table,
                                        path.getFileName().toString(),
                                        "templates",
                                        List.of(ast));
                }

                // 3. Analyze CSS file and build AST
                Path cssPath = Path.of("input/style.css");

                CharStream cssInput = CharStreams.fromPath(cssPath);
                CSSLexer cssLexer = new CSSLexer(cssInput);
                CommonTokenStream cssTokens = new CommonTokenStream(cssLexer);

                CSSParser cssParser = new CSSParser(cssTokens);
                CSSParser.StylesheetContext cssTree = cssParser.stylesheet();

                CssAstBuilderVisitor cssVisitor = new CssAstBuilderVisitor();

                CssStylesheetNode cssAst = (CssStylesheetNode) cssVisitor.visit(cssTree);

                System.out.println("=== AST: input/style.css ===");
                AstPrinter.print(cssAst);

                builder.addNodes(
                                table,
                                cssPath.getFileName().toString(),
                                "static",
                                List.of(cssAst));

                // 4. Print Symbol Table
                System.out.println("\n========== FULL INTEGRATION SYMBOL TABLE ==========");

                table.printTable();

                System.out.println("\nTotal symbols: " + table.size());

                // 5. Analyze relationships
                Set<String> availableTemplates = Set.of(
                                "add-product.html",
                                "product-details.html",
                                "products.html");

                RelationshipAnalyzer analyzer = new RelationshipAnalyzer();

                List<RelationshipEntry> relationships = analyzer.analyze(table, availableTemplates);

                analyzer.printRelationships();
        }

}
