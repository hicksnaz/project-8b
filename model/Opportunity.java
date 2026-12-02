package careerhub.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** An internship or job posting. */
public class Opportunity implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Type { INTERNSHIP, JOB }
    public enum Status { OPEN, CLOSED, FILLED }

    private final int id;
    private final Type type;
    private String title;
    private int employerId;
    private String description;
    private String location;
    private String workMode;          // On-site / Remote / Hybrid
    private String compensation;
    private String duration;          // e.g. "Summer 2027, 12 weeks" (mainly internships)
    private double minimumGpa;
    private int openings;
    private LocalDate postedDate;
    private LocalDate deadline;
    private Status status = Status.OPEN;
    private final int postedBy;
    private final List<String> requiredSkills = new ArrayList<String>();
    private final List<String> eligibleMajors = new ArrayList<String>();

    public Opportunity(int id, Type type, String title, int employerId, String description, String location,
                       String workMode, String compensation, String duration, double minimumGpa, int openings,
                       LocalDate postedDate, LocalDate deadline, int postedBy) {
        this.id = id;
        this.type = type;
        this.title = title;
        this.employerId = employerId;
        this.description = description;
        this.location = location;
        this.workMode = workMode;
        this.compensation = compensation;
        this.duration = duration;
        this.minimumGpa = minimumGpa;
        this.openings = openings;
        this.postedDate = postedDate;
        this.deadline = deadline;
        this.postedBy = postedBy;
    }

    public int getId() { return id; }
    public Type getType() { return type; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public int getEmployerId() { return employerId; }
    public void setEmployerId(int employerId) { this.employerId = employerId; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getWorkMode() { return workMode; }
    public void setWorkMode(String workMode) { this.workMode = workMode; }
    public String getCompensation() { return compensation; }
    public void setCompensation(String compensation) { this.compensation = compensation; }
    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }
    public double getMinimumGpa() { return minimumGpa; }
    public void setMinimumGpa(double minimumGpa) { this.minimumGpa = minimumGpa; }
    public int getOpenings() { return openings; }
    public void setOpenings(int openings) { this.openings = openings; }
    public LocalDate getPostedDate() { return postedDate; }
    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public int getPostedBy() { return postedBy; }
    public List<String> getRequiredSkills() { return requiredSkills; }
    public List<String> getEligibleMajors() { return eligibleMajors; }

    /** Open for applications on the given date. */
    public boolean isAcceptingApplications(LocalDate today) {
        return status == Status.OPEN && (deadline == null || !today.isAfter(deadline));
    }
}
