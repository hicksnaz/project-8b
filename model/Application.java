package careerhub.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A student's application to an internship or job, with a full status history. */
public class Application implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Status {
        SUBMITTED, UNDER_REVIEW, INTERVIEW, OFFERED, ACCEPTED, REJECTED, WITHDRAWN;

        /** Final states: the application can no longer change. */
        public boolean isFinal() { return this == ACCEPTED || this == REJECTED || this == WITHDRAWN; }
    }

    /** One entry in the application's history. */
    public static class StatusChange implements Serializable {
        private static final long serialVersionUID = 1L;
        private final Status status;
        private final LocalDateTime when;
        private final String changedBy;
        private final String note;

        public StatusChange(Status status, LocalDateTime when, String changedBy, String note) {
            this.status = status;
            this.when = when;
            this.changedBy = changedBy;
            this.note = note;
        }

        public Status getStatus() { return status; }
        public LocalDateTime getWhen() { return when; }
        public String getChangedBy() { return changedBy; }
        public String getNote() { return note; }
    }

    private final int id;
    private final int studentId;
    private final int opportunityId;
    private final LocalDateTime submittedAt;
    private final String coverLetter;
    private Status status = Status.SUBMITTED;
    private final List<StatusChange> history = new ArrayList<StatusChange>();

    public Application(int id, int studentId, int opportunityId, LocalDateTime submittedAt,
                       String coverLetter, String submittedBy) {
        this.id = id;
        this.studentId = studentId;
        this.opportunityId = opportunityId;
        this.submittedAt = submittedAt;
        this.coverLetter = coverLetter;
        history.add(new StatusChange(Status.SUBMITTED, submittedAt, submittedBy, "Application submitted"));
    }

    public int getId() { return id; }
    public int getStudentId() { return studentId; }
    public int getOpportunityId() { return opportunityId; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public String getCoverLetter() { return coverLetter; }
    public Status getStatus() { return status; }
    public List<StatusChange> getHistory() { return Collections.unmodifiableList(history); }

    public void changeStatus(Status newStatus, LocalDateTime when, String changedBy, String note) {
        this.status = newStatus;
        history.add(new StatusChange(newStatus, when, changedBy, note));
    }

    public LocalDateTime getLastUpdated() { return history.get(history.size() - 1).getWhen(); }
}
