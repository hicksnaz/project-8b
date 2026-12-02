package careerhub.model;

import java.util.ArrayList;
import java.util.List;

/** An industry professional or alumnus who mentors students. */
public class Mentor extends User {
    private static final long serialVersionUID = 1L;

    private String company = "";
    private String jobTitle = "";
    private String industry = "";
    private int yearsOfExperience;
    private boolean alumnus;
    private int graduationYear;
    private String bio = "";
    private int maxMentees = 3;
    private boolean acceptingRequests = true;
    private final List<String> professionalExperience = new ArrayList<String>();
    private final List<String> technicalExpertise = new ArrayList<String>();
    private final List<String> careerAreas = new ArrayList<String>();

    public Mentor(int id, String username, String password, String fullName, String email) {
        super(id, username, password, fullName, email);
    }

    @Override
    public Role getRole() { return Role.MENTOR; }

    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }
    public int getYearsOfExperience() { return yearsOfExperience; }
    public void setYearsOfExperience(int years) { this.yearsOfExperience = years; }
    public boolean isAlumnus() { return alumnus; }
    public void setAlumnus(boolean alumnus) { this.alumnus = alumnus; }
    public int getGraduationYear() { return graduationYear; }
    public void setGraduationYear(int graduationYear) { this.graduationYear = graduationYear; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
    public int getMaxMentees() { return maxMentees; }
    public void setMaxMentees(int maxMentees) { this.maxMentees = maxMentees; }
    public boolean isAcceptingRequests() { return acceptingRequests; }
    public void setAcceptingRequests(boolean accepting) { this.acceptingRequests = accepting; }
    public List<String> getProfessionalExperience() { return professionalExperience; }
    public List<String> getTechnicalExpertise() { return technicalExpertise; }
    /** Career areas the mentor can advise on (e.g. "Software Engineering", "Data Science"). */
    public List<String> getCareerAreas() { return careerAreas; }

    public String shortLabel() {
        return String.format("#%d %s - %s @ %s%s", getId(), getFullName(),
                jobTitle.isEmpty() ? "Mentor" : jobTitle, company.isEmpty() ? "-" : company,
                alumnus ? " (Alumni)" : "");
    }

    public String formatProfile() {
        StringBuilder sb = new StringBuilder();
        sb.append("Name             : ").append(getFullName()).append(alumnus ? "  [Alumni, class of " + graduationYear + "]" : "").append('\n');
        sb.append("Email            : ").append(getEmail()).append('\n');
        sb.append("Position         : ").append(jobTitle.isEmpty() ? "-" : jobTitle).append(" at ")
          .append(company.isEmpty() ? "-" : company).append('\n');
        sb.append("Industry         : ").append(industry.isEmpty() ? "-" : industry).append('\n');
        sb.append("Experience       : ").append(yearsOfExperience).append(" years\n");
        sb.append("Bio              : ").append(bio.isEmpty() ? "-" : bio).append('\n');
        sb.append("Technical skills : ").append(technicalExpertise.isEmpty() ? "-" : String.join(", ", technicalExpertise)).append('\n');
        sb.append("Career areas     : ").append(careerAreas.isEmpty() ? "-" : String.join(", ", careerAreas)).append('\n');
        sb.append("Work history     :");
        if (professionalExperience.isEmpty()) sb.append(" -");
        for (String e : professionalExperience) sb.append("\n   - ").append(e);
        sb.append('\n');
        sb.append("Mentee capacity  : ").append(maxMentees).append('\n');
        sb.append("Accepting requests: ").append(acceptingRequests ? "Yes" : "No");
        return sb.toString();
    }
}
