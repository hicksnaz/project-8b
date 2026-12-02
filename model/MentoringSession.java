package careerhub.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/** A scheduled or completed meeting between a mentor and mentee. */
public class MentoringSession implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Status { SCHEDULED, COMPLETED, CANCELLED, MISSED }

    private final int id;
    private final int assignmentId;
    private LocalDateTime scheduledAt;
    private int durationMinutes;
    private String format;      // In person / Video call / Phone
    private String topic;
    private Status status = Status.SCHEDULED;
    private String notes = "";
    private String actionItems = "";

    public MentoringSession(int id, int assignmentId, LocalDateTime scheduledAt, int durationMinutes,
                            String format, String topic) {
        this.id = id;
        this.assignmentId = assignmentId;
        this.scheduledAt = scheduledAt;
        this.durationMinutes = durationMinutes;
        this.format = format;
        this.topic = topic;
    }

    public int getId() { return id; }
    public int getAssignmentId() { return assignmentId; }
    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(LocalDateTime scheduledAt) { this.scheduledAt = scheduledAt; }
    public LocalDateTime getEndsAt() { return scheduledAt.plusMinutes(durationMinutes); }
    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }
    public String getFormat() { return format; }
    public String getTopic() { return topic; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getActionItems() { return actionItems; }
    public void setActionItems(String actionItems) { this.actionItems = actionItems; }

    /** True if this session's time slot overlaps the given slot. */
    public boolean overlaps(LocalDateTime otherStart, int otherMinutes) {
        LocalDateTime otherEnd = otherStart.plusMinutes(otherMinutes);
        return scheduledAt.isBefore(otherEnd) && otherStart.isBefore(getEndsAt());
    }
}
