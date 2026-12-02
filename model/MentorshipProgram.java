package careerhub.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** A structured mentorship program run by Career Services (e.g. "Women in Tech Mentorship 2027"). */
public class MentorshipProgram implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private String name;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private int maxParticipants;
    private boolean active = true;
    private final int coordinatorId;
    private final List<String> focusAreas = new ArrayList<String>();
    private final List<Integer> mentorIds = new ArrayList<Integer>();

    public MentorshipProgram(int id, String name, String description, LocalDate startDate, LocalDate endDate,
                             int maxParticipants, int coordinatorId) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.maxParticipants = maxParticipants;
        this.coordinatorId = coordinatorId;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public int getMaxParticipants() { return maxParticipants; }
    public void setMaxParticipants(int maxParticipants) { this.maxParticipants = maxParticipants; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public int getCoordinatorId() { return coordinatorId; }
    public List<String> getFocusAreas() { return focusAreas; }
    public List<Integer> getMentorIds() { return mentorIds; }

    @Override
    public String toString() {
        return String.format("#%d %-34s %s to %s  %s", id, name, startDate, endDate, active ? "ACTIVE" : "inactive");
    }
}
