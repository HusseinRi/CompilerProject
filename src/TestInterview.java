import java.util.List;

/** Terminal demonstration: Tokens -> Parse Tree -> AST -> Symbols -> Relationships. */
public class TestInterview {
    public static void main(String[] args) throws Exception {
        String scenario = args.length == 0 ? "list" : args[0];
        String html = switch (scenario) {
            case "list" -> "input/products.html";
            case "add" -> "input/add-product.html";
            case "details" -> "input/product-details.html";
            default -> throw new IllegalArgumentException("Use: TestInterview [list|add|details]");
        };
        TestSupport.runScenario("Interview: " + scenario,
                List.of("input/ProductEntity.txt", "input/springController.txt"),
                html, "input/style.css", true);
    }
}
