import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

public class FileManager {

    public static void save(String file, String content) {
        try (FileWriter fw = new FileWriter(file)) {
            fw.write(content);
        } catch (Exception e) {
            System.out.println("Save error: " + e.getMessage());
        }
    }

    public static Table loadTable(String filename) {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String firstLine = br.readLine();
            if (firstLine == null || firstLine.trim().isEmpty()) {
                throw new RuntimeException("Empty table file");
            }

            int numCols = Integer.parseInt(firstLine.trim());

            List<String> cols = new ArrayList<>();
            List<String> types = new ArrayList<>();
            String pk = null;

            for (int i = 0; i < numCols; i++) {
                String line = br.readLine();
                if (line == null) {
                    throw new RuntimeException("Unexpected end of file while reading schema");
                }

                String[] parts = line.trim().split("\\s+");
                if (parts.length < 2) {
                    throw new RuntimeException("Invalid schema line: " + line);
                }

                cols.add(parts[0]);
                types.add(parts[1]);
            }

            String line = br.readLine();

            if (line != null && line.startsWith("PRIMARY")) {
                String[] pkParts = line.trim().split("\\s+");
                if (pkParts.length < 2) {
                    throw new RuntimeException("Invalid PRIMARY KEY line");
                }
                pk = pkParts[1];
                line = br.readLine(); // should read DATA
            }

            if (line != null && !line.trim().equalsIgnoreCase("DATA")) {
                throw new RuntimeException("Expected DATA line but found: " + line);
            }

            String tableName = new File(filename).getName().replace(".tbl", "");
            Table t = new Table(tableName, cols, types, pk);

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    t.insert(new Record(line.split(",")));
                }
            }

            return t;
        } catch (Exception e) {
            System.out.println("Load error: " + e.getMessage());
            return null;
        }
    }

    public static void executeFile(String file, Parser parser) {
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            StringBuilder cmd = new StringBuilder();

            while ((line = br.readLine()) != null) {
                line = line.trim();

                if (line.isEmpty()) continue;
                if (line.startsWith("--")) continue;
                if (line.startsWith("#")) continue;

                cmd.append(line).append(" ");

                if (line.endsWith(";")) {
                    String fullCommand = cmd.toString().trim();

                    try {
                        parser.parse(fullCommand);
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }

                    cmd.setLength(0);
                }
            }

            if (cmd.length() > 0) {
                System.out.println("Warning: incomplete command at end of file ignored");
            }

        } catch (Exception e) {
            System.out.println("File error: " + e.getMessage());
        }
    }
}