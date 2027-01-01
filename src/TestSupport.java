import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

import java.nio.file.Path;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * دوال مشتركة للاختبارات الثلاثة المطلوبة (عرض المنتجات، إضافة منتج، تفاصيل
 * منتج).
 * تقرأ ملفات حقيقية من مجلد input وتمرّرها على Lexer -> Parser -> Visitor
 * ثم تطبع AST وجدول الرموز وتحليل العلاقات.
 */
public class TestSupport {

    /** One listener for both stages: never build an AST after a syntax/lexical error. */
    private static class AnalysisErrors extends BaseErrorListener {
        private final String file;
        private final StringBuilder messages = new StringBuilder();

        AnalysisErrors(String file) { this.file = file; }

        @Override
        public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                int line, int column, String message, RecognitionException exception) {
            messages.append(file).append(":").append(line).append(":").append(column + 1)
                    .append(" ").append(message).append(System.lineSeparator());
        }

        void check() {
            if (!messages.isEmpty()) throw new IllegalArgumentException(messages.toString());
        }
    }

    private static AnalysisErrors listen(String file, Lexer lexer, Parser parser) {
        AnalysisErrors errors = new AnalysisErrors(file);
        lexer.removeErrorListeners();
        parser.removeErrorListeners();
        lexer.addErrorListener(errors);
        parser.addErrorListener(errors);
        return errors;
    }

    private static void printAnalysis(String file, CommonTokenStream tokens, Parser parser,
            ParserRuleContext tree, boolean trace) {
        if (!trace) return;
        System.out.println("=== TOKENS: " + file + " ===");
        for (Token token : tokens.getTokens()) {
            String name = token.getType() == Token.EOF ? "EOF"
                    : parser.getVocabulary().getSymbolicName(token.getType());
            String text = token.getText().replace("\\", "\\\\").replace("\r", "\\r")
                    .replace("\n", "\\n").replace("\t", "\\t");
            System.out.printf("%d:%d %-20s %s%n", token.getLine(),
                    token.getCharPositionInLine() + 1, name, text);
        }
        System.out.println("=== PARSE TREE: " + file + " ===");
        System.out.println(tree.toStringTree(parser));
    }

    static Set<String> availableTemplates() throws Exception {
        try (var files = Files.list(Path.of("input"))) {
            return files.filter(p -> p.toString().endsWith(".html"))
                    .map(p -> p.getFileName().toString()).collect(java.util.stream.Collectors.toSet());
        }
    }

    private static List<AstNode> children(AstNode node) {
        List<AstNode> result = new ArrayList<>();
        if (node instanceof JavaCompilationUnitNode cu) result.addAll(cu.types());
        else if (node instanceof JavaTypeDeclNode type) { result.addAll(type.fields()); result.addAll(type.methods()); }
        else if (node instanceof HtmlDocumentNode doc) result.addAll(doc.children());
        else if (node instanceof HtmlElementNode element) { result.addAll(element.attributes()); result.addAll(element.children()); }
        else if (node instanceof CssStylesheetNode css) result.addAll(css.rules());
        else if (node instanceof CssRuleNode rule) result.addAll(rule.declarations());
        return result;
    }

    private static int validateNode(AstNode node, List<String> source, List<SymbolEntry> symbols) {
        if (node.getNodeName() == null || node.getNodeName().isBlank()
                || node.getLineNumber() < 1 || node.getLineNumber() > source.size()) {
            throw new IllegalStateException("Invalid AST metadata: " + node);
        }
        String name = null;
        String dataType = null;
        if (node instanceof JavaTypeDeclNode type) { name = type.name(); dataType = type.kind(); }
        else if (node instanceof JavaFieldNode field) { name = field.name(); dataType = field.type(); }
        else if (node instanceof JavaMethodNode method) { name = method.name(); dataType = method.returnType(); }
        else if (node instanceof HtmlAttributeNode attr) { name = attr.name(); dataType = attr.value(); }
        else if (node instanceof HtmlTextNode text) name = text.text();
        else if (node instanceof HtmlElementNode element) { name = "<" + element.tagName() + "> (L" + node.getLineNumber() + ")"; dataType = element.tagName(); }
        else if (node instanceof CssDeclarationNode declaration) { name = declaration.property(); dataType = declaration.value(); }
        else if (node instanceof CssRuleNode rule) name = String.join(", ", rule.selectors());
        String expectedName = name;
        String expectedType = dataType;
        if (name != null && symbols.stream().noneMatch(s -> expectedName.equals(s.getName())
                && s.getLineNumber() == node.getLineNumber() && !s.getScope().isBlank()
                && (expectedType == null || expectedType.equals(s.getDataType())))) {
            throw new IllegalStateException("AST node missing or incorrect in Symbol Table: " + node);
        }
        String marker = name;
        if (node instanceof HtmlElementNode element) marker = "<" + element.tagName();
        if (node instanceof CssRuleNode rule) marker = rule.selectors().getFirst().trim().split("\\s+")[0];
        if (marker != null && !source.get(node.getLineNumber() - 1).contains(marker.lines().findFirst().orElse(marker))) {
            throw new IllegalStateException("AST line does not match source: " + node);
        }
        int count = 1;
        for (AstNode child : children(node)) count += validateNode(child, source, symbols);
        return count;
    }

    private static void validateFile(AstNode ast, String file, SymbolTable table) throws Exception {
        List<SymbolEntry> symbols = table.getByFile(Path.of(file).getFileName().toString());
        int nodes = validateNode(ast, Files.readAllLines(Path.of(file)), symbols);
        if (nodes != symbols.size()) throw new IllegalStateException("AST/Symbol Table size mismatch: " + file);
    }

    private static void validateProduct(List<JavaCompilationUnitNode> javaAsts, HtmlDocumentNode html) {
        Set<String> required = Set.of("image", "name", "price", "details");
        boolean found = javaAsts.stream().flatMap(cu -> cu.types().stream()).anyMatch(type ->
                type.fields().stream().map(JavaFieldNode::name).collect(java.util.stream.Collectors.toSet()).containsAll(required));
        Set<String> used = new java.util.HashSet<>();
        List<AstNode> pending = new ArrayList<>(List.of(html));
        while (!pending.isEmpty()) {
            AstNode node = pending.removeLast();
            pending.addAll(children(node));
            if (node instanceof HtmlAttributeNode attr && attr.isThymeleaf()) {
                java.util.regex.Matcher expression = java.util.regex.Pattern.compile("[.$*]\\{?([\\w]+)}").matcher(attr.value());
                while (expression.find()) used.add(expression.group(1));
            }
        }
        if (!found || !used.containsAll(required)) throw new IllegalStateException("Product fields missing in Java or template: " + required);
    }

    static JavaCompilationUnitNode parseJava(String file) throws Exception {
        return parseJava(file, false);
    }

    static JavaCompilationUnitNode parseJava(String file, boolean trace) throws Exception {
        JavaLexer lexer = new JavaLexer(CharStreams.fromPath(Path.of(file)));
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        JavaParser parser = new JavaParser(tokens);
        AnalysisErrors errors = listen(file, lexer, parser);
        JavaParser.CompilationUnitContext tree = parser.compilationUnit();
        errors.check();
        printAnalysis(file, tokens, parser, tree, trace);
        return (JavaCompilationUnitNode) new JavaAstBuilderVisitor(tokens).visit(tree);
    }

    static HtmlDocumentNode parseHtml(String file) throws Exception {
        return parseHtml(file, false);
    }

    static HtmlDocumentNode parseHtml(String file, boolean trace) throws Exception {
        HTMLLexer lexer = new HTMLLexer(CharStreams.fromPath(Path.of(file)));
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        HTMLParser parser = new HTMLParser(tokens);
        AnalysisErrors errors = listen(file, lexer, parser);
        HTMLParser.DocumentContext tree = parser.document();
        errors.check();
        printAnalysis(file, tokens, parser, tree, trace);
        return (HtmlDocumentNode) new HtmlAstBuilderVisitor().visit(tree);
    }

    static CssStylesheetNode parseCss(String file) throws Exception {
        return parseCss(file, false);
    }

    static CssStylesheetNode parseCss(String file, boolean trace) throws Exception {
        CSSLexer lexer = new CSSLexer(CharStreams.fromPath(Path.of(file)));
        CSSParser parser = new CSSParser(new CommonTokenStream(lexer));
        AnalysisErrors errors = listen(file, lexer, parser);
        CSSParser.StylesheetContext tree = parser.stylesheet();
        errors.check();
        printAnalysis(file, (CommonTokenStream) parser.getTokenStream(), parser, tree, trace);
        return (CssStylesheetNode) new CssAstBuilderVisitor().visit(tree);
    }

    /** يشغّل سيناريو كامل من ملفات حقيقية: AST ثم Symbol Table ثم العلاقات. */
    static void runScenario(String title, List<String> javaFiles, String htmlFile, String cssFile) throws Exception {
        runScenario(title, javaFiles, htmlFile, cssFile, false);
    }

    static void runScenario(String title, List<String> javaFiles, String htmlFile, String cssFile,
            boolean trace) throws Exception {
        System.out.println("################ " + title + " ################");

        SymbolTable table = new SymbolTable();
        SymbolTableBuilder builder = new SymbolTableBuilder();
        List<JavaCompilationUnitNode> javaAsts = new ArrayList<>();

        for (String file : javaFiles) {
            JavaCompilationUnitNode ast = parseJava(file, trace);
            javaAsts.add(ast);
            System.out.println("=== AST: " + file + " ===");
            AstPrinter.print(ast);
            builder.addNodes(table, Path.of(file).getFileName().toString(), "GLOBAL", List.of(ast));
            validateFile(ast, file, table);
        }

        HtmlDocumentNode htmlAst = parseHtml(htmlFile, trace);
        System.out.println("=== AST: " + htmlFile + " ===");
        AstPrinter.print(htmlAst);
        builder.addNodes(table, Path.of(htmlFile).getFileName().toString(), "templates", List.of(htmlAst));
        validateFile(htmlAst, htmlFile, table);
        validateProduct(javaAsts, htmlAst);

        CssStylesheetNode cssAst = parseCss(cssFile, trace);
        System.out.println("=== AST: " + cssFile + " ===");
        AstPrinter.print(cssAst);
        builder.addNodes(table, Path.of(cssFile).getFileName().toString(), "static", List.of(cssAst));
        validateFile(cssAst, cssFile, table);

        table.printTable();

        RelationshipAnalyzer analyzer = new RelationshipAnalyzer();
        List<RelationshipEntry> links = analyzer.analyze(table, availableTemplates());
        analyzer.printRelationships();

        long problems = links.stream()
                .filter(r -> r.getStatus().startsWith("MISSING") || r.getStatus().equals("METHOD_MISMATCH"))
                .count();
        System.out.println("Total links in [" + title + "]: " + links.size() + " | problems: " + problems);
        long unverified = links.stream().filter(r -> r.getStatus().startsWith("UNVERIFIED")).count();
        System.out.println("Unverified links: " + unverified);
        if (problems > 0 || unverified > 0) throw new IllegalStateException("Unresolved relationships in " + title);
        String template = Path.of(htmlFile).getFileName().toString();
        if (links.stream().noneMatch(r -> "CONTROLLER_ENDPOINT_TO_TEMPLATE".equals(r.getRelationType())
                && template.equals(r.getTarget()) && "MATCHED".equals(r.getStatus()))) {
            throw new IllegalStateException("Template has no matching controller: " + template);
        }
        System.out.println("PASS: syntax, AST/source lines, Symbol Table, product fields and relationships");
    }
}
