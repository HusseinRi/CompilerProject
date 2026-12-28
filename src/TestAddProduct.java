import java.util.List;

/**
 * اختبار التسليم: إضافة منتج — يقرأ ملفات حقيقية ويمرّرها على
 * Lexer/Parser/Visitor.
 */
public class TestAddProduct {

        public static void main(String[] args) throws Exception {
                TestSupport.runScenario(
                                "Add Product",
                                List.of("input/ProductEntity.txt", "input/springController.txt"),
                                "input/add-product.html",
                                "input/style.css");
        }
}
