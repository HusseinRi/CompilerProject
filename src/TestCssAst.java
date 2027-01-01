public class TestCssAst {

    public static void main(String[] args) throws Exception {
        CssStylesheetNode ast = TestSupport.parseCss("input/style.css");

        System.out.println("=== شجرة CSS AST ===");
        AstPrinter.print(ast);
    }
}
