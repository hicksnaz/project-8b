package careerhub.service;

import java.util.ArrayList;
import java.util.List;

/** Case-insensitive helpers used for searching and for student-mentor matching. */
public final class TextMatch {
    private TextMatch() { }

    public static String normalize(String s) {
        return s == null ? "" : s.trim().toLowerCase().replaceAll("\\s+", " ");
    }

    /**
     * Two terms match if equal ignoring case, or if one appears as whole words inside the other
     * ("Machine Learning" ~ "Applied Machine Learning"). Whole-word matching means "Java" does
     * NOT match "JavaScript" and "C" does not match "Cloud".
     */
    public static boolean termsMatch(String a, String b) {
        String x = words(a);
        String y = words(b);
        if (x.trim().isEmpty() || y.trim().isEmpty()) return false;
        return x.equals(y) || y.contains(x) || x.contains(y);
    }

    /** Lower-case words separated by single spaces, padded with a space on each side. */
    private static String words(String s) {
        return " " + normalize(s).replaceAll("[^a-z0-9+#.]+", " ").trim() + " ";
    }

    /** Items of {@code wanted} that match at least one item in {@code offered}. */
    public static List<String> overlap(List<String> wanted, List<String> offered) {
        List<String> result = new ArrayList<String>();
        for (String w : wanted) {
            for (String o : offered) {
                if (termsMatch(w, o)) {
                    result.add(w);
                    break;
                }
            }
        }
        return result;
    }

    public static boolean containsIgnoreCase(String text, String keyword) {
        return normalize(text).contains(normalize(keyword));
    }

    public static boolean anyMatch(List<String> items, String term) {
        for (String i : items) if (termsMatch(i, term)) return true;
        return false;
    }
}
