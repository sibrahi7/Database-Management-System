import java.util.HashMap;
import java.util.Map;

public class Database {
    String name;
    Map<String, Table> tables = new HashMap<>();

    public Database() {
        this.name = "default";
    }

    public Database(String name) {
        this.name = name;
    }

    public void addTable(String name, Table table) {
        tables.put(name.toUpperCase(), table);
    }

    public Table getTable(String name) {
        if (name == null) return null;
        return tables.get(name.trim().toUpperCase());
    }

    public boolean hasTable(String name) {
        return getTable(name) != null;
    }

    public void removeTable(String name) {
        if (name != null) {
            tables.remove(name.trim().toUpperCase());
        }
    }

    public void describeAll() {
        for (Table t : tables.values()) {
            t.describe();
        }
    }
}