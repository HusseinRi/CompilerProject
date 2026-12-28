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
            .compile("^\\s*([A-Za-z_][A-Za-z0-9_]*)\\s*(?:,\\s*[A-Za-z_][A-Za-z0-9_]*)?\\s*:\\s*(.+)$");
    private static final Pattern MAPPING_PATTERN = Pattern.compile(
            "@(GetMapping|PostMapping|PutMapping|DeleteMapping|PatchMapping|RequestMapping)\\s*(?:\\(\\s*([^)]*)\\))?");
    private static final Pattern VIEW_NAME_PATTERN = Pattern.compile("return\\s*\"([^\"]+)\"");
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
        if (cut >= 0) {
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
                String regex = ep[1].replaceAll("\\{[^/}]+}", "[^/]+");
                if (path.matches(regex)) {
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

        Map<String, Set<String>> mergedModelFields = buildMergedModelFields(symbolTable, modelFieldsByType);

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
                extractCssClassSelectors(entry.getDataType(), cssClassSelectors);
                extractCssClassSelectors(entry.getDetail(), cssClassSelectors);
            }
        }

        Map<String, List<SymbolEntry>> providedModelVars = new LinkedHashMap<>();
        // المتغيرات التي تمررها كل دالة إلى القالب الذي ترجعه (لكل قالب على حدة)
        Map<String, Map<String, List<SymbolEntry>>> templateModelVars = new LinkedHashMap<>();
        // نقاط النهاية المعلنة في الـ Controller: {HTTP method, path}
        List<String[]> endpoints = new ArrayList<>();

        for (SymbolEntry method : methods) {
            String detail = method.getDetail() != null ? method.getDetail() : "";
            Matcher mappingMatcher = MAPPING_PATTERN.matcher(detail);
            String httpMethod = null;
            String endpointPath = null;

            if (mappingMatcher.find()) {
                httpMethod = mappingMatcher.group(1);
                String rawPath = mappingMatcher.group(2);
                endpointPath = cleanMappingPath(rawPath);
                endpoints.add(new String[] { httpMethod, endpointPath });
            }

            String viewName = extractViewName(detail);

            if (endpointPath != null || viewName != null) {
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
                } else if (normalizedTemplates.isEmpty()) {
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

            if (viewName != null && !viewName.isBlank() && !viewName.startsWith("redirect:")) {
                // سجّل أن هذا القالب تُرجعه دالة ما، حتى لو لم تمرر أي متغير
                templateModelVars.computeIfAbsent(normalizeTemplateName(viewName), k -> new LinkedHashMap<>());
            }

            for (String varName : extractModelAttributeNames(detail)) {
                providedModelVars.computeIfAbsent(varName, ignored -> new ArrayList<>()).add(method);
                if (viewName != null && !viewName.isBlank() && !viewName.startsWith("redirect:")) {
                    templateModelVars.get(normalizeTemplateName(viewName))
                            .computeIfAbsent(varName, ignored -> new ArrayList<>()).add(method);
                }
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

        Map<String, String> loopItemToCollection = new LinkedHashMap<>();
        String activeFormObject = null;
        String lastFile = null;
        Map<String, List<SymbolEntry>> scopedVars = providedModelVars;

        for (SymbolEntry entry : symbolTable.getAllSymbols()) {
            String kind = entry.getKind() != null ? entry.getKind() : "";

            // عند الانتقال إلى ملف جديد: صفّر حالة الملف السابق واختر المتغيرات الخاصة بهذا
            // القالب فقط
            if (!java.util.Objects.equals(lastFile, entry.getFileName())) {
                lastFile = entry.getFileName();
                loopItemToCollection.clear();
                activeFormObject = null;
                String key = lastFile == null ? "" : normalizeTemplateName(lastFile);
                // قالب تُرجعه دالة في Controller => نستخدم متغيراته فقط. غير ذلك => السلوك
                // القديم (كل المتغيرات)
                scopedVars = templateModelVars.containsKey(key) ? templateModelVars.get(key) : providedModelVars;
                currentTemplateMapped = templateModelVars.containsKey(key);
            }

            if ("ThymeleafAttribute".equalsIgnoreCase(kind)) {
                String attrName = entry.getName();
                String attrValue = entry.getDataType() != null ? entry.getDataType() : "";
                attrValue = removeSurroundingQuotes(attrValue);
                if ("th:action".equalsIgnoreCase(attrName)) {
                    checkFormAction(symbolTable, entry, attrValue, endpoints);
                } else if ("th:each".equalsIgnoreCase(attrName)) {
                    Matcher eachMatcher = EACH_PATTERN.matcher(attrValue);
                    if (eachMatcher.find()) {
                        String itemVar = eachMatcher.group(1).trim();
                        String rawCollectionExpr = eachMatcher.group(2).trim();
                        String collectionRoot = extractRootIdentifier(stripExpressionWrappers(rawCollectionExpr));

                        if (collectionRoot != null && !collectionRoot.isBlank()) {
                            loopItemToCollection.put(itemVar, collectionRoot);
                            boolean provided = scopedVars.containsKey(collectionRoot);
                            String status = noControllerInfo(scopedVars)
                                    ? "UNVERIFIED_MODEL"
                                    : (provided ? "MATCHED" : "MISSING_MODEL_ATTR");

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
                        activeFormObject = objRoot;
                        boolean provided = scopedVars.containsKey(objRoot);
                        String status = noControllerInfo(scopedVars)
                                ? "UNVERIFIED_MODEL"
                                : (provided ? "MATCHED" : "MISSING_MODEL_ATTR");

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
                        String owner = activeFormObject != null ? activeFormObject : "product";
                        Set<String> allowedFields = findProductFields(mergedModelFields, owner, fieldName);
                        String status;
                        String info;
                        if (allowedFields != null) {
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
                    String classAttrVal = entry.getDataType() != null ? entry.getDataType() : "";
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

    private Map<String, Set<String>> buildMergedModelFields(
            SymbolTable symbolTable,
            Map<String, Set<String>> providedMap) {
        Map<String, Set<String>> merged = new LinkedHashMap<>();
        if (providedMap != null) {
            for (Map.Entry<String, Set<String>> e : providedMap.entrySet()) {
                if (e.getValue() != null) {
                    merged.put(e.getKey(), new LinkedHashSet<>(e.getValue()));
                }
            }
        }

        Map<String, Set<String>> fieldsByClassScope = new LinkedHashMap<>();
        for (SymbolEntry entry : symbolTable.getAllSymbols()) {
            if ("Field".equalsIgnoreCase(entry.getKind())) {
                String scope = entry.getScope() != null ? entry.getScope() : "";
                String simpleClassName = scope.contains(".")
                        ? scope.substring(scope.lastIndexOf('.') + 1)
                        : scope;
                if (isProductRelatedName(simpleClassName) || isProductRelatedName(scope)) {
                    fieldsByClassScope.computeIfAbsent(simpleClassName, ignored -> new LinkedHashSet<>())
                            .add(entry.getName());
                }
            }
        }

        for (Map.Entry<String, Set<String>> clsEntry : fieldsByClassScope.entrySet()) {
            String clsName = clsEntry.getKey();
            Set<String> clsFields = clsEntry.getValue();
            String lowerSingular = clsName.toLowerCase();
            String lowerPlural = lowerSingular.endsWith("s") ? lowerSingular : lowerSingular + "s";

            merged.computeIfAbsent(clsName, ignored -> new LinkedHashSet<>()).addAll(clsFields);
            merged.computeIfAbsent(lowerSingular, ignored -> new LinkedHashSet<>()).addAll(clsFields);
            merged.computeIfAbsent(lowerPlural, ignored -> new LinkedHashSet<>()).addAll(clsFields);
            merged.computeIfAbsent("prod", ignored -> new LinkedHashSet<>()).addAll(clsFields);
        }

        return merged;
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
            String pathOnly = cleanExpr.split("[?+\\-*/(]")[0].trim();
            String[] parts = pathOnly.split("\\.");
            if (parts.length == 0 || parts[0].isBlank()) {
                continue;
            }

            if (isSelectionExpr && activeFormObject != null && !activeFormObject.isBlank()) {
                String propName = parts[0].trim();
                Set<String> allowedFields = findProductFields(modelFieldsByType, activeFormObject, propName);
                String fieldStatus = "UNVERIFIED_MODEL";
                String fieldInfo = "Selection property '*{" + cleanExpr + "}' on active object '" + activeFormObject
                        + "'";
                if (allowedFields != null) {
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

            boolean isKnownFromController = providedModelVars.containsKey(rootVar)
                    || providedModelVars.containsKey(mappedSource)
                    || loopItemToCollection.containsKey(rootVar);

            String status;
            if (isKnownFromController) {
                status = "MATCHED";
            } else if (noControllerInfo(providedModelVars)) {
                status = "UNVERIFIED_MODEL";
            } else {
                status = "MISSING_MODEL_ATTR";
            }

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

            if (parts.length >= 2 && modelFieldsByType != null && !modelFieldsByType.isEmpty()) {
                String fieldName = parts[1].trim();
                Set<String> allowedProductFields = findProductFields(modelFieldsByType, mappedSource, rootVar);
                if (allowedProductFields != null) {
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
        if (modelFieldsByType.containsKey(rootVar)) {
            return modelFieldsByType.get(rootVar);
        }
        for (Map.Entry<String, Set<String>> entry : modelFieldsByType.entrySet()) {
            if (isProductRelatedName(entry.getKey())
                    && (isProductRelatedName(mappedSource) || isProductRelatedName(rootVar))) {
                return entry.getValue();
            }
        }
        return null;
    }

    private List<String> extractModelAttributeNames(String detail) {
        List<String> names = new ArrayList<>();

        if (detail == null || detail.isBlank()) {
            return names;
        }

        Pattern listPattern = Pattern.compile(
                "ModelAttrs?:\\s*\\[([^]]+)]",
                Pattern.CASE_INSENSITIVE);

        Matcher listMatcher = listPattern.matcher(detail);

        while (listMatcher.find()) {
            for (String item : listMatcher.group(1).split(",")) {
                String cleaned = item.trim().replace("\"", "");

                if (!cleaned.isBlank() && !names.contains(cleaned)) {
                    names.add(cleaned);
                }
            }
        }

        Pattern addAttrPattern = Pattern.compile(
                "addAttribute\\s*\\(\\s*\"([^\"]+)\"",
                Pattern.CASE_INSENSITIVE);

        Matcher addAttrMatcher = addAttrPattern.matcher(detail);

        while (addAttrMatcher.find()) {
            String cleaned = addAttrMatcher.group(1).trim();

            if (!cleaned.isBlank() && !names.contains(cleaned)) {
                names.add(cleaned);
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

    private String extractViewName(String detail) {
        if (detail == null || detail.isBlank()) {
            return null;
        }
        Matcher matcher = VIEW_NAME_PATTERN.matcher(detail);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return null;
    }

    private String cleanMappingPath(String rawPath) {
        if (rawPath == null || rawPath.isBlank()) {
            return "/";
        }
        String cleaned = rawPath.trim();
        if (cleaned.startsWith("value") || cleaned.startsWith("path")) {
            int eqIdx = cleaned.indexOf('=');
            if (eqIdx >= 0) {
                cleaned = cleaned.substring(eqIdx + 1).trim();
            }
        }
        cleaned = cleaned.replace("\"", "").trim();
        if (cleaned.startsWith("{") && cleaned.endsWith("}")) {
            cleaned = cleaned.substring(1, cleaned.length() - 1).trim();
        }
        if (cleaned.isBlank()) {
            return "/";
        }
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