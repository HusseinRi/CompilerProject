import java.util.List;
import java.util.Map;
import java.util.Set;

public class TestListProducts {

    public static void main(String[] args) {
        SymbolTable symbolTable = new SymbolTable();
        SymbolTableBuilder builder = new SymbolTableBuilder();

        // 1. نموذج المنتج بالحقول الأربعة المطلوبة: صورة، اسم المنتج، سعر المنتج، تفاصيل المنتج
        JavaFieldNode imageField = new JavaFieldNode(4, "String", "image", List.of());
        JavaFieldNode nameField = new JavaFieldNode(5, "String", "name", List.of());
        JavaFieldNode priceField = new JavaFieldNode(6, "double", "price", List.of());
        JavaFieldNode detailsField = new JavaFieldNode(7, "String", "details", List.of());

        JavaTypeDeclNode productClass = new JavaTypeDeclNode(
                3,
                "class",
                "Product",
                List.of("@Entity"),
                List.of(imageField, nameField, priceField, detailsField),
                List.of()
        );

        // 2. Controller لعرض المنتجات
        JavaFieldNode productServiceField = new JavaFieldNode(9, "ProductService", "productService", List.of("@Autowired"));
        JavaMethodNode listProductsMethod = new JavaMethodNode(
                15,
                "String",
                "listProducts",
                List.of("Model model"),
                List.of("@GetMapping(\"/products\") | View: products | ModelAttrs: [products]")
        );
        JavaTypeDeclNode productController = new JavaTypeDeclNode(
                6,
                "class",
                "ProductController",
                List.of("@Controller"),
                List.of(productServiceField),
                List.of(listProductsMethod)
        );

        JavaCompilationUnitNode controllerCu = new JavaCompilationUnitNode(
                1,
                List.of("com", "example", "controller"),
                List.of(productController)
        );
        // 3. قالب Thymeleaf لعرض المنتجات (products.html)
        HtmlAttributeNode eachAttr = new HtmlAttributeNode(10, "th:each", "prod : ${products}", true);
        HtmlAttributeNode cardClassAttr = new HtmlAttributeNode(10, "class", "product-card", false);

        HtmlAttributeNode imgSrcAttr = new HtmlAttributeNode(11, "th:src", "@{${prod.image}}", true);
        HtmlElementNode imgElem = new HtmlElementNode(11, "img", List.of(imgSrcAttr), List.of());

        HtmlAttributeNode nameTextAttr = new HtmlAttributeNode(12, "th:text", "${prod.name}", true);
        HtmlElementNode nameElem = new HtmlElementNode(12, "h3", List.of(nameTextAttr), List.of());

        HtmlAttributeNode priceTextAttr = new HtmlAttributeNode(13, "th:text", "${prod.price}", true);
        HtmlElementNode priceElem = new HtmlElementNode(13, "span", List.of(priceTextAttr), List.of());

        HtmlAttributeNode detailsTextAttr = new HtmlAttributeNode(14, "th:text", "${prod.details}", true);
        HtmlElementNode detailsElem = new HtmlElementNode(14, "p", List.of(detailsTextAttr), List.of());

        HtmlElementNode cardDiv = new HtmlElementNode(
                10,
                "div",
                List.of(eachAttr, cardClassAttr),
                List.of(imgElem, nameElem, priceElem, detailsElem)
        );
        HtmlDocumentNode templateDoc = new HtmlDocumentNode(1, List.of(cardDiv));

        // 4. قاعدة CSS لـ .product-card
        CssDeclarationNode cardBorderDecl = new CssDeclarationNode(2, "border", "1px solid #ddd");
        CssRuleNode cardRule = new CssRuleNode(1, List.of(".product-card"), List.of(cardBorderDecl));
        CssStylesheetNode cssSheet = new CssStylesheetNode(1, List.of(cardRule));

        // 5. طباعة شجرة AST الكاملة (البند 6)
        System.out.println("=== AST: Product Model ===");
        AstPrinter.print(productClass);
        System.out.println("=== AST: ProductController ===");
        AstPrinter.print(controllerCu);
        System.out.println("=== AST: products.html ===");
        AstPrinter.print(templateDoc);
        System.out.println("=== AST: styles.css ===");
        AstPrinter.print(cssSheet);

        // 6. تعبئة وبناء Symbol Table (البند 5)
        builder.addJavaTypeDeclaration(symbolTable, "Product.java", "com.example.model", productClass);
        builder.addJavaCompilationUnit(symbolTable, "ProductController.java", "com.example.controller", controllerCu);
        builder.addHtmlDocument(symbolTable, "templates/products.html", "templates/products.html", templateDoc);
        builder.addCssStylesheet(symbolTable, "static/css/styles.css", "static/css/styles.css", cssSheet);

        symbolTable.printTable();

        // 7. تحليل العلاقات (البند 7)
        Set<String> availableTemplates = Set.of("products.html");
        Map<String, Set<String>> modelFieldsByType = Map.of(
                "products", Set.of("image", "name", "price", "details"),
                "product", Set.of("image", "name", "price", "details")
        );

        RelationshipAnalyzer analyzer = new RelationshipAnalyzer();
        List<RelationshipEntry> links = analyzer.analyze(symbolTable, availableTemplates, modelFieldsByType);
        analyzer.printRelationships();
        System.out.println("Total links in [List Products]: " + links.size());
    }
}