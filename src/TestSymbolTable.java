import java.util.List;

public class TestSymbolTable {
        public static void main(String[] args) {
                SymbolTable table = new SymbolTable();
                SymbolTableBuilder builder = new SymbolTableBuilder();

                // 1. Java: كلاس + حقل + دالة
                JavaFieldNode serviceField = new JavaFieldNode(
                                8, "ProductService", "productService", List.of("@Autowired"));
                JavaMethodNode listMethod = new JavaMethodNode(
                                14, "String", "listProducts", List.of("Model model"),
                                List.of("@GetMapping(\"/products\")"));
                JavaTypeDeclNode controllerClass = new JavaTypeDeclNode(
                                5, "class", "ProductController", List.of("@Controller"),
                                List.of(serviceField), List.of(listMethod));
                builder.addJavaTypeDeclaration(table, "ProductController.java", "com.example.controller",
                                controllerClass);

                // 2. HTML + Thymeleaf: عناصر وخصائص
                HtmlAttributeNode thEachAttr = new HtmlAttributeNode(10, "th:each", "prod : ${products}", true);
                HtmlAttributeNode thTextAttr = new HtmlAttributeNode(11, "th:text", "${prod.name}", true);
                HtmlElementNode spanNode = new HtmlElementNode(11, "span", List.of(thTextAttr), List.of());
                HtmlElementNode divNode = new HtmlElementNode(10, "div", List.of(thEachAttr), List.of(spanNode));
                builder.addHtmlElement(table, "products.html", "templates/products.html", divNode);

                // 3. CSS: قاعدة وتصريحات
                CssDeclarationNode displayDecl = new CssDeclarationNode(4, "display", "flex");
                CssDeclarationNode gapDecl = new CssDeclarationNode(5, "gap", "16px");
                CssRuleNode cardRule = new CssRuleNode(3, List.of(".product-card"), List.of(displayDecl, gapDecl));
                builder.addCssRule(table, "styles.css", "static/styles.css", cardRule);

                // اختبار الاستعلام، البحث، التعديل، والحذف
                System.out.println("Exists listProducts? " + table.exists("listProducts"));
                System.out.println("Thymeleaf attributes count: " + table.getByKind("ThymeleafAttribute").size());
                System.out.println("CSS declarations count: " + table.getByKind("CssDeclaration").size());

                table.updateDetail(
                                "listProducts",
                                "com.example.controller.ProductController",
                                "@GetMapping(\"/products\") | Return: String | Params: (Model model) | View: products"

                );

                // اختبار lookup
                SymbolEntry method = table.lookup("listProducts");
                System.out.println("\nLookup listProducts: " + (method != null));

                // اختبار lookupInScope
                SymbolEntry scopedMethod = table.lookupInScope(
                                "listProducts",
                                "com.example.controller.ProductController");
                System.out.println("Lookup in scope: " + (scopedMethod != null));

                // اختبار lookupAll
                System.out.println("LookupAll listProducts: "
                                + table.lookupAll("listProducts").size());

                // اختبار getByScope
                System.out.println("Symbols in ProductController scope: "
                                + table.getByScope("com.example.controller.ProductController").size());

                // اختبار getByFile
                System.out.println("Symbols in ProductController.java: "
                                + table.getByFile("ProductController.java").size());

                // اختبار updateEntry
                boolean updated = table.updateEntry(
                                "listProducts",
                                "com.example.controller.ProductController",
                                "String",
                                "Updated method details");
                System.out.println("UpdateEntry: " + updated);

                // اختبار removeSymbol باستخدام رمز تجريبي
                table.addSymbol(
                                "temporarySymbol",
                                "Variable",
                                "String",
                                "GLOBAL",
                                "Test.java",
                                1,
                                "Temporary test symbol");

                boolean removed = table.removeSymbol("temporarySymbol", "GLOBAL");
                System.out.println("RemoveSymbol: " + removed);

                // طباعة الجدول الكامل
                table.printTable();
        }
}