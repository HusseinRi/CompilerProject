import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.ArrayList;
import java.util.List;

public class JavaAstBuilderVisitor extends JavaParserBaseVisitor<JavaAstNode> {

    @Override
    public JavaAstNode visitCompilationUnit(JavaParser.CompilationUnitContext ctx) {
        int line = ctx.getStart() != null ? ctx.getStart().getLine() : 1;
        List<String> annotations = extractAnnotations(ctx);
        List<JavaTypeDeclNode> types = new ArrayList<>();

        collectTypes(ctx, types, line);
        return new JavaCompilationUnitNode(line, annotations, types);
    }

    private void collectTypes(ParseTree tree, List<JavaTypeDeclNode> types, int defaultLine) {
        for (int i = 0; i < tree.getChildCount(); i++) {
            ParseTree child = tree.getChild(i);
            int childLine = getLine(child, defaultLine);

            if (child instanceof JavaParser.ClassDeclarationContext classCtx) {
                String name = extractTypeName(classCtx);
                int declLine = getDeclLine(classCtx, childLine);
                List<String> ann = collectAnnotationsForDeclaration(tree, child);
                List<JavaFieldNode> fields = new ArrayList<>();
                List<JavaMethodNode> methods = new ArrayList<>();
                collectMembers(classCtx, fields, methods, declLine);
                types.add(new JavaTypeDeclNode(declLine, "class", name, ann, fields, methods));
            } else if (child instanceof JavaParser.InterfaceDeclarationContext ifaceCtx) {
                String name = extractTypeName(ifaceCtx);
                int declLine = getDeclLine(ifaceCtx, childLine);
                List<String> ann = collectAnnotationsForDeclaration(tree, child);
                List<JavaFieldNode> fields = new ArrayList<>();
                List<JavaMethodNode> methods = new ArrayList<>();
                collectMembers(ifaceCtx, fields, methods, declLine);
                types.add(new JavaTypeDeclNode(declLine, "interface", name, ann, fields, methods));
            } else {
                collectTypes(child, types, childLine);
            }
        }
    }

    private void collectMembers(ParseTree tree, List<JavaFieldNode> fields, List<JavaMethodNode> methods, int defaultLine) {
        for (int i = 0; i < tree.getChildCount(); i++) {
            ParseTree child = tree.getChild(i);
            String ruleName = child.getClass().getSimpleName();
            int memberLine = getLine(child, defaultLine);

            if (ruleName.contains("FieldDeclaration")) {
                String formattedField = formatFieldDeclaration(child);
                List<String> ann = collectAnnotationsForDeclaration(tree, child);
                fields.add(new JavaFieldNode(memberLine, "field", formattedField, ann));
            } else if (ruleName.contains("MethodDeclaration") || ruleName.contains("InterfaceMethodDeclaration")) {
                String methodName = extractMethodName(child);
                int methodLine = getMethodNameLine(child, memberLine);
                List<String> ann = collectAnnotationsForDeclaration(tree, child);
                methods.add(new JavaMethodNode(methodLine, "method", methodName, List.of(), ann));
            } else {
                collectMembers(child, fields, methods, memberLine);
            }
        }
    }

    private String extractTypeName(ParseTree typeNode) {
        List<TerminalNode> terminals = new ArrayList<>();
        collectTerminals(typeNode, terminals);

        boolean seenTypeKeyword = false;
        for (TerminalNode term : terminals) {
            String text = term.getText();
            if ("class".equals(text) || "interface".equals(text)) {
                seenTypeKeyword = true;
                continue;
            }
            if (seenTypeKeyword && term.getSymbol() != null
                    && term.getSymbol().getType() == JavaLexer.IDENTIFIER) {
                return text;
            }
        }

        String fallback = extractIdentifier(typeNode);
        return fallback.isEmpty() ? typeNode.getText() : fallback;
    }

    private String extractMethodName(ParseTree methodNode) {
        List<TerminalNode> terminals = new ArrayList<>();
        collectTerminals(methodNode, terminals);

        for (int i = 0; i < terminals.size(); i++) {
            TerminalNode current = terminals.get(i);
            if ("(".equals(current.getText())) {
                for (int j = i - 1; j >= 0; j--) {
                    TerminalNode prev = terminals.get(j);
                    if (prev.getSymbol().getType() == JavaLexer.IDENTIFIER) {
                        return prev.getText();
                    }
                }
            }
        }

        String fallback = extractIdentifier(methodNode);
        return fallback.isEmpty() ? methodNode.getText() : fallback;
    }

    private int getMethodNameLine(ParseTree methodNode, int fallbackLine) {
        List<TerminalNode> terminals = new ArrayList<>();
        collectTerminals(methodNode, terminals);

        for (int i = 0; i < terminals.size(); i++) {
            TerminalNode current = terminals.get(i);
            if ("(".equals(current.getText())) {
                for (int j = i - 1; j >= 0; j--) {
                    TerminalNode prev = terminals.get(j);
                    if (prev.getSymbol().getType() == JavaLexer.IDENTIFIER) {
                        return prev.getSymbol().getLine();
                    }
                }
            }
        }
        return fallbackLine;
    }

    private String formatFieldDeclaration(ParseTree fieldNode) {
        List<TerminalNode> terminals = new ArrayList<>();
        collectTerminals(fieldNode, terminals);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < terminals.size(); i++) {
            String text = terminals.get(i).getText();
            if (";".equals(text)) {
                break;
            }
            if (!sb.isEmpty() && needsSpaceBetween(sb.toString(), text)) {
                sb.append(" ");
            }
            sb.append(text);
        }
        return sb.toString();
    }

    private boolean needsSpaceBetween(String current, String next) {
        if ("<".equals(next) || ">".equals(next) || ".".equals(next) || "[".equals(next) || "]".equals(next)) {
            return false;
        }
        if (current.endsWith("<") || current.endsWith(".") || current.endsWith("[")) {
            return false;
        }
        if ("=".equals(next) || current.endsWith("=")) {
            return true;
        }
        char lastChar = current.charAt(current.length() - 1);
        char firstNext = next.charAt(0);
        return (Character.isLetterOrDigit(lastChar) || lastChar == '>')
                && (Character.isLetterOrDigit(firstNext) || firstNext == '<');
    }

    private List<String> collectAnnotationsForDeclaration(ParseTree parent, ParseTree target) {
        List<String> result = new ArrayList<>();
        if (parent != null) {
            result.addAll(extractAnnotationsBefore(parent, target));
        }
        if (parent instanceof ParserRuleContext prc && prc.getParent() != null) {
            ParseTree grandParent = prc.getParent();
            result.addAll(extractAnnotationsBefore(grandParent, prc));
        }
        return result;
    }

    private List<String> extractAnnotationsBefore(ParseTree container, ParseTree target) {
        List<String> result = new ArrayList<>();
        for (int i = 0; i < container.getChildCount(); i++) {
            ParseTree child = container.getChild(i);
            if (child == target) {
                break;
            }
            if (child.getClass().getSimpleName().contains("Annotation") || child.getText().startsWith("@")) {
                result.add(child.getText());
            } else if (child instanceof ParserRuleContext) {
                collectDirectAnnotations(child, result);
            }
        }
        return result;
    }

    private void collectDirectAnnotations(ParseTree node, List<String> out) {
        for (int i = 0; i < node.getChildCount(); i++) {
            ParseTree c = node.getChild(i);
            if (c.getClass().getSimpleName().contains("Annotation") || c.getText().startsWith("@")) {
                out.add(c.getText());
            } else if (!(c instanceof JavaParser.ClassDeclarationContext)
                    && !(c instanceof JavaParser.InterfaceDeclarationContext)) {
                collectDirectAnnotations(c, out);
            }
        }
    }

    private List<String> extractAnnotations(ParseTree tree) {
        List<String> result = new ArrayList<>();
        collectAnnotationsRecursive(tree, result);
        return result;
    }

    private void collectAnnotationsRecursive(ParseTree tree, List<String> result) {
        for (int i = 0; i < tree.getChildCount(); i++) {
            ParseTree child = tree.getChild(i);
            if (child.getClass().getSimpleName().contains("Annotation")) {
                result.add(child.getText());
            } else if (!(child instanceof ParserRuleContext ctx && ctx.getRuleIndex() == JavaParser.RULE_classDeclaration)) {
                collectAnnotationsRecursive(child, result);
            }
        }
    }

    private String extractIdentifier(ParseTree node) {
        for (int i = 0; i < node.getChildCount(); i++) {
            ParseTree child = node.getChild(i);
            if (child instanceof TerminalNode term && term.getSymbol().getType() == JavaLexer.IDENTIFIER) {
                return term.getText();
            }
            String nested = extractIdentifier(child);
            if (!nested.isEmpty()) {
                return nested;
            }
        }
        return "";
    }

    private int getDeclLine(ParseTree declNode, int fallbackLine) {
        List<TerminalNode> terminals = new ArrayList<>();
        collectTerminals(declNode, terminals);
        for (int i = 0; i < terminals.size(); i++) {
            String txt = terminals.get(i).getText();
            if (("class".equals(txt) || "interface".equals(txt)) && i + 1 < terminals.size()) {
                Token nextTok = terminals.get(i + 1).getSymbol();
                if (nextTok != null && nextTok.getLine() > 0) {
                    return nextTok.getLine();
                }
            }
        }
        return fallbackLine;
    }

    private int getLine(ParseTree tree, int defaultLine) {
        if (tree instanceof ParserRuleContext prc && prc.getStart() != null && prc.getStart().getLine() > 0) {
            return prc.getStart().getLine();
        }
        if (tree instanceof TerminalNode term && term.getSymbol() != null && term.getSymbol().getLine() > 0) {
            return term.getSymbol().getLine();
        }
        return defaultLine;
    }

    private void collectTerminals(ParseTree tree, List<TerminalNode> out) {
        if (tree instanceof TerminalNode term) {
            out.add(term);
            return;
        }
        for (int i = 0; i < tree.getChildCount(); i++) {
            collectTerminals(tree.getChild(i), out);
        }
    }
}