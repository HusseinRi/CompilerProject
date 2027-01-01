
import java.nio.file.Path;
import java.util.List;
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
                        JavaCompilationUnitNode ast = TestSupport.parseJava(file);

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

                for (String file : htmlFiles) {

                        Path path = Path.of(file);
                        HtmlDocumentNode ast = TestSupport.parseHtml(file);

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

                CssStylesheetNode cssAst = TestSupport.parseCss(cssPath.toString());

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
                Set<String> availableTemplates = TestSupport.availableTemplates();

                RelationshipAnalyzer analyzer = new RelationshipAnalyzer();

                List<RelationshipEntry> relationships = analyzer.analyze(table, availableTemplates);

                analyzer.printRelationships();
                if (relationships.stream().anyMatch(r -> r.getStatus().startsWith("MISSING")
                                || "METHOD_MISMATCH".equals(r.getStatus()))) {
                        throw new IllegalStateException("Full integration contains relationship errors");
                }
        }

}
