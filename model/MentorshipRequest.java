package careerhub.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/** A student's request to be mentored by a particular mentor. */
public class MentorshipRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Status { PENDING, ACCEPTED, DECLINED, WITHDRAWN }

    private final int id;
    private final int studentId;
    private final int mentorId;
    private final Integer programId;   // null if not part of a program
    private final String goals;
    private final LocalDateTime requestedAt;
    private Status status = Status.PENDING;
    private String mentorResponse = "";
    private LocalDateTime respondedAt;

    public MentorshipRequest(int id, int studentId, int mentorId, Integer programId, String goals,
                             LocalDateTime requestedAt) {
        this.id = id;
        this.studentId = studentId;
        this.mentorId = mentorId;
        this.programId = programId;
        this.goals = goals;
        this.requestedAt = requestedAt;
    }

    public int getId() { return id; }
    public int getStudentId() { return studentId; }
    public int getMentorId() { return mentorId; }
    public Integer getProgramId() { return programId; }
    public String getGoals() { return goals; }
    public LocalDateTime getRequestedAt() { return requestedAt; }
    public Status getStatus() { return status; }
    public String getMentorResponse() { return mentorResponse; }
    public LocalDateTime getRespondedAt() { return respondedAt; }

    public void respond(Status newStatus, String response, LocalDateTime when) {
        this.status = newStatus;
        this.mentorResponse = response == null ? "" : response;
        this.respondedAt = when;
    }
}
