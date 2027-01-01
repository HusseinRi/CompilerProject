import java.util.List;
import java.util.Map;
import java.util.Set;

public class TestRelationshipAnalysis {

    public static void main(String[] args) {
        SymbolTable symbolTable = new SymbolTable();
        SymbolTableBuilder builder = new SymbolTableBuilder();

        // 1. بناء عقد Java للـ Controller والمنتج
        JavaFieldNode productServiceField = new JavaFieldNode(
                8,
                "ProductService",
                "productService",
                List.of("@Autowired")
        );

        JavaMethodNode listProductsMethod = new JavaMethodNode(
                14,
                "String",
                "listProducts",
                List.of("Model model"),
                List.of("@GetMapping(\"/products\")"),
                "{ model.addAttribute(\"products\", products); return \"products\"; }"
        );

        JavaTypeDeclNode productController = new JavaTypeDeclNode(
                5,
                "class",
                "ProductController",
                List.of("@Controller"),
                List.of(productServiceField),
                List.of(listProductsMethod)
        );

        JavaFieldNode prodImageField = new JavaFieldNode(4, "String", "image", List.of());
        JavaFieldNode prodNameField = new JavaFieldNode(5, "String", "name", List.of());
        JavaFieldNode prodPriceField = new JavaFieldNode(6, "double", "price", List.of());
        JavaFieldNode prodDetailsField = new JavaFieldNode(7, "String", "details", List.of());
        JavaTypeDeclNode productClass = new JavaTypeDeclNode(
                3,
                "class",
                "Product",
                List.of("@Entity"),
                List.of(prodImageField, prodNameField, prodPriceField, prodDetailsField),
                List.of()
        );

        builder.addJavaTypeDeclaration(symbolTable, "ProductController.java", "com.example.controller", productController);
        builder.addJavaTypeDeclaration(symbolTable, "Product.java", "com.example.model", productClass);

        // 2. بناء عقد HTML / Thymeleaf لقالب products.html
        HtmlAttributeNode eachAttr = new HtmlAttributeNode(10, "th:each", "prod : ${products}", true);

        HtmlAttributeNode validImageAttr = new HtmlAttributeNode(11, "th:src", "@{${prod.image}}", true);
        HtmlElementNode imageImg = new HtmlElementNode(11, "img", List.of(validImageAttr), List.of());

        HtmlAttributeNode validNameAttr = new HtmlAttributeNode(12, "th:text", "${prod.name}", true);
        HtmlElementNode nameSpan = new HtmlElementNode(12, "span", List.of(validNameAttr), List.of());

        HtmlAttributeNode validPriceAttr = new HtmlAttributeNode(13, "th:text", "${prod.price}", true);
        HtmlElementNode priceSpan = new HtmlElementNode(13, "span", List.of(validPriceAttr), List.of());

        HtmlAttributeNode validDetailsAttr = new HtmlAttributeNode(14, "th:text", "${prod.details}", true);
        HtmlElementNode detailsP = new HtmlElementNode(14, "p", List.of(validDetailsAttr), List.of());

        HtmlElementNode cardDiv = new HtmlElementNode(
                10,
                "div",
                List.of(eachAttr),
                List.of(imageImg, nameSpan, priceSpan, detailsP)
        );

        HtmlDocumentNode docNode = new HtmlDocumentNode(1, List.of(cardDiv));
        builder.addHtmlDocument(symbolTable, "templates/products.html", "templates/products.html", docNode);

        // 3. تشغيل تحليل العلاقات (البند 7)
        Set<String> availableTemplates = Set.of("products.html");
        Set<String> productFields = Set.of("image", "name", "price", "details");
        Map<String, Set<String>> modelFieldsByType = Map.of(
                "products", productFields,
                "product", productFields
        );

        RelationshipAnalyzer analyzer = new RelationshipAnalyzer();
        List<RelationshipEntry> results = analyzer.analyze(symbolTable, availableTemplates, modelFieldsByType);

        analyzer.printRelationships();

        System.out.println("Total relationships: " + results.size());
        System.out.println("Missing product fields count: " + analyzer.getByStatus("MISSING_PRODUCT_FIELD").size());
    }
}
