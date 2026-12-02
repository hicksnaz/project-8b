package careerhub.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** A university student with a professional profile. */
public class Student extends User {
    private static final long serialVersionUID = 1L;

    private String studentNumber;
    private String major = "";
    private double gpa;
    private LocalDate expectedGraduation;
    private String headline = "";
    private final List<String> technicalSkills = new ArrayList<String>();
    private final List<String> careerInterests = new ArrayList<String>();
    private final Resume resume = new Resume();

    public Student(int id, String username, String password, String fullName, String email,
                   String studentNumber) {
        super(id, username, password, fullName, email);
        this.studentNumber = studentNumber;
    }

    @Override
    public Role getRole() { return Role.STUDENT; }

    public String getStudentNumber() { return studentNumber; }
    public void setStudentNumber(String studentNumber) { this.studentNumber = studentNumber; }
    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }
    public double getGpa() { return gpa; }

    public void setGpa(double gpa) {
        if (gpa < 0.0 || gpa > 4.0) throw new IllegalArgumentException("GPA must be between 0.0 and 4.0");
        this.gpa = gpa;
    }

    public LocalDate getExpectedGraduation() { return expectedGraduation; }
    public void setExpectedGraduation(LocalDate expectedGraduation) { this.expectedGraduation = expectedGraduation; }
    public String getHeadline() { return headline; }
    public void setHeadline(String headline) { this.headline = headline; }
    public List<String> getTechnicalSkills() { return technicalSkills; }
    public List<String> getCareerInterests() { return careerInterests; }
    public Resume getResume() { return resume; }

    /** Profile is considered complete once the core fields required for applications are filled in. */
    public boolean isProfileComplete() {
        return !major.isEmpty() && gpa > 0 && expectedGraduation != null
                && !technicalSkills.isEmpty() && !careerInterests.isEmpty();
    }

    public String formatProfile() {
        StringBuilder sb = new StringBuilder();
        sb.append("Name             : ").append(getFullName()).append(" (").append(studentNumber).append(")\n");
        sb.append("Email / Phone    : ").append(getEmail()).append(" / ")
          .append(getPhone() == null ? "-" : getPhone()).append('\n');
        sb.append("Headline         : ").append(headline.isEmpty() ? "-" : headline).append('\n');
        sb.append("Major            : ").append(major.isEmpty() ? "-" : major).append('\n');
        sb.append("GPA              : ").append(gpa > 0 ? String.format("%.2f", gpa) : "-").append('\n');
        sb.append("Expected grad.   : ").append(expectedGraduation == null ? "-" : expectedGraduation).append('\n');
        sb.append("Technical skills : ").append(technicalSkills.isEmpty() ? "-" : String.join(", ", technicalSkills)).append('\n');
        sb.append("Career interests : ").append(careerInterests.isEmpty() ? "-" : String.join(", ", careerInterests)).append('\n');
        sb.append("Resume:\n").append(resume.format()).append('\n');
        sb.append("Profile status   : ").append(isProfileComplete() ? "Complete" : "Incomplete");
        return sb.toString();
    }
}
