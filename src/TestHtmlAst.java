public class TestHtmlAst {

    public static void main(String[] args) throws Exception {
        HtmlDocumentNode doc = TestSupport.parseHtml("input/add-product.html");

        System.out.println("=== شجرة HTML/Thymeleaf AST ===");
        AstPrinter.print(doc);
    }
}
