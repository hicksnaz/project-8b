package careerhub.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Shared date/time formats used for both input and display. */
public final class Fmt {
    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private Fmt() { }

    public static String date(LocalDate d) { return d == null ? "-" : d.format(DATE); }
    public static String dateTime(LocalDateTime t) { return t == null ? "-" : t.format(DATE_TIME); }
}
