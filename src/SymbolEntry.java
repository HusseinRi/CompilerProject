public class SymbolEntry {
    private final String name;
    private final String kind;
    private String dataType;
    private final String scope;
    private final String fileName;
    private final int lineNumber;
    private String detail;

    public SymbolEntry(String name, String kind, String dataType, String scope,
                       String fileName, int lineNumber, String detail) {
        this.name = name;
        this.kind = kind;
        this.dataType = dataType != null ? dataType : "";
        this.scope = (scope != null && !scope.isBlank()) ? scope : "GLOBAL";
        this.fileName = (fileName != null && !fileName.isBlank()) ? fileName : "UNKNOWN";
        this.lineNumber = lineNumber;
        this.detail = detail != null ? detail : "";
    }

    public String getName() {
        return name;
    }

    public String getKind() {
        return kind;
    }

    public String getDataType() {
        return dataType;
    }

    public void setDataType(String dataType) {
        this.dataType = dataType != null ? dataType : "";
    }

    public String getScope() {
        return scope;
    }

    public String getFileName() {
        return fileName;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail != null ? detail : "";
    }

    @Override
    public String toString() {
        String typePart = dataType.isBlank() ? "" : " | Type: " + dataType;
        return "Name: " + name
                + " | Kind: " + kind
                + typePart
                + " | Scope: " + scope
                + " | File: " + fileName
                + " | Line: " + lineNumber
                + " | Info: " + detail;
    }
}