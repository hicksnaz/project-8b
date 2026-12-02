package careerhub.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/** A student's registration for a career event, including attendance. */
public class EventRegistration implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Status { REGISTERED, CANCELLED }
    public enum Attendance { PENDING, ATTENDED, NO_SHOW }

    private final int id;
    private final int studentId;
    private final int eventId;
    private final LocalDateTime registeredAt;
    private Status status = Status.REGISTERED;
    private LocalDateTime cancelledAt;
    private Attendance attendance = Attendance.PENDING;

    public EventRegistration(int id, int studentId, int eventId, LocalDateTime registeredAt) {
        this.id = id;
        this.studentId = studentId;
        this.eventId = eventId;
        this.registeredAt = registeredAt;
    }

    public int getId() { return id; }
    public int getStudentId() { return studentId; }
    public int getEventId() { return eventId; }
    public LocalDateTime getRegisteredAt() { return registeredAt; }
    public Status getStatus() { return status; }
    public LocalDateTime getCancelledAt() { return cancelledAt; }
    public Attendance getAttendance() { return attendance; }
    public void setAttendance(Attendance attendance) { this.attendance = attendance; }
    public boolean isActive() { return status == Status.REGISTERED; }

    public void cancel(LocalDateTime when) {
        this.status = Status.CANCELLED;
        this.cancelledAt = when;
    }
}
