package careerhub.model;

import java.io.Serializable;
import java.time.LocalDate;

/** Record of a student being paired with a mentor. */
public class MentorshipAssignment implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Status { ACTIVE, COMPLETED, ENDED }

    private final int id;
    private final int studentId;
    private final int mentorId;
    private final Integer programId;
    private final Integer requestId;     // null if assigned directly by a coordinator
    private final LocalDate startDate;
    private final String assignedBy;
    private final int matchScore;
    private Status status = Status.ACTIVE;
    private LocalDate endDate;
    private String closingNote = "";

    public MentorshipAssignment(int id, int studentId, int mentorId, Integer programId, Integer requestId,
                                LocalDate startDate, String assignedBy, int matchScore) {
        this.id = id;
        this.studentId = studentId;
        this.mentorId = mentorId;
        this.programId = programId;
        this.requestId = requestId;
        this.startDate = startDate;
        this.assignedBy = assignedBy;
        this.matchScore = matchScore;
    }

    public int getId() { return id; }
    public int getStudentId() { return studentId; }
    public int getMentorId() { return mentorId; }
    public Integer getProgramId() { return programId; }
    public Integer getRequestId() { return requestId; }
    public LocalDate getStartDate() { return startDate; }
    public String getAssignedBy() { return assignedBy; }
    public int getMatchScore() { return matchScore; }
    public Status getStatus() { return status; }
    public LocalDate getEndDate() { return endDate; }
    public String getClosingNote() { return closingNote; }
    public boolean isActive() { return status == Status.ACTIVE; }

    public void close(Status finalStatus, LocalDate when, String note) {
        this.status = finalStatus;
        this.endDate = when;
        this.closingNote = note == null ? "" : note;
    }
}
