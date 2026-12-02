package careerhub.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/** Base class for career development activities that students register for. */
public abstract class CareerEvent implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Status { SCHEDULED, COMPLETED, CANCELLED }

    private final int id;
    private String title;
    private String description;
    private LocalDateTime start;
    private LocalDateTime end;
    private String location;
    private int capacity;
    private final int organizerId;
    private Status status = Status.SCHEDULED;

    protected CareerEvent(int id, String title, String description, LocalDateTime start, LocalDateTime end,
                          String location, int capacity, int organizerId) {
        if (capacity <= 0) throw new IllegalArgumentException("Capacity must be positive");
        if (end.isBefore(start)) throw new IllegalArgumentException("Event cannot end before it starts");
        this.id = id;
        this.title = title;
        this.description = description;
        this.start = start;
        this.end = end;
        this.location = location;
        this.capacity = capacity;
        this.organizerId = organizerId;
    }

    /** Human-readable event type, e.g. "Career Fair". */
    public abstract String getTypeName();

    /** Type-specific details shown on the event's detail screen. */
    public abstract String formatSpecificDetails();

    public int getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getStart() { return start; }
    public void setStart(LocalDateTime start) { this.start = start; }
    public LocalDateTime getEnd() { return end; }
    public void setEnd(LocalDateTime end) { this.end = end; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public int getCapacity() { return capacity; }

    public void setCapacity(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("Capacity must be positive");
        this.capacity = capacity;
    }

    public int getOrganizerId() { return organizerId; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}
