package careerhub.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Central source of "now" for all services. Using a replaceable Clock lets tests and
 * seed data work with fixed dates instead of the real system time.
 */
public class TimeProvider {
    private Clock clock;

    public TimeProvider(Clock clock) { this.clock = clock; }

    public static TimeProvider system() { return new TimeProvider(Clock.systemDefaultZone()); }

    public void setClock(Clock clock) { this.clock = clock; }
    public LocalDateTime now() { return LocalDateTime.now(clock); }
    public LocalDate today() { return LocalDate.now(clock); }
}
