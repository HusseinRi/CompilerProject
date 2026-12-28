import java.util.List;

/**
 * اختبار التسليم: عرض تفاصيل منتج — يقرأ ملفات حقيقية ويمرّرها على
 * Lexer/Parser/Visitor.
 */
public class TestProductDetails {

        public static void main(String[] args) throws Exception {
                TestSupport.runScenario(
                                "Product Details",
                                List.of("input/ProductEntity.txt", "input/springController.txt"),
                                "input/product-details.html",
                                "input/style.css");
        }
}
