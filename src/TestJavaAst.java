
import java.util.List;

public class TestJavaAst {

    public static void main(String[] args) throws Exception {

        List<String> files = List.of(
                "input/ProductEntity.txt",
                "input/ProductRepository.txt",
                "input/ProductService.txt",
                "input/springController.txt");

        for (String filePath : files) {

            JavaCompilationUnitNode ast = TestSupport.parseJava(filePath);

            System.out.println("=== الملف: " + filePath + " ===");
            AstPrinter.print(ast);
        }
    }
}
