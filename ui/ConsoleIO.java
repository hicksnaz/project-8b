package careerhub.ui;

import careerhub.service.Fmt;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/** Validated console input and consistent output formatting. Re-prompts until input is valid. */
public class ConsoleIO {

    /** Thrown when standard input is closed, so the app can shut down cleanly. */
    public static class EndOfInput extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }

    private final BufferedReader in;
    private final PrintStream out;

    public ConsoleIO(InputStream in, PrintStream out) {
        this.in = new BufferedReader(new InputStreamReader(in));
        this.out = out;
    }

    // ---------------------------------------------------------------- output

    public void println(String s) { out.println(s); }
    public void println() { out.println(); }
    public void header(String title) {
        out.println();
        out.println("==== " + title + " " + repeat('=', Math.max(4, 70 - title.length())));
    }
    public void success(String s) { out.println("[OK] " + s); }
    public void error(String s) { out.println("[!] " + s); }
    public void info(String s) { out.println("    " + s); }

    /** Prints numbered options and returns the choice (0 = back/exit). */
    public int menu(String title, String... options) {
        return menuWithExit(title, "Back", options);
    }

    public int menuWithExit(String title, String exitLabel, String... options) {
        header(title);
        for (int i = 0; i < options.length; i++) out.println(String.format("  %2d. %s", i + 1, options[i]));
        out.println("   0. " + exitLabel);
        return integer("Choose an option", 0, options.length);
    }

    // ---------------------------------------------------------------- input

    public String line(String prompt) {
        out.print(prompt + ": ");
        out.flush();
        try {
            String s = in.readLine();
            if (s == null) throw new EndOfInput();
            return s.trim();
        } catch (IOException e) {
            throw new EndOfInput();
        }
    }

    public String text(String prompt) {
        while (true) {
            String s = line(prompt);
            if (!s.isEmpty()) return s;
            error("This field is required.");
        }
    }

    /** Shows the current value; pressing Enter keeps it. */
    public String edit(String prompt, String current) {
        String s = line(prompt + " [" + (current == null || current.isEmpty() ? "-" : current) + "]");
        return s.isEmpty() ? (current == null ? "" : current) : s;
    }

    public int integer(String prompt, int min, int max) {
        while (true) {
            String s = line(prompt);
            try {
                int v = Integer.parseInt(s);
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException ignored) { }
            error("Enter a whole number from " + min + " to " + max + ".");
        }
    }

    public int editInt(String prompt, int current, int min, int max) {
        while (true) {
            String s = line(prompt + " [" + current + "]");
            if (s.isEmpty()) return current;
            try {
                int v = Integer.parseInt(s);
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException ignored) { }
            error("Enter a whole number from " + min + " to " + max + ".");
        }
    }

    /** Reads an id; 0 cancels and returns -1. */
    public int id(String prompt) {
        while (true) {
            String s = line(prompt + " (0 to cancel)");
            try {
                int v = Integer.parseInt(s);
                if (v >= 0) return v == 0 ? -1 : v;
            } catch (NumberFormatException ignored) { }
            error("Enter a numeric id.");
        }
    }

    public double decimal(String prompt, double min, double max) {
        while (true) {
            String s = line(prompt);
            try {
                double v = Double.parseDouble(s);
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException ignored) { }
            error("Enter a number from " + min + " to " + max + ".");
        }
    }

    public double editDecimal(String prompt, double current, double min, double max) {
        while (true) {
            String s = line(prompt + " [" + String.format("%.2f", current) + "]");
            if (s.isEmpty()) return current;
            try {
                double v = Double.parseDouble(s);
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException ignored) { }
            error("Enter a number from " + min + " to " + max + ".");
        }
    }

    public LocalDate date(String prompt) {
        while (true) {
            String s = line(prompt + " (yyyy-mm-dd)");
            try {
                return LocalDate.parse(s, Fmt.DATE);
            } catch (DateTimeParseException e) {
                error("Invalid date. Example: 2027-05-15");
            }
        }
    }

    public LocalDate editDate(String prompt, LocalDate current) {
        while (true) {
            String s = line(prompt + " (yyyy-mm-dd) [" + Fmt.date(current) + "]");
            if (s.isEmpty()) return current;
            try {
                return LocalDate.parse(s, Fmt.DATE);
            } catch (DateTimeParseException e) {
                error("Invalid date. Example: 2027-05-15");
            }
        }
    }

    public LocalDateTime dateTime(String prompt) {
        while (true) {
            String s = line(prompt + " (yyyy-mm-dd hh:mm)");
            try {
                return LocalDateTime.parse(s, Fmt.DATE_TIME);
            } catch (DateTimeParseException e) {
                error("Invalid date/time. Example: 2027-02-10 14:30");
            }
        }
    }

    /** Comma-separated list. Blank input gives an empty list. */
    public List<String> list(String prompt) {
        String s = line(prompt + " (comma-separated)");
        return splitList(s);
    }

    /** Replaces a list's contents; Enter keeps the current values. */
    public void editList(String prompt, List<String> target) {
        String s = line(prompt + " (comma-separated) [" + (target.isEmpty() ? "-" : String.join(", ", target)) + "]");
        if (s.isEmpty()) return;
        target.clear();
        target.addAll(splitList(s));
    }

    public boolean yesNo(String prompt) {
        while (true) {
            String s = line(prompt + " (y/n)").toLowerCase();
            if (s.equals("y") || s.equals("yes")) return true;
            if (s.equals("n") || s.equals("no")) return false;
            error("Please answer y or n.");
        }
    }

    public <E extends Enum<E>> E choose(String prompt, E[] values) {
        for (int i = 0; i < values.length; i++) out.println(String.format("  %d. %s", i + 1, values[i]));
        return values[integer(prompt, 1, values.length) - 1];
    }

    static List<String> splitList(String s) {
        List<String> out = new ArrayList<String>();
        for (String part : s.split(",")) {
            String t = part.trim();
            if (!t.isEmpty() && !containsIgnoreCase(out, t)) out.add(t);
        }
        return out;
    }

    private static boolean containsIgnoreCase(List<String> list, String v) {
        for (String s : list) if (s.equalsIgnoreCase(v)) return true;
        return false;
    }

    static String repeat(char c, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(c);
        return sb.toString();
    }
}
