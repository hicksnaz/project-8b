package careerhub.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Resume information attached to a student's professional profile. */
public class Resume implements Serializable {
    private static final long serialVersionUID = 1L;

    private String summary = "";
    private String education = "";
    private final List<String> experience = new ArrayList<String>();
    private final List<String> projects = new ArrayList<String>();
    private final List<String> certifications = new ArrayList<String>();
    private String resumeLink = "";

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getEducation() { return education; }
    public void setEducation(String education) { this.education = education; }
    public List<String> getExperience() { return experience; }
    public List<String> getProjects() { return projects; }
    public List<String> getCertifications() { return certifications; }
    public String getResumeLink() { return resumeLink; }
    public void setResumeLink(String resumeLink) { this.resumeLink = resumeLink; }

    public boolean isEmpty() {
        return summary.isEmpty() && education.isEmpty() && experience.isEmpty() && projects.isEmpty();
    }

    public String format() {
        StringBuilder sb = new StringBuilder();
        sb.append("  Summary       : ").append(summary.isEmpty() ? "-" : summary).append('\n');
        sb.append("  Education     : ").append(education.isEmpty() ? "-" : education).append('\n');
        appendList(sb, "Experience", experience);
        appendList(sb, "Projects", projects);
        appendList(sb, "Certifications", certifications);
        sb.append("  Resume link   : ").append(resumeLink.isEmpty() ? "-" : resumeLink);
        return sb.toString();
    }

    private static void appendList(StringBuilder sb, String label, List<String> items) {
        sb.append(String.format("  %-14s: ", label));
        if (items.isEmpty()) {
            sb.append("-\n");
            return;
        }
        sb.append('\n');
        for (String s : items) sb.append("     - ").append(s).append('\n');
    }
}
