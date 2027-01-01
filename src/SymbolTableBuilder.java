import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class SymbolTableBuilder {

    // ================= بناء عام لمجموعة عقد =================

    public SymbolTable buildFromAstNodes(String fileName, String initialScope, Collection<? extends AstNode> nodes) {
        SymbolTable table = new SymbolTable();
        addNodes(table, fileName, initialScope, nodes);
        return table;
    }

    public void addNodes(SymbolTable table, String fileName, String currentScope, Collection<? extends AstNode> nodes) {
        if (table == null || nodes == null) {
            return;
        }
        String resolvedFile = (fileName != null && !fileName.isBlank()) ? fileName : "UNKNOWN";
        String resolvedScope = (currentScope != null && !currentScope.isBlank()) ? currentScope : "GLOBAL";

        for (AstNode node : nodes) {
            if (node == null) {
                continue;
            }
            if (node instanceof JavaCompilationUnitNode compilationUnitNode) {
                addJavaCompilationUnit(table, resolvedFile, resolvedScope, compilationUnitNode);
            } else if (node instanceof JavaTypeDeclNode typeDeclNode) {
                addJavaTypeDeclaration(table, resolvedFile, resolvedScope, typeDeclNode);
            } else if (node instanceof JavaFieldNode fieldNode) {
                addJavaField(table, resolvedFile, resolvedScope, fieldNode);
            } else if (node instanceof JavaMethodNode methodNode) {
                addJavaMethod(table, resolvedFile, resolvedScope, methodNode);
            } else if (node instanceof HtmlDocumentNode htmlDocumentNode) {
                addHtmlDocument(table, resolvedFile, resolvedScope, htmlDocumentNode);
            } else if (node instanceof HtmlElementNode htmlElementNode) {
                addHtmlElement(table, resolvedFile, resolvedScope, htmlElementNode);
            } else if (node instanceof HtmlAttributeNode htmlAttributeNode) {
                addHtmlAttribute(table, resolvedFile, resolvedScope, htmlAttributeNode);
            } else if (node instanceof HtmlTextNode htmlTextNode) {
                addHtmlText(table, resolvedFile, resolvedScope, htmlTextNode);
            } else if (node instanceof CssStylesheetNode cssStylesheetNode) {
                addCssStylesheet(table, resolvedFile, resolvedScope, cssStylesheetNode);
            } else if (node instanceof CssRuleNode cssRuleNode) {
                addCssRule(table, resolvedFile, resolvedScope, cssRuleNode);
            } else if (node instanceof CssDeclarationNode cssDeclarationNode) {
                addCssDeclaration(table, resolvedFile, resolvedScope, cssDeclarationNode);
            } else {
                String summary = node.summary() != null ? node.summary() : "";
                String symbolName = summary.isBlank() ? (node.getNodeName() + "_L" + node.getLineNumber()) : summary;
                table.addSymbol(symbolName, node.getNodeName(), "", resolvedScope,
                        resolvedFile, node.getLineNumber(), summary);
            }
        }
    }

    // ================= عقد Java =================

    public void addJavaCompilationUnit(SymbolTable table, String fileName, String parentScope,
            JavaCompilationUnitNode cuNode) {
        if (table == null || cuNode == null) {
            return;
        }
        String resolvedFile = (fileName != null && !fileName.isBlank()) ? fileName : "JavaFile.java";
        String resolvedScope = (parentScope != null && !parentScope.isBlank()) ? parentScope : "GLOBAL";
        int typeCount = (cuNode.types() != null) ? cuNode.types().size() : 0;
        String detail = "CompilationUnit types: " + typeCount + " | " + cuNode.summary();

        table.addSymbol(resolvedFile, "JavaCompilationUnit", "Java File",
                resolvedScope, resolvedFile, cuNode.getLineNumber(), detail, true);

        if (cuNode.types() != null) {
            for (JavaTypeDeclNode type : cuNode.types()) {
                addJavaTypeDeclaration(table, resolvedFile, resolvedScope, type);
            }
        }
    }

    public void addJavaTypeDeclaration(SymbolTable table, String fileName, String parentScope,
            JavaTypeDeclNode typeNode) {
        if (table == null || typeNode == null) {
            return;
        }
        String resolvedFile = (fileName != null && !fileName.isBlank()) ? fileName : "JavaFile.java";
        String resolvedParentScope = (parentScope != null && !parentScope.isBlank()) ? parentScope : "GLOBAL";
        String classScope = resolvedParentScope + "." + typeNode.name();

        String annText = formatAnnotations(typeNode.annotations());
        String detail = annText + "Kind: " + typeNode.kind()
                + " | Fields: " + (typeNode.fields() != null ? typeNode.fields().size() : 0)
                + " | Methods: " + (typeNode.methods() != null ? typeNode.methods().size() : 0);

        if (!table.addSymbol(typeNode.name(), "TypeDeclaration (" + typeNode.kind() + ")", typeNode.kind(),
                resolvedParentScope, resolvedFile, typeNode.getLineNumber(), detail)) {
            throw new IllegalArgumentException("Duplicate type in supported scope: " + resolvedParentScope + "."
                    + typeNode.name() + " (package namespaces are not resolved)");
        }

        if (typeNode.fields() != null) {
            for (JavaFieldNode field : typeNode.fields()) {
                addJavaField(table, resolvedFile, classScope, field);
            }
        }

        if (typeNode.methods() != null) {
            for (JavaMethodNode method : typeNode.methods()) {
                addJavaMethod(table, resolvedFile, classScope, method);
            }
        }
    }

    public void addJavaField(SymbolTable table, String fileName, String scope, JavaFieldNode fieldNode) {
        if (table == null || fieldNode == null) {
            return;
        }
        String resolvedFile = (fileName != null && !fileName.isBlank()) ? fileName : "JavaFile.java";
        String resolvedScope = (scope != null && !scope.isBlank()) ? scope : "GLOBAL";
        String detail = formatAnnotations(fieldNode.annotations()) + "Field declaration: " + fieldNode.summary();

        if (!table.addSymbol(fieldNode.name(), "Field", fieldNode.type(),
                resolvedScope, resolvedFile, fieldNode.getLineNumber(), detail)) {
            throw new IllegalArgumentException("Duplicate field: " + resolvedScope + "." + fieldNode.name());
        }
    }

    public void addJavaMethod(SymbolTable table, String classScope, JavaMethodNode methodNode) {
        addJavaMethod(table, "JavaFile.java", classScope, methodNode);
    }

    public void addJavaMethod(SymbolTable table, String fileName, String classScope, JavaMethodNode methodNode) {
        if (table == null || methodNode == null) {
            return;
        }
        String resolvedFile = (fileName != null && !fileName.isBlank()) ? fileName : "JavaFile.java";
        String resolvedScope = (classScope != null && !classScope.isBlank()) ? classScope : "JavaClass";

        String detail = formatAnnotations(methodNode.annotations())
                + "Return: " + methodNode.returnType()
                + " | Params: " + methodNode.parameters()
                + " | Body: " + methodNode.body();

        if (!table.addSymbol(methodNode.name(), "Method", methodNode.returnType(),
                resolvedScope, resolvedFile, methodNode.getLineNumber(), detail)) {
            throw new IllegalArgumentException("Duplicate method name in supported scope: " + methodNode.name());
        }
    }

    // ================= عقد HTML و Thymeleaf =================

    public void addHtmlDocument(SymbolTable table, String fileName, String scope, HtmlDocumentNode docNode) {
        if (table == null || docNode == null) {
            return;
        }
        String resolvedFile = (fileName != null && !fileName.isBlank()) ? fileName : "Template.html";
        String resolvedScope = (scope != null && !scope.isBlank()) ? scope : resolvedFile;

        int childCount = (docNode.children() != null) ? docNode.children().size() : 0;
        String detail = "Document children: " + childCount;

        table.addSymbol(resolvedFile, "HtmlDocument", "HTML/Thymeleaf Document",
                resolvedScope, resolvedFile, docNode.getLineNumber(), detail, true);

        String docScope = resolvedScope + ".Document";
        if (docNode.children() != null) {
            for (HtmlAstNode child : docNode.children()) {
                if (child instanceof HtmlElementNode childElement) {
                    addHtmlElement(table, resolvedFile, docScope, childElement);
                } else if (child instanceof HtmlAttributeNode childAttr) {
                    addHtmlAttribute(table, resolvedFile, docScope, childAttr);
                } else if (child instanceof HtmlTextNode childText) {
                    addHtmlText(table, resolvedFile, docScope, childText);
                } else if (child != null) {
                    String summary = child.summary() != null ? child.summary() : child.getNodeName();
                    table.addSymbol(summary, child.getNodeName(), "", docScope,
                            resolvedFile, child.getLineNumber(), summary, true);
                }
            }
        }
    }

    public void addHtmlElement(SymbolTable table, String fileName, String scope, HtmlElementNode elementNode) {
        if (table == null || elementNode == null) {
            return;
        }
        String resolvedFile = (fileName != null && !fileName.isBlank()) ? fileName : "Template.html";
        String resolvedScope = (scope != null && !scope.isBlank()) ? scope : resolvedFile;

        String elementName = "<" + elementNode.tagName() + "> (L" + elementNode.getLineNumber() + ")";
        String detail = "Attributes: " + (elementNode.attributes() != null ? elementNode.attributes().size() : 0)
                + " | Children: " + (elementNode.children() != null ? elementNode.children().size() : 0);

        table.addSymbol(elementName, "HtmlElement", elementNode.tagName(),
                resolvedScope, resolvedFile, elementNode.getLineNumber(), detail, true);

        // The table index distinguishes siblings, including elements on the same line.
        String childScope = resolvedScope + ".<" + elementNode.tagName() + ">#" + table.size();

        if (elementNode.attributes() != null) {
            for (HtmlAttributeNode attr : elementNode.attributes()) {
                addHtmlAttribute(table, resolvedFile, childScope, attr);
            }
        }

        if (elementNode.children() != null) {
            for (HtmlAstNode child : elementNode.children()) {
                if (child instanceof HtmlElementNode childElement) {
                    addHtmlElement(table, resolvedFile, childScope, childElement);
                } else if (child instanceof HtmlAttributeNode childAttr) {
                    addHtmlAttribute(table, resolvedFile, childScope, childAttr);
                } else if (child instanceof HtmlTextNode childText) {
                    addHtmlText(table, resolvedFile, childScope, childText);
                } else if (child != null) {
                    String textSummary = child.summary() != null ? child.summary() : child.getNodeName();
                    table.addSymbol(textSummary, child.getNodeName(), "", childScope,
                            resolvedFile, child.getLineNumber(), textSummary, true);
                }
            }
        }
    }

    public void addHtmlAttribute(SymbolTable table, String fileName, String scope, HtmlAttributeNode attrNode) {
        if (table == null || attrNode == null) {
            return;
        }
        String resolvedFile = (fileName != null && !fileName.isBlank()) ? fileName : "Template.html";
        String resolvedScope = (scope != null && !scope.isBlank()) ? scope : resolvedFile;

        String kind = attrNode.isThymeleaf() ? "ThymeleafAttribute" : "HtmlAttribute";
        String detail = attrNode.name() + " = \"" + attrNode.value() + "\"";

        table.addSymbol(attrNode.name(), kind, attrNode.value(),
                resolvedScope, resolvedFile, attrNode.getLineNumber(), detail, true);
    }

    public void addHtmlText(SymbolTable table, String fileName, String scope, HtmlTextNode textNode) {
        if (table == null || textNode == null) {
            return;
        }
        String resolvedFile = (fileName != null && !fileName.isBlank()) ? fileName : "Template.html";
        String resolvedScope = (scope != null && !scope.isBlank()) ? scope : resolvedFile;

        String content = textNode.text() != null ? textNode.text() : "";
        String symbolName = content.isBlank() ? ("HtmlText_L" + textNode.getLineNumber()) : content;
        String detail = "Text content: " + textNode.summary();

        table.addSymbol(symbolName, "HtmlText", "Text",
                resolvedScope, resolvedFile, textNode.getLineNumber(), detail, true);
    }

    // ================= عقد CSS =================

    public void addCssStylesheet(SymbolTable table, String fileName, String scope, CssStylesheetNode stylesheetNode) {
        if (table == null || stylesheetNode == null) {
            return;
        }
        String resolvedFile = (fileName != null && !fileName.isBlank()) ? fileName : "Stylesheet.css";
        String resolvedScope = (scope != null && !scope.isBlank()) ? scope : resolvedFile;

        int ruleCount = (stylesheetNode.rules() != null) ? stylesheetNode.rules().size() : 0;
        String detail = "Rules count: " + ruleCount;

        table.addSymbol(resolvedFile, "CssStylesheet", "CSS Stylesheet",
                resolvedScope, resolvedFile, stylesheetNode.getLineNumber(), detail, true);

        String sheetScope = resolvedScope + ".Stylesheet";
        if (stylesheetNode.rules() != null) {
            for (CssRuleNode rule : stylesheetNode.rules()) {
                addCssRule(table, resolvedFile, sheetScope, rule);
            }
        }
    }

    public void addCssRule(SymbolTable table, String fileName, String scope, CssRuleNode ruleNode) {
        if (table == null || ruleNode == null) {
            return;
        }
        String resolvedFile = (fileName != null && !fileName.isBlank()) ? fileName : "Stylesheet.css";
        String resolvedScope = (scope != null && !scope.isBlank()) ? scope : resolvedFile;

        String selectorsText = (ruleNode.selectors() != null && !ruleNode.selectors().isEmpty())
                ? String.join(", ", ruleNode.selectors())
                : "UnnamedRule";

        String ruleScope = resolvedScope + " {" + selectorsText + "}";

        List<String> declSummaries = new ArrayList<>();
        if (ruleNode.declarations() != null) {
            for (CssDeclarationNode decl : ruleNode.declarations()) {
                if (decl != null) {
                    addCssDeclaration(table, resolvedFile, ruleScope, decl);
                    declSummaries.add(decl.property() + ": " + decl.value());
                }
            }
        }

        String detail = "Selectors: [" + selectorsText + "] | Declarations: "
                + (declSummaries.isEmpty() ? "none" : String.join("; ", declSummaries));

        table.addSymbol(selectorsText, "CssRule", "CSS Rule",
                resolvedScope, resolvedFile, ruleNode.getLineNumber(), detail, true);
    }

    public void addCssDeclaration(SymbolTable table, String fileName, String ruleScope, CssDeclarationNode declNode) {
        if (table == null || declNode == null) {
            return;
        }
        String resolvedFile = (fileName != null && !fileName.isBlank()) ? fileName : "Stylesheet.css";
        String resolvedScope = (ruleScope != null && !ruleScope.isBlank()) ? ruleScope : resolvedFile;

        String detail = declNode.property() + ": " + declNode.value();
        table.addSymbol(declNode.property(), "CssDeclaration", declNode.value(),
                resolvedScope, resolvedFile, declNode.getLineNumber(), detail, true);
    }

    // ================= دوال مساعدة =================

    private String formatAnnotations(List<String> annotations) {
        if (annotations == null || annotations.isEmpty()) {
            return "";
        }
        return String.join(" ", annotations) + " | ";
    }
}
