import java.util.List;

/**
 * اختبار التسليم: عرض المنتجات — يقرأ ملفات حقيقية ويمرّرها على
 * Lexer/Parser/Visitor.
 */
public class TestListProducts {

        public static void main(String[] args) throws Exception {
                TestSupport.runScenario(
                                "List Products",
                                List.of("input/ProductEntity.txt", "input/springController.txt"),
                                "input/products.html",
                                "input/style.css");
        }
}