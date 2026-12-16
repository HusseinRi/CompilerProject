import java.util.List;
import java.util.Map;
import java.util.Set;

public class TestProductDetails {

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

        // 2. Controller لعرض تفاصيل منتج
        JavaFieldNode productServiceField = new JavaFieldNode(9, "ProductService", "productService", List.of("@Autowired"));
        JavaMethodNode getProductDetailsMethod = new JavaMethodNode(
                15,
                "String",
                "productDetails",
                List.of("@PathVariable Long id", "Model model"),
                List.of("@GetMapping(\"/products/{id}\") | View: product-details | ModelAttrs: [product]")
        );
        JavaTypeDeclNode productController = new JavaTypeDeclNode(
                6,
                "class",
                "ProductController",
                List.of("@Controller"),
                List.of(productServiceField),
                List.of(getProductDetailsMethod)
        );

        JavaCompilationUnitNode controllerCu = new JavaCompilationUnitNode(
                1,
                List.of("com", "example", "controller"),
                List.of(productController)
        );

        // 3. قالب Thymeleaf لعرض تفاصيل منتج (product-details.html)
        HtmlAttributeNode containerClassAttr = new HtmlAttributeNode(10, "class", "product-details-box", false);

        HtmlAttributeNode imgSrcAttr = new HtmlAttributeNode(11, "th:src", "@{${product.image}}", true);
        HtmlElementNode imgElem = new HtmlElementNode(11, "img", List.of(imgSrcAttr), List.of());

        HtmlAttributeNode nameTextAttr = new HtmlAttributeNode(12, "th:text", "${product.name}", true);
        HtmlElementNode nameElem = new HtmlElementNode(12, "h2", List.of(nameTextAttr), List.of());

        HtmlAttributeNode priceTextAttr = new HtmlAttributeNode(13, "th:text", "${product.price}", true);
        HtmlElementNode priceElem = new HtmlElementNode(13, "span", List.of(priceTextAttr), List.of());

        HtmlAttributeNode detailsTextAttr = new HtmlAttributeNode(14, "th:text", "${product.details}", true);
        HtmlElementNode detailsElem = new HtmlElementNode(14, "p", List.of(detailsTextAttr), List.of());

        HtmlElementNode detailsContainer = new HtmlElementNode(
                10,
                "div",
                List.of(containerClassAttr),
                List.of(imgElem, nameElem, priceElem, detailsElem)
        );
        HtmlDocumentNode detailsTemplateDoc = new HtmlDocumentNode(1, List.of(detailsContainer));

        // 4. قاعدة CSS لـ .product-details-box
        CssDeclarationNode boxShadowDecl = new CssDeclarationNode(2, "box-shadow", "0 2px 8px rgba(0,0,0,0.1)");
        CssRuleNode detailsRule = new CssRuleNode(1, List.of(".product-details-box"), List.of(boxShadowDecl));
        CssStylesheetNode cssSheet = new CssStylesheetNode(1, List.of(detailsRule));

        // 5. طباعة شجرة AST الكاملة
        System.out.println("=== AST: Product Model ===");
        AstPrinter.print(productClass);
        System.out.println("=== AST: ProductController (Product Details) ===");
        AstPrinter.print(controllerCu);
        System.out.println("=== AST: product-details.html ===");
        AstPrinter.print(detailsTemplateDoc);
        System.out.println("=== AST: styles.css ===");
        AstPrinter.print(cssSheet);

        // 6. تعبئة وبناء Symbol Table
        builder.addJavaTypeDeclaration(symbolTable, "Product.java", "com.example.model", productClass);
        builder.addJavaCompilationUnit(symbolTable, "ProductController.java", "com.example.controller", controllerCu);
        builder.addHtmlDocument(symbolTable, "templates/product-details.html", "templates/product-details.html", detailsTemplateDoc);
        builder.addCssStylesheet(symbolTable, "static/css/styles.css", "static/css/styles.css", cssSheet);

        symbolTable.printTable();

        // 7. تحليل العلاقات
        Set<String> availableTemplates = Set.of("product-details.html");
        Map<String, Set<String>> modelFieldsByType = Map.of(
                "product", Set.of("image", "name", "price", "details")
        );

        RelationshipAnalyzer analyzer = new RelationshipAnalyzer();
        List<RelationshipEntry> links = analyzer.analyze(symbolTable, availableTemplates, modelFieldsByType);
        analyzer.printRelationships();
        System.out.println("Total links in [Product Details]: " + links.size());
    }
}