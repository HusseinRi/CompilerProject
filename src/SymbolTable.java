import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SymbolTable {
    private final List<SymbolEntry> entries = new ArrayList<>();

    // ================= الإضافة (Insert / Add) =================

    public boolean addSymbol(String name, String kind, String scope, int lineNumber, String detail) {
        return addSymbol(name, kind, "", scope, "UNKNOWN", lineNumber, detail, false);
    }

    public boolean addSymbol(String name, String kind, String dataType, String scope,
                             String fileName, int lineNumber, String detail) {
        return addSymbol(name, kind, dataType, scope, fileName, lineNumber, detail, false);
    }

    public boolean addSymbol(String name, String kind, String dataType, String scope,
                             String fileName, int lineNumber, String detail, boolean allowDuplicateInScope) {
        if (name == null || name.isBlank() || kind == null || kind.isBlank()) {
            return false;
        }
        String normalizedScope = (scope != null && !scope.isBlank()) ? scope : "GLOBAL";

        if (!allowDuplicateInScope && existsInScope(name, normalizedScope)) {
            return false;
        }

        entries.add(new SymbolEntry(name, kind, dataType, normalizedScope, fileName, lineNumber, detail));
        return true;
    }

    // ================= البحث (Lookup) =================

    public SymbolEntry lookup(String name) {
        if (name == null) return null;
        for (SymbolEntry entry : entries) {
            if (name.equals(entry.getName())) {
                return entry;
            }
        }
        return null;
    }

    public SymbolEntry lookupInScope(String name, String scope) {
        if (name == null || scope == null) return null;
        for (SymbolEntry entry : entries) {
            if (name.equals(entry.getName()) && scope.equals(entry.getScope())) {
                return entry;
            }
        }
        return null;
    }

    public List<SymbolEntry> lookupAll(String name) {
        List<SymbolEntry> result = new ArrayList<>();
        if (name == null) return result;
        for (SymbolEntry entry : entries) {
            if (name.equals(entry.getName())) {
                result.add(entry);
            }
        }
        return result;
    }

    // ================= التعديل (Update) =================

    public boolean updateDetail(String name, String scope, String newDetail) {
        SymbolEntry entry = lookupInScope(name, scope);
        if (entry == null) {
            entry = lookup(name);
        }
        if (entry == null) {
            return false;
        }
        entry.setDetail(newDetail);
        return true;
    }

    public boolean updateEntry(String name, String scope, String newDataType, String newDetail) {
        SymbolEntry entry = lookupInScope(name, scope);
        if (entry == null) {
            return false;
        }
        entry.setDataType(newDataType);
        entry.setDetail(newDetail);
        return true;
    }

    // ================= الحذف (Delete / Remove) =================

    public boolean removeSymbol(String name, String scope) {
        if (name == null || scope == null) return false;
        return entries.removeIf(e -> name.equals(e.getName()) && scope.equals(e.getScope()));
    }

    public void clear() {
        entries.clear();
    }

    // ================= الاستعلام (Query / Inspection) =================

    public boolean exists(String name) {
        return lookup(name) != null;
    }

    public boolean existsInScope(String name, String scope) {
        return lookupInScope(name, scope) != null;
    }

    public List<SymbolEntry> getByKind(String kind) {
        List<SymbolEntry> result = new ArrayList<>();
        if (kind == null) return result;
        for (SymbolEntry entry : entries) {
            if (kind.equalsIgnoreCase(entry.getKind())) {
                result.add(entry);
            }
        }
        return result;
    }

    public List<SymbolEntry> getByScope(String scope) {
        List<SymbolEntry> result = new ArrayList<>();
        if (scope == null) return result;
        for (SymbolEntry entry : entries) {
            if (scope.equals(entry.getScope())) {
                result.add(entry);
            }
        }
        return result;
    }

    public List<SymbolEntry> getByFile(String fileName) {
        List<SymbolEntry> result = new ArrayList<>();
        if (fileName == null) return result;
        for (SymbolEntry entry : entries) {
            if (fileName.equals(entry.getFileName())) {
                result.add(entry);
            }
        }
        return result;
    }

    public List<SymbolEntry> getAllSymbols() {
        return Collections.unmodifiableList(entries);
    }

    public int size() {
        return entries.size();
    }

    // ================= الطباعة (Display) =================

    public void printTable() {
        System.out.println("==================== SYMBOL TABLE (" + entries.size() + " entries) ====================");
        if (entries.isEmpty()) {
            System.out.println("(Empty Symbol Table)");
        } else {
            for (int i = 0; i < entries.size(); i++) {
                System.out.println((i + 1) + ". " + entries.get(i));
            }
        }
        System.out.println("=========================================================================");
    }
}