import java.util.List;
import java.util.Map;
import java.util.Set;

public class TestAddProduct {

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

        // 2. Controller لإضافة منتج (عرض النموذج + حفظ المنتج)
        JavaFieldNode productServiceField = new JavaFieldNode(9, "ProductService", "productService", List.of("@Autowired"));

        JavaMethodNode showAddFormMethod = new JavaMethodNode(
                15,
                "String",
                "showAddForm",
                List.of("Model model"),
                List.of("@GetMapping(\"/products/add\") | View: add-product | ModelAttrs: [product]")
        );

        JavaMethodNode saveProductMethod = new JavaMethodNode(
                22,
                "String",
                "saveProduct",
                List.of("@ModelAttribute(\"product\") Product product"),
                List.of("@PostMapping(\"/products/add\") | View: products | ModelAttrs: [product]")
        );

        JavaTypeDeclNode productController = new JavaTypeDeclNode(
                6,
                "class",
                "ProductController",
                List.of("@Controller"),
                List.of(productServiceField),
                List.of(showAddFormMethod, saveProductMethod)
        );

        JavaCompilationUnitNode controllerCu = new JavaCompilationUnitNode(
                1,
                List.of("com", "example", "controller"),
                List.of(productController)
        );

        // 3. قالب Thymeleaf لإضافة منتج (add-product.html)
        HtmlAttributeNode formObjectAttr = new HtmlAttributeNode(10, "th:object", "${product}", true);
        HtmlAttributeNode formActionAttr = new HtmlAttributeNode(10, "th:action", "@{/products/add}", true);
        HtmlAttributeNode formClassAttr = new HtmlAttributeNode(10, "class", "product-form", false);

        HtmlAttributeNode imgFieldAttr = new HtmlAttributeNode(11, "th:field", "*{image}", true);
        HtmlElementNode imgInput = new HtmlElementNode(11, "input", List.of(imgFieldAttr), List.of());

        HtmlAttributeNode nameFieldAttr = new HtmlAttributeNode(12, "th:field", "*{name}", true);
        HtmlElementNode nameInput = new HtmlElementNode(12, "input", List.of(nameFieldAttr), List.of());

        HtmlAttributeNode priceFieldAttr = new HtmlAttributeNode(13, "th:field", "*{price}", true);
        HtmlElementNode priceInput = new HtmlElementNode(13, "input", List.of(priceFieldAttr), List.of());

        HtmlAttributeNode detailsFieldAttr = new HtmlAttributeNode(14, "th:field", "*{details}", true);
        HtmlElementNode detailsInput = new HtmlElementNode(14, "textarea", List.of(detailsFieldAttr), List.of());

        HtmlElementNode formElem = new HtmlElementNode(
                10,
                "form",
                List.of(formObjectAttr, formActionAttr, formClassAttr),
                List.of(imgInput, nameInput, priceInput, detailsInput)
        );
        HtmlDocumentNode addTemplateDoc = new HtmlDocumentNode(1, List.of(formElem));

        // 4. قاعدة CSS لـ .product-form
        CssDeclarationNode formPaddingDecl = new CssDeclarationNode(2, "padding", "16px");
        CssRuleNode formRule = new CssRuleNode(1, List.of(".product-form"), List.of(formPaddingDecl));
        CssStylesheetNode cssSheet = new CssStylesheetNode(1, List.of(formRule));

        // 5. طباعة شجرة AST الكاملة
        System.out.println("=== AST: Product Model ===");
        AstPrinter.print(productClass);
        System.out.println("=== AST: ProductController (Add Product) ===");
        AstPrinter.print(controllerCu);
        System.out.println("=== AST: add-product.html ===");
        AstPrinter.print(addTemplateDoc);
        System.out.println("=== AST: styles.css ===");
        AstPrinter.print(cssSheet);

        // 6. تعبئة وبناء Symbol Table
        builder.addJavaTypeDeclaration(symbolTable, "Product.java", "com.example.model", productClass);
        builder.addJavaCompilationUnit(symbolTable, "ProductController.java", "com.example.controller", controllerCu);
        builder.addHtmlDocument(symbolTable, "templates/add-product.html", "templates/add-product.html", addTemplateDoc);
        builder.addCssStylesheet(symbolTable, "static/css/styles.css", "static/css/styles.css", cssSheet);

        symbolTable.printTable();

        // 7. تحليل العلاقات
        Set<String> availableTemplates = Set.of("add-product.html", "products.html");
        Map<String, Set<String>> modelFieldsByType = Map.of(
                "product", Set.of("image", "name", "price", "details")
        );

        RelationshipAnalyzer analyzer = new RelationshipAnalyzer();
        List<RelationshipEntry> links = analyzer.analyze(symbolTable, availableTemplates, modelFieldsByType);
        analyzer.printRelationships();
        System.out.println("Total links in [Add Product]: " + links.size());
    }
}