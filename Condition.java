import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class Condition {

    static class Clause {
        String leftAttr;
        String op;
        String rightToken;
        boolean rightIsColumn;
    }

    List<Clause> clauses = new ArrayList<>();
    List<String> ops = new ArrayList<>();

    public Condition(String where) {
        if (where == null || where.trim().isEmpty()) {
            throw new RuntimeException("Invalid WHERE clause");
        }

        String normalized = where.trim();
        String[] parts = normalized.split("(?i)\\s+(AND|OR)\\s+");

        for (String part : parts) {
            String trimmed = part.trim();
            Clause c = new Clause();

            if (trimmed.contains(">=")) c.op = ">=";
            else if (trimmed.contains("<=")) c.op = "<=";
            else if (trimmed.contains("!=")) c.op = "!=";
            else if (trimmed.contains("=")) c.op = "=";
            else if (trimmed.contains(">")) c.op = ">";
            else if (trimmed.contains("<")) c.op = "<";
            else throw new RuntimeException("Invalid condition: " + trimmed);

            String[] sides = trimmed.split(Pattern.quote(c.op), 2);
            if (sides.length != 2) {
                throw new RuntimeException("Invalid condition: " + trimmed);
            }

            c.leftAttr = sides[0].trim();
            c.rightToken = sides[1].trim();

            // If quoted, it is definitely a string constant
            if ((c.rightToken.startsWith("\"") && c.rightToken.endsWith("\"")) ||
                (c.rightToken.startsWith("'") && c.rightToken.endsWith("'"))) {
                c.rightIsColumn = false;
                c.rightToken = c.rightToken.substring(1, c.rightToken.length() - 1);
            } else if (isNumericStatic(c.rightToken)) {
                // numeric constant
                c.rightIsColumn = false;
            } else {
                // otherwise treat as column reference
                c.rightIsColumn = true;
            }

            clauses.add(c);
        }

        java.util.regex.Matcher matcher =
                Pattern.compile("(?i)\\s+(AND|OR)\\s+").matcher(normalized);
        while (matcher.find()) {
            ops.add(matcher.group(1).toUpperCase());
        }

        if (clauses.isEmpty()) {
            throw new RuntimeException("Invalid WHERE clause");
        }
    }

    public boolean evaluate(Record r, List<String> cols) {
        boolean result = eval(r, cols, clauses.get(0));

        for (int i = 1; i < clauses.size(); i++) {
            boolean next = eval(r, cols, clauses.get(i));
            if (ops.get(i - 1).equals("AND")) result = result && next;
            else result = result || next;
        }

        return result;
    }

    private boolean eval(Record r, List<String> cols, Clause c) {
        int leftIdx = indexOfIgnoreCase(cols, c.leftAttr);
        if (leftIdx < 0) {
            throw new RuntimeException("Unknown column in WHERE: " + c.leftAttr);
        }

        String left = r.values[leftIdx].trim();
        String right;

        if (c.rightIsColumn) {
            int rightIdx = indexOfIgnoreCase(cols, c.rightToken);
            if (rightIdx < 0) {
                throw new RuntimeException("Unknown column in WHERE: " + c.rightToken);
            }
            right = r.values[rightIdx].trim();
        } else {
            right = c.rightToken.trim();
        }

        boolean numeric = isNumeric(left) && isNumeric(right);
        if (numeric) {
            double a = Double.parseDouble(left);
            double b = Double.parseDouble(right);

            switch (c.op) {
                case "=":  return a == b;
                case "!=": return a != b;
                case ">":  return a > b;
                case "<":  return a < b;
                case ">=": return a >= b;
                case "<=": return a <= b;
                default:   return false;
            }
        }

        int cmp = left.compareToIgnoreCase(right);
        switch (c.op) {
            case "=":  return cmp == 0;
            case "!=": return cmp != 0;
            case ">":  return cmp > 0;
            case "<":  return cmp < 0;
            case ">=": return cmp >= 0;
            case "<=": return cmp <= 0;
            default:   return false;
        }
    }

    private int indexOfIgnoreCase(List<String> cols, String target) {
        for (int i = 0; i < cols.size(); i++) {
            if (cols.get(i).equalsIgnoreCase(target.trim())) {
                return i;
            }
        }
        return -1;
    }

    private boolean isNumeric(String s) {
        return isNumericStatic(s);
    }

    private static boolean isNumericStatic(String s) {
        try {
            Double.parseDouble(s.trim());
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}