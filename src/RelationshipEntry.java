public class RelationshipEntry {
    private final String source;
    private final String target;
    private final String relationType;
    private final String fileName;
    private final int lineNumber;
    private final String status;
    private final String detail;

    public RelationshipEntry(String source, String target, String relationType,
                             String fileName, int lineNumber, String status, String detail) {
        this.source = (source != null && !source.isBlank()) ? source : "UNKNOWN";
        this.target = (target != null && !target.isBlank()) ? target : "UNKNOWN";
        this.relationType = (relationType != null && !relationType.isBlank()) ? relationType : "GENERAL";
        this.fileName = (fileName != null && !fileName.isBlank()) ? fileName : "UNKNOWN";
        this.lineNumber = lineNumber;
        this.status = (status != null && !status.isBlank()) ? status : "INFO";
        this.detail = detail != null ? detail : "";
    }

    public String getSource() {
        return source;
    }

    public String getTarget() {
        return target;
    }

    public String getRelationType() {
        return relationType;
    }

    public String getFileName() {
        return fileName;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public String getStatus() {
        return status;
    }

    public String getDetail() {
        return detail;
    }

    @Override
    public String toString() {
        return "[" + status + "] " + relationType
                + " | Source: " + source
                + " -> Target: " + target
                + " | File: " + fileName
                + " | Line: " + lineNumber
                + (detail.isBlank() ? "" : " | Info: " + detail);
    }
}