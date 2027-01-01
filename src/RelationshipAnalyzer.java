import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RelationshipAnalyzer {

    private static final Pattern EXPRESSION_PATTERN = Pattern.compile("\\$\\{([^}]+)}|\\*\\{([^}]+)}");
    private static final Pattern EACH_PATTERN = Pattern
            .compile("^\\s*([A-Za-z_][A-Za-z0-9_]*)\\s*(?:,\\s*([A-Za-z_][A-Za-z0-9_]*))?\\s*:\\s*(.+)$");
    private static final Pattern MAPPING_PATTERN = Pattern.compile(
            "@(GetMapping|PostMapping|PutMapping|DeleteMapping|PatchMapping|RequestMapping)\\b\\s*(?:\\(([^)]*)\\))?");
    private static final Pattern CLASS_SELECTOR_PATTERN = Pattern.compile("\\.([A-Za-z_-][A-Za-z0-9_-]*)");

    private final List<RelationshipEntry> relationships = new ArrayList<>();

    // هل القالب الحالي تُرجعه دالة في Controller؟ (يُحدَّث أثناء المرور على
    // القوالب)
    private boolean currentTemplateMapped = false;

    // لا توجد معلومات عن الـ Controller إلا إذا كانت القائمة فارغة والقالب غير
    // مرتبط بأي دالة
    private boolean noControllerInfo(Map<String, List<SymbolEntry>> vars) {
        return vars.isEmpty() && !currentTemplateMapped;
    }

    // مقارنة th:action في النموذج مع نقاط النهاية (@GetMapping/@PostMapping...)
    // المعلنة في الـ Controller
    private void checkFormAction(SymbolTable table, SymbolEntry actionEntry, String attrValue,
            List<String[]> endpoints) {
        String path = attrValue.trim();
        if (path.startsWith("@{") && path.endsWith("}")) {
            path = path.substring(2, path.length() - 1);
        }
        int cut = path.indexOf('(');
        if (cut >= 0 && path.substring(cut).contains("=")) {
            path = path.substring(0, cut);
        }
        cut = path.indexOf('?');
        if (cut >= 0) {
            path = path.substring(0, cut);
        }
        path = path.trim();
        if (path.isEmpty()) {
            return;
        }

        // طريقة الإرسال من سمة method في نفس العنصر (الافتراضي في HTML هو GET)
        String formMethod = "GET";
        for (SymbolEntry e : table.getAllSymbols()) {
            if ("HtmlAttribute".equalsIgnoreCase(e.getKind()) && "method".equalsIgnoreCase(e.getName())
                    && java.util.Objects.equals(e.getFileName(), actionEntry.getFileName())
                    && java.util.Objects.equals(e.getScope(), actionEntry.getScope())) {
                formMethod = removeSurroundingQuotes(e.getDataType()).toUpperCase();
            }
        }

        String status;
        String info;
        if (endpoints.isEmpty()) {
            status = "UNVERIFIED_ENDPOINT";
            info = "No controller endpoints available to verify form action '" + path + "'";
        } else {
            boolean pathFound = false;
            boolean fullMatch = false;
            String declaredMethods = "";
            for (String[] ep : endpoints) {
                if (matchesEndpoint(path, ep[1])) {
                    pathFound = true;
                    declaredMethods += (declaredMethods.isEmpty() ? "" : ", ") + ep[0];
                    String epMethod = ep[0].replace("Mapping", "").toUpperCase();
                    if (epMethod.equals("REQUEST") || epMethod.equals(formMethod)) {
                        fullMatch = true;
                    }
                }
            }
            if (fullMatch) {
                status = "MATCHED";
                info = "Form " + formMethod + " '" + path + "' matches a controller endpoint";
            } else if (pathFound) {
                status = "METHOD_MISMATCH";
                info = "Form submits " + formMethod + " to '" + path + "' but the controller declares only: "
                        + declaredMethods;
            } else {
                status = "MISSING_ENDPOINT";
                info = "No controller endpoint is mapped to form action '" + path + "'";
            }
        }

        relationships.add(new RelationshipEntry(
                actionEntry.getFileName() + " [" + actionEntry.getScope() + "]",
                formMethod + " " + path,
                "FORM_ACTION_TO_ENDPOINT",
                actionEntry.getFileName(),
                actionEntry.getLineNumber(),
                status,
                info));
    }

    private String removeSurroundingQuotes(String value) {
        if (value == null) {
            return "";
        }

        value = value.trim();

        if (value.length() >= 2) {
            char first = value.charAt(0);
            char last = value.charAt(value.length() - 1);

            if ((first == '"' && last == '"') ||
                    (first == '\'' && last == '\'')) {
                return value.substring(1, value.length() - 1).trim();
            }
        }

        return value;
    }

    private boolean matchesEndpoint(String path, String mapping) {
        Matcher variables = Pattern.compile("\\{[^/}]+}").matcher(mapping);
        StringBuilder regex = new StringBuilder();
        int start = 0;
        while (variables.find()) {
            regex.append(Pattern.quote(mapping.substring(start, variables.start()))).append("[^/]+");
            start = variables.end();
        }
        regex.append(Pattern.quote(mapping.substring(start)));
        return path.matches(regex.toString());
    }

    private String classMappingPath(SymbolEntry method, List<SymbolEntry> types) {
        for (SymbolEntry type : types) {
            if ((type.getScope() + "." + type.getName()).equals(method.getScope())) {
                Matcher mapping = MAPPING_PATTERN.matcher(type.getDetail());
                if (mapping.find() && "RequestMapping".equals(mapping.group(1))) {
                    return cleanMappingPath(mapping.group(2));
                }
            }
        }
        return "";
    }

    private String combineMappingPaths(String prefix, String path) {
        if (path.isEmpty()) return prefix.isEmpty() ? "/" : prefix;
        return (prefix + "/" + path).replaceAll("/+", "/");
    }

    private boolean isControllerMethod(SymbolEntry method, List<SymbolEntry> types) {
        return types.stream().anyMatch(type -> (type.getScope() + "." + type.getName()).equals(method.getScope())
                && Pattern.compile("@(?:[\\w$]+\\.)*Controller\\b").matcher(type.getDetail()).find());
    }

    private String canonicalAttribute(String name) {
        return name.startsWith("data-th-") ? "th:" + name.substring(8) : name;
    }

    private boolean inElementScope(SymbolEntry declaration, SymbolEntry use) {
        return java.util.Objects.equals(declaration.getFileName(), use.getFileName())
                && (use.getScope().equals(declaration.getScope())
                    || use.getScope().startsWith(declaration.getScope() + "."));
    }

    private Map<String, String> loopBindings(SymbolTable table, SymbolEntry use) {
        Map<String, String> bindings = new LinkedHashMap<>();
        for (SymbolEntry attr : table.getByKind("ThymeleafAttribute")) {
            if (!"th:each".equals(canonicalAttribute(attr.getName())) || !inElementScope(attr, use)) continue;
            Matcher each = EACH_PATTERN.matcher(removeSurroundingQuotes(attr.getDataType()));
            if (each.matches()) {
                String collection = stripExpressionWrappers(each.group(3));
                String root = collection.matches("[A-Za-z_$][\\w$]*") ? collection : "__unverified_collection__";
                bindings.put(each.group(1), bindings.getOrDefault(root, root));
                if (each.group(2) != null) bindings.put(each.group(2), "__iteration_status__");
            }
        }
        return bindings;
    }

    private String formObject(SymbolTable table, SymbolEntry use) {
        String object = null;
        for (SymbolEntry attr : table.getByKind("ThymeleafAttribute")) {
            if ("th:object".equals(canonicalAttribute(attr.getName())) && inElementScope(attr, use)) {
                String expression = stripExpressionWrappers(removeSurroundingQuotes(attr.getDataType()));
                object = expression.matches("[A-Za-z_$][\\w$]*") ? expression : "__unverified_object__";
            }
        }
        return object;
    }

    private String bindingStatus(String root, Map<String, List<SymbolEntry>> providers, Map<String, String> loops) {
        String source = loops.getOrDefault(root, root);
        if ("__iteration_status__".equals(source)) return "MATCHED";
        if (source.startsWith("__unverified_")) return "UNVERIFIED_MODEL";
        if (providers.containsKey(source)) return providers.get(source).isEmpty() ? "UNVERIFIED_MODEL" : "MATCHED";
        return noControllerInfo(providers) ? "UNVERIFIED_MODEL" : "MISSING_MODEL_ATTR";
    }

    private void addModelFields(String name, String detail, SymbolTable table, Map<String, Set<String>> result) {
        String variable = name;
        String type = "";
        List<? extends org.antlr.v4.runtime.Token> tokens = bodyTokens(detail);
        for (int i = 0; i + 5 < tokens.size(); i++) {
            if ("addAttribute".equals(tokens.get(i).getText())
                    && tokens.get(i + 2).getType() == JavaLexer.STRING_LITERAL
                    && name.equals(removeSurroundingQuotes(tokens.get(i + 2).getText()))) {
                if (tokens.get(i + 4).getType() == JavaLexer.NEW) type = tokens.get(i + 5).getText();
                else if (tokens.get(i + 4).getType() == JavaLexer.IDENTIFIER) variable = tokens.get(i + 4).getText();
                else return;
                break;
            }
        }
        if (type.isEmpty()) {
            Matcher declared = Pattern.compile("\\b([\\w.]+(?:<\\w+>)?)\\s+" + Pattern.quote(variable)
                    + "\\s*(?=[=,;)\\]])").matcher(detail);
            if (!declared.find()) return;
            type = declared.group(1);
        }
        boolean list = type.startsWith("List<");
        if (list) type = type.substring(5, type.length() - 1);
        for (SymbolEntry declaration : table.getAllSymbols()) {
            if (declaration.getKind().startsWith("TypeDeclaration") && declaration.getName().equals(type)) {
                Set<String> fields = new LinkedHashSet<>();
                for (SymbolEntry member : table.getByScope(declaration.getScope() + "." + type)) {
                    if ("Field".equals(member.getKind())) fields.add(member.getName());
                }
                result.put(name + (list ? "[]" : ""), fields);
            }
        }
    }

    private String methodBody(String detail) {
        int body = detail.indexOf(" | Body: ");
        return body < 0 ? "" : detail.substring(body + " | Body: ".length());
    }

    public List<RelationshipEntry> analyze(
            SymbolTable symbolTable,
            Set<String> availableTemplates,
            Map<String, Set<String>> modelFieldsByType) {
        relationships.clear();
        currentTemplateMapped = false;
        if (symbolTable == null) {
            return Collections.emptyList();
        }

        Set<String> normalizedTemplates = new LinkedHashSet<>();
        if (availableTemplates != null) {
            for (String tpl : availableTemplates) {
                if (tpl != null && !tpl.isBlank()) {
                    normalizedTemplates.add(normalizeTemplateName(tpl));
                }
            }
        }

        for (SymbolEntry entry : symbolTable.getAllSymbols()) {
            if ("HtmlDocument".equalsIgnoreCase(entry.getKind())
                    || (entry.getFileName() != null && entry.getFileName().toLowerCase().endsWith(".html"))) {
                normalizedTemplates.add(normalizeTemplateName(entry.getFileName()));
            }
        }

        List<SymbolEntry> methods = symbolTable.getByKind("Method");
        List<SymbolEntry> fields = symbolTable.getByKind("Field");
        List<SymbolEntry> types = new ArrayList<>();
        Set<String> cssClassSelectors = new LinkedHashSet<>();

        for (SymbolEntry entry : symbolTable.getAllSymbols()) {
            String kind = entry.getKind() != null ? entry.getKind() : "";
            if (kind.startsWith("TypeDeclaration")) {
                types.add(entry);
            } else if ("CssRule".equalsIgnoreCase(kind)) {
                extractCssClassSelectors(entry.getName(), cssClassSelectors);
            }
        }

        // المتغيرات التي تمررها كل دالة إلى القالب الذي ترجعه (لكل قالب على حدة)
        Map<String, Map<String, List<SymbolEntry>>> templateModelVars = new LinkedHashMap<>();
        // نقاط النهاية المعلنة في الـ Controller: {HTTP method, path}
        List<String[]> endpoints = new ArrayList<>();
        Map<String, Map<String, Set<String>>> templateFields = new LinkedHashMap<>();

        for (SymbolEntry method : methods) {
            if (!isControllerMethod(method, types)) continue;
            String detail = method.getDetail() != null ? method.getDetail() : "";
            String header = detail.split(" \\| Body: ", 2)[0];
            Matcher mappingMatcher = MAPPING_PATTERN.matcher(header);
            String httpMethod = null;
            String endpointPath = null;

            if (mappingMatcher.find()) {
                String rawPath = mappingMatcher.group(2);
                httpMethod = mappingMatcher.group(1);
                endpointPath = combineMappingPaths(classMappingPath(method, types), cleanMappingPath(rawPath));
                endpoints.add(new String[] { httpMethod, endpointPath });
            }

            List<String> viewNames = extractViewNames(detail);
            List<String> modelNames = extractModelAttributeNames(detail);
            for (String name : extractAnnotatedModelAttributeNames(header)) {
                if (!modelNames.contains(name)) modelNames.add(name);
            }
            // A view can be returned from more than one handler: only guaranteed variables survive.
            for (String view : viewNames) {
                if (view.startsWith("redirect:")) continue;
                String key = normalizeTemplateName(view);
                Map<String, List<SymbolEntry>> methodVars = new LinkedHashMap<>();
                Map<String, Set<String>> methodFields = new LinkedHashMap<>();
                for (String name : modelNames) {
                    methodVars.put(name, new ArrayList<>(List.of(method)));
                    addModelFields(name, detail, symbolTable, methodFields);
                }
                if (!templateModelVars.containsKey(key)) {
                    templateModelVars.put(key, methodVars);
                    templateFields.put(key, methodFields);
                } else {
                    Map<String, List<SymbolEntry>> known = templateModelVars.get(key);
                    known.keySet().retainAll(methodVars.keySet());
                    for (String name : known.keySet()) {
                        known.get(name).add(method);
                    }
                    Map<String, Set<String>> knownFields = templateFields.get(key);
                    knownFields.entrySet().removeIf(e -> !e.getValue().equals(methodFields.get(e.getKey())));
                }
            }

            // No literal return still deserves an explicit UNVERIFIED_VIEW for a mapped method.
            for (String viewName : viewNames.isEmpty() ? java.util.Arrays.asList((String) null) : viewNames) {
                if (endpointPath == null && viewName == null) continue;
                String source = method.getScope() + "." + method.getName() + "()";

                boolean isRedirect = viewName != null
                        && viewName.startsWith("redirect:");

                String target;

                if (isRedirect) {
                    target = viewName.substring("redirect:".length());
                } else if (viewName != null && !viewName.isBlank()) {
                    target = normalizeTemplateName(viewName) + ".html";
                } else {
                    target = endpointPath != null ? endpointPath : "UNKNOWN_VIEW";
                }

                String status;

                if (isRedirect) {
                    status = "DECLARED";
                } else if (viewName == null || viewName.isBlank()) {
                    status = "UNVERIFIED_VIEW";
                } else if (normalizedTemplates.isEmpty() && availableTemplates == null) {
                    status = "UNVERIFIED_VIEW";
                } else if (normalizedTemplates.contains(normalizeTemplateName(viewName))) {
                    status = "MATCHED";
                } else {
                    status = "MISSING_TEMPLATE";
                }

                String info = (httpMethod != null ? "@" + httpMethod : "ControllerMethod")
                        + (endpointPath != null ? " [" + endpointPath + "]" : "")
                        + (viewName != null
                                ? (isRedirect
                                        ? " -> redirects to '" + target + "'"
                                        : " -> returns view '" + viewName + "'")
                                : " (no explicit view name in detail)");

                relationships.add(new RelationshipEntry(
                        source,
                        target,
                        isRedirect ? "CONTROLLER_REDIRECT" : "CONTROLLER_ENDPOINT_TO_TEMPLATE",
                        method.getFileName(),
                        method.getLineNumber(),
                        status,
                        info));
            }

            for (String varName : modelNames) {
                relationships.add(new RelationshipEntry(
                        method.getScope() + "." + method.getName() + "()",
                        "${" + varName + "}",
                        "CONTROLLER_PROVIDES_MODEL_VAR",
                        method.getFileName(),
                        method.getLineNumber(),
                        "DECLARED",
                        "Model attribute '" + varName + "' exposed by controller method"));
            }
        }

        for (SymbolEntry field : fields) {
            String fieldName = field.getName();
            if (isProductRelatedName(fieldName) || isProductRelatedName(field.getDataType())) {
                relationships.add(new RelationshipEntry(
                        field.getScope() + "." + fieldName,
                        field.getDataType(),
                        "PRODUCT_DEPENDENCY_FIELD",
                        field.getFileName(),
                        field.getLineNumber(),
                        "DECLARED",
                        "Field in scope '" + field.getScope() + "' with type '" + field.getDataType() + "'"));
            }
        }

        for (SymbolEntry typeEntry : types) {
            if (isProductModelType(typeEntry.getName())) {
                relationships.add(new RelationshipEntry(
                        typeEntry.getScope() + "." + typeEntry.getName(),
                        "ProductModelType",
                        "PRODUCT_MODEL_TYPE",
                        typeEntry.getFileName(),
                        typeEntry.getLineNumber(),
                        "DECLARED",
                        "Detected product-related type declaration: " + typeEntry.getName()));
            }
        }

        String lastFile = null;
        Map<String, List<SymbolEntry>> scopedVars = Collections.emptyMap();
        Map<String, Set<String>> mergedModelFields = Collections.emptyMap();

        for (SymbolEntry entry : symbolTable.getAllSymbols()) {
            String kind = entry.getKind() != null ? entry.getKind() : "";

            // عند الانتقال إلى ملف جديد: صفّر حالة الملف السابق واختر المتغيرات الخاصة بهذا
            // القالب فقط
            if (!java.util.Objects.equals(lastFile, entry.getFileName())) {
                lastFile = entry.getFileName();
                String key = lastFile == null ? "" : normalizeTemplateName(lastFile);
                // لا نعير متغيرات Controller لقالب لا تربطه به علاقة.
                scopedVars = templateModelVars.getOrDefault(key, Collections.emptyMap());
                currentTemplateMapped = templateModelVars.containsKey(key);
                mergedModelFields = new LinkedHashMap<>(templateFields.getOrDefault(key, Collections.emptyMap()));
                if (modelFieldsByType != null) {
                    for (Map.Entry<String, Set<String>> model : modelFieldsByType.entrySet()) {
                        mergedModelFields.put(model.getKey(), model.getValue());
                        mergedModelFields.put(model.getKey() + "[]", model.getValue());
                    }
                }
            }

            // Derive bindings from the current element and its ancestors, never from preceding siblings.
            Map<String, String> loopItemToCollection = loopBindings(symbolTable, entry);
            String activeFormObject = formObject(symbolTable, entry);

            if ("ThymeleafAttribute".equalsIgnoreCase(kind)) {
                String attrName = canonicalAttribute(entry.getName());
                String attrValue = entry.getDataType() != null ? entry.getDataType() : "";
                attrValue = removeSurroundingQuotes(attrValue);
                if ("th:action".equalsIgnoreCase(attrName)) {
                    checkFormAction(symbolTable, entry, attrValue, endpoints);
                } else if ("th:each".equalsIgnoreCase(attrName)) {
                    Matcher eachMatcher = EACH_PATTERN.matcher(attrValue);
                    if (eachMatcher.find()) {
                        String itemVar = eachMatcher.group(1).trim();
                        String rawCollectionExpr = eachMatcher.group(3).trim();
                        String collectionRoot = extractRootIdentifier(stripExpressionWrappers(rawCollectionExpr));

                        if (collectionRoot != null && !collectionRoot.isBlank()) {
                            String status = stripExpressionWrappers(rawCollectionExpr).matches("[A-Za-z_$][\\w$]*")
                                    ? bindingStatus(collectionRoot, scopedVars, loopItemToCollection) : "UNVERIFIED_MODEL";

                            relationships.add(new RelationshipEntry(
                                    entry.getFileName() + " [" + entry.getScope() + "]",
                                    itemVar + " : ${" + collectionRoot + "}",
                                    "THYMELEAF_ITERATION_BINDING",
                                    entry.getFileName(),
                                    entry.getLineNumber(),
                                    status,
                                    "Loop variable '" + itemVar + "' iterates over '" + collectionRoot
                                            + "' via th:each=\"" + attrValue + "\""));
                        }
                    }
                } else if ("th:object".equalsIgnoreCase(attrName)) {
                    String objRoot = extractRootIdentifier(stripExpressionWrappers(attrValue));
                    if (objRoot != null && !objRoot.isBlank()) {
                        boolean simpleObject = stripExpressionWrappers(attrValue).matches("[A-Za-z_$][\\w$]*");
                        activeFormObject = simpleObject ? objRoot : "__unverified_object__";
                        String status = simpleObject ? bindingStatus(objRoot, scopedVars, loopItemToCollection)
                                : "UNVERIFIED_MODEL";

                        relationships.add(new RelationshipEntry(
                                entry.getFileName() + " [" + entry.getScope() + "]",
                                "th:object=" + attrValue,
                                "THYMELEAF_OBJECT_BINDING",
                                entry.getFileName(),
                                entry.getLineNumber(),
                                status,
                                "Form backing object '" + objRoot + "'"));
                    }
                } else if ("th:field".equalsIgnoreCase(attrName)) {
                    String fieldExpr = stripExpressionWrappers(attrValue);
                    String fieldName = extractRootIdentifier(fieldExpr);
                    if (fieldName != null && !fieldName.isBlank()) {
                        String owner = activeFormObject != null ? activeFormObject : "UNKNOWN_OBJECT";
                        String modelSource = loopItemToCollection.getOrDefault(owner, owner);
                        Set<String> allowedFields = findProductFields(mergedModelFields,
                                modelSource + (loopItemToCollection.containsKey(owner) ? "[]" : ""), modelSource);
                        String status;
                        String info;
                        if (allowedFields != null && fieldExpr.matches("[A-Za-z_$][\\w$]*")) {
                            boolean exists = allowedFields.contains(fieldName);
                            status = exists ? "MATCHED" : "MISSING_PRODUCT_FIELD";
                            info = exists
                                    ? "Bound field '" + fieldName + "' exists on '" + owner + "'"
                                    : "Bound field '" + fieldName + "' not found in fields of '" + owner + "' "
                                            + allowedFields;
                        } else {
                            status = "UNVERIFIED_MODEL";
                            info = "Bound field '" + fieldName + "' via th:field=\"" + attrValue + "\"";
                        }

                        relationships.add(new RelationshipEntry(
                                entry.getFileName() + " [" + entry.getScope() + "]",
                                owner + "." + fieldName,
                                "PRODUCT_FIELD_BINDING",
                                entry.getFileName(),
                                entry.getLineNumber(),
                                status,
                                info));
                    }
                }

                inspectExpressionsInText(
                        attrName + "=\"" + attrValue + "\"",
                        attrValue,
                        entry,
                        scopedVars,
                        loopItemToCollection,
                        mergedModelFields,
                        activeFormObject);
            } else if ("HtmlText".equalsIgnoreCase(kind) || "HtmlAttribute".equalsIgnoreCase(kind)) {
                String textContent = "HtmlText".equalsIgnoreCase(kind) ? entry.getName() : entry.getDataType();
                if (textContent != null && (textContent.contains("${") || textContent.contains("*{"))) {
                    inspectExpressionsInText(
                            entry.getName(),
                            textContent,
                            entry,
                            scopedVars,
                            loopItemToCollection,
                            mergedModelFields,
                            activeFormObject);
                }

                if ("HtmlAttribute".equalsIgnoreCase(kind) && "class".equalsIgnoreCase(entry.getName())
                        && !cssClassSelectors.isEmpty()) {
                    String classAttrVal = removeSurroundingQuotes(entry.getDataType());
                    for (String cls : classAttrVal.trim().split("\\s+")) {
                        if (cls.isBlank()) {
                            continue;
                        }
                        boolean hasRule = cssClassSelectors.contains(cls);
                        relationships.add(new RelationshipEntry(
                                entry.getFileName() + " [" + entry.getScope() + "]",
                                "." + cls,
                                "TEMPLATE_TO_CSS_CLASS",
                                entry.getFileName(),
                                entry.getLineNumber(),
                                hasRule ? "MATCHED" : "MISSING_CSS_RULE",
                                hasRule
                                        ? "CSS class '." + cls + "' matches a declared CSS rule"
                                        : "HTML class '" + cls + "' has no matching CSS rule in stylesheet symbols"));
                    }
                }
            }
        }

        return Collections.unmodifiableList(relationships);
    }

    public List<RelationshipEntry> analyze(
            SymbolTable symbolTable,
            Set<String> availableTemplates) {

        return analyze(symbolTable, availableTemplates, null);
    }

    private void extractCssClassSelectors(String raw, Set<String> outClasses) {
        if (raw == null || raw.isBlank()) {
            return;
        }
        Matcher m = CLASS_SELECTOR_PATTERN.matcher(raw);
        while (m.find()) {
            outClasses.add(m.group(1));
        }
    }

    private void inspectExpressionsInText(
            String contextLabel,
            String text,
            SymbolEntry symbol,
            Map<String, List<SymbolEntry>> providedModelVars,
            Map<String, String> loopItemToCollection,
            Map<String, Set<String>> modelFieldsByType,
            String activeFormObject) {
        if (text == null || text.isBlank()) {
            return;
        }

        Matcher exprMatcher = EXPRESSION_PATTERN.matcher(text);
        while (exprMatcher.find()) {
            boolean isSelectionExpr = exprMatcher.group(2) != null;
            String rawExpr = exprMatcher.group(1) != null ? exprMatcher.group(1) : exprMatcher.group(2);
            if (rawExpr == null || rawExpr.isBlank()) {
                continue;
            }

            String cleanExpr = rawExpr.trim();
            if (cleanExpr.matches("true|false|null|[+-]?[0-9]+(?:\\.[0-9]+)?|'[^']*'|\"[^\"]*\"")) {
                relationships.add(new RelationshipEntry(contextLabel, cleanExpr, "LITERAL_EXPRESSION",
                        symbol.getFileName(), symbol.getLineNumber(), "DECLARED", "Literal value"));
                continue;
            }
            if (isSelectionExpr && activeFormObject == null) {
                relationships.add(new RelationshipEntry(contextLabel, cleanExpr, "SELECTION_EXPRESSION",
                        symbol.getFileName(), symbol.getLineNumber(), "MISSING_SELECTION_OBJECT",
                        "Selection expression requires an enclosing th:object"));
                continue;
            }
            if (!cleanExpr.matches("[A-Za-z_$][\\w$]*(?:\\.[A-Za-z_$][\\w$]*)*")) {
                relationships.add(new RelationshipEntry(contextLabel, cleanExpr, "TEMPLATE_EXPRESSION",
                        symbol.getFileName(), symbol.getLineNumber(), "UNVERIFIED_EXPRESSION",
                        "Compound expressions are outside the supported simple-property checks"));
                continue;
            }
            String[] parts = cleanExpr.split("\\.");
            if (parts.length == 0 || parts[0].isBlank()) {
                continue;
            }

            if (isSelectionExpr && activeFormObject != null && !activeFormObject.isBlank()) {
                String propName = parts[0].trim();
                String modelSource = loopItemToCollection.getOrDefault(activeFormObject, activeFormObject);
                Set<String> allowedFields = findProductFields(modelFieldsByType,
                        modelSource + (loopItemToCollection.containsKey(activeFormObject) ? "[]" : ""), modelSource);
                String fieldStatus = "UNVERIFIED_MODEL";
                String fieldInfo = "Selection property '*{" + cleanExpr + "}' on active object '" + activeFormObject
                        + "'";
                if (allowedFields != null && parts.length == 1) {
                    boolean exists = allowedFields.contains(propName);
                    fieldStatus = exists ? "MATCHED" : "MISSING_PRODUCT_FIELD";
                    fieldInfo = exists
                            ? "Property '" + propName + "' exists on '" + activeFormObject + "'"
                            : "Property '" + propName + "' was NOT found in declared fields of '" + activeFormObject
                                    + "' " + allowedFields;
                }

                relationships.add(new RelationshipEntry(
                        activeFormObject + "." + propName,
                        "ProductField:" + propName,
                        "PRODUCT_FIELD_ACCESS",
                        symbol.getFileName(),
                        symbol.getLineNumber(),
                        fieldStatus,
                        fieldInfo));
                continue;
            }

            String rootVar = parts[0].trim();
            String mappedSource = loopItemToCollection.getOrDefault(rootVar, rootVar);

            String status = bindingStatus(rootVar, providedModelVars, loopItemToCollection);

            String relationType = isProductRelatedName(mappedSource) || isProductRelatedName(rootVar)
                    ? "PRODUCT_VAR_BINDING"
                    : "TEMPLATE_VAR_BINDING";

            String detail = "Expression '${" + cleanExpr + "}' in " + contextLabel
                    + (loopItemToCollection.containsKey(rootVar)
                            ? " (item '" + rootVar + "' from collection '" + mappedSource + "')"
                            : "");

            relationships.add(new RelationshipEntry(
                    symbol.getFileName() + " [" + symbol.getScope() + "]",
                    "${" + cleanExpr + "}",
                    relationType,
                    symbol.getFileName(),
                    symbol.getLineNumber(),
                    status,
                    detail));

            if (parts.length >= 2 && !"__iteration_status__".equals(mappedSource)) {
                String fieldName = parts[1].trim();
                Set<String> allowedProductFields = findProductFields(modelFieldsByType,
                        mappedSource + (loopItemToCollection.containsKey(rootVar) ? "[]" : ""), mappedSource);
                if (allowedProductFields != null && parts.length == 2 && "MATCHED".equals(status)) {
                    boolean fieldExists = allowedProductFields.contains(fieldName);
                    relationships.add(new RelationshipEntry(
                            "${" + rootVar + "." + fieldName + "}",
                            "ProductField:" + fieldName,
                            "PRODUCT_FIELD_ACCESS",
                            symbol.getFileName(),
                            symbol.getLineNumber(),
                            fieldExists ? "MATCHED" : "MISSING_PRODUCT_FIELD",
                            fieldExists
                                    ? "Property '" + fieldName + "' exists on product model"
                                    : "Property '" + fieldName + "' was NOT found in declared product fields "
                                            + allowedProductFields));
                } else {
                    relationships.add(new RelationshipEntry(
                            "${" + cleanExpr + "}", "Field:" + fieldName, "PRODUCT_FIELD_ACCESS",
                            symbol.getFileName(), symbol.getLineNumber(), "UNVERIFIED_MODEL",
                            "Insufficient type information for '" + mappedSource + "'"));
                }
            }
        }
    }

    private Set<String> findProductFields(Map<String, Set<String>> modelFieldsByType, String mappedSource,
            String rootVar) {
        if (modelFieldsByType == null || modelFieldsByType.isEmpty()) {
            return null;
        }
        if (modelFieldsByType.containsKey(mappedSource)) {
            return modelFieldsByType.get(mappedSource);
        }
        return null;
    }

    private List<String> extractModelAttributeNames(String detail) {
        List<String> names = new ArrayList<>();

        if (detail == null || detail.isBlank()) {
            return names;
        }

        List<? extends org.antlr.v4.runtime.Token> tokens = bodyTokens(detail);
        for (int i = 0; i + 2 < tokens.size(); i++) {
            if ("addAttribute".equals(tokens.get(i).getText())
                    && tokens.get(i + 1).getType() == JavaLexer.LPAREN
                    && tokens.get(i + 2).getType() == JavaLexer.STRING_LITERAL) {
                String cleaned = removeSurroundingQuotes(tokens.get(i + 2).getText());
                if (!cleaned.isBlank() && !names.contains(cleaned)) names.add(cleaned);
            }
        }

        return names;
    }

    private List<String> extractAnnotatedModelAttributeNames(String detail) {
        List<String> names = new ArrayList<>();

        if (detail == null || detail.isBlank()) {
            return names;
        }

        Pattern pattern = Pattern.compile(
                "@ModelAttribute\\s*\\(\\s*\"([^\"]+)\"",
                Pattern.CASE_INSENSITIVE);

        Matcher matcher = pattern.matcher(detail);

        while (matcher.find()) {
            String name = matcher.group(1).trim();

            if (!name.isBlank() && !names.contains(name)) {
                names.add(name);
            }
        }

        return names;
    }

    private List<? extends org.antlr.v4.runtime.Token> bodyTokens(String detail) {
        return javaTokens(methodBody(detail));
    }

    private List<? extends org.antlr.v4.runtime.Token> javaTokens(String source) {
        JavaLexer lexer = new JavaLexer(org.antlr.v4.runtime.CharStreams.fromString(source));
        lexer.removeErrorListeners();
        return lexer.getAllTokens();
    }

    private List<String> extractViewNames(String detail) {
        Set<String> names = new LinkedHashSet<>();
        List<? extends org.antlr.v4.runtime.Token> tokens = bodyTokens(detail);
        for (int i = 0; i + 2 < tokens.size(); i++) {
            if (tokens.get(i).getType() == JavaLexer.RETURN
                    && tokens.get(i + 1).getType() == JavaLexer.STRING_LITERAL
                    && tokens.get(i + 2).getType() == JavaLexer.SEMICOLON) {
                names.add(removeSurroundingQuotes(tokens.get(i + 1).getText()));
            }
        }
        return new ArrayList<>(names);
    }

    private String cleanMappingPath(String rawPath) {
        if (rawPath == null || rawPath.isBlank()) {
            return "";
        }
        Matcher path = Pattern.compile("(?:^|,)\\s*(?:(?:value|path)\\s*=\\s*)?\"([^\"]*)\"").matcher(rawPath);
        if (!path.find()) return "";
        String cleaned = path.group(1);
        if (cleaned.isEmpty()) return "";
        return cleaned.startsWith("/") ? cleaned : "/" + cleaned;
    }

    private String normalizeTemplateName(String templateName) {
        String norm = templateName.trim().replace("\\", "/");
        if (norm.startsWith("templates/")) {
            norm = norm.substring("templates/".length());
        }
        if (norm.toLowerCase().endsWith(".html")) {
            norm = norm.substring(0, norm.length() - 5);
        }
        return norm;
    }

    private String stripExpressionWrappers(String expr) {
        String trimmed = expr.trim();
        if ((trimmed.startsWith("${") && trimmed.endsWith("}"))
                || (trimmed.startsWith("*{") && trimmed.endsWith("}"))) {
            return trimmed.substring(2, trimmed.length() - 1).trim();
        }
        return trimmed;
    }

    private String extractRootIdentifier(String expr) {
        if (expr == null || expr.isBlank()) {
            return null;
        }
        String withoutOps = expr.split("[?+\\-*/(]")[0].trim();
        String[] parts = withoutOps.split("\\.");
        return parts.length > 0 ? parts[0].trim() : null;
    }

    private boolean isProductRelatedName(String value) {
        if (value == null) {
            return false;
        }
        String lower = value.toLowerCase();
        return lower.contains("product") || lower.equals("prod") || lower.equals("item") || lower.contains("catalog");
    }

    private boolean isProductModelType(String value) {
        if (value == null) {
            return false;
        }

        String lower = value.toLowerCase();

        return lower.equals("product")
                || lower.equals("prod")
                || lower.equals("item");
    }

    public List<RelationshipEntry> getRelationships() {
        return Collections.unmodifiableList(relationships);
    }

    public List<RelationshipEntry> getByStatus(String status) {
        List<RelationshipEntry> result = new ArrayList<>();
        if (status == null) {
            return result;
        }
        for (RelationshipEntry entry : relationships) {
            if (status.equalsIgnoreCase(entry.getStatus())) {
                result.add(entry);
            }
        }
        return result;
    }

    public List<RelationshipEntry> getByType(String relationType) {
        List<RelationshipEntry> result = new ArrayList<>();
        if (relationType == null) {
            return result;
        }
        for (RelationshipEntry entry : relationships) {
            if (relationType.equalsIgnoreCase(entry.getRelationType())) {
                result.add(entry);
            }
        }
        return result;
    }

    public void printRelationships() {
        System.out.println(
                "================= RELATIONSHIP ANALYSIS (" + relationships.size() + " links) =================");
        if (relationships.isEmpty()) {
            System.out.println("(No relationships found)");
        } else {
            for (int i = 0; i < relationships.size(); i++) {
                System.out.println((i + 1) + ". " + relationships.get(i));
            }
        }
        System.out.println("====================================================================================");
    }
}
