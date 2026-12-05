public class AstPrinter {

    public static void print(AstNode node) {
        print(node, 0);
    }

    private static void print(AstNode node, int depth) {
        if (node == null) {
            return;
        }

        String indent = "  ".repeat(depth);
        String branch = depth == 0 ? "" : "└─ ";
        System.out.printf("%s%s[%s | Line %d] %s%n",
                indent, branch, node.getNodeName(), node.getLineNumber(), node.summary());

        if (node instanceof HtmlDocumentNode doc) {
            for (HtmlAstNode child : doc.children()) {
                print(child, depth + 1);
            }
        } else if (node instanceof HtmlElementNode elem) {
            for (HtmlAttributeNode attr : elem.attributes()) {
                print(attr, depth + 1);
            }
            for (HtmlAstNode child : elem.children()) {
                print(child, depth + 1);
            }
        } else if (node instanceof JavaCompilationUnitNode cu) {
            for (JavaTypeDeclNode type : cu.types()) {
                print(type, depth + 1);
            }
        } else if (node instanceof JavaTypeDeclNode type) {
            for (JavaFieldNode field : type.fields()) {
                print(field, depth + 1);
            }
            for (JavaMethodNode method : type.methods()) {
                print(method, depth + 1);
            }
        } else if (node instanceof CssStylesheetNode sheet) {
            for (CssRuleNode rule : sheet.rules()) {
                print(rule, depth + 1);
            }
        } else if (node instanceof CssRuleNode rule) {
            for (CssDeclarationNode decl : rule.declarations()) {
                print(decl, depth + 1);
            }
        }
    }
}