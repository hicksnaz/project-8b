package careerhub.model;

import java.io.Serializable;

/** An organisation that posts internships/jobs and attends career fairs. */
public class Employer implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private String name;
    private String industry;
    private String location;
    private String website;
    private String contactName;
    private String contactEmail;
    private String description;

    public Employer(int id, String name, String industry, String location, String website,
                    String contactName, String contactEmail, String description) {
        this.id = id;
        this.name = name;
        this.industry = industry;
        this.location = location;
        this.website = website;
        this.contactName = contactName;
        this.contactEmail = contactEmail;
        this.description = description;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }
    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }
    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String formatDetails() {
        return "Employer #" + id + ": " + name + "\n"
             + "  Industry : " + industry + "\n"
             + "  Location : " + location + "\n"
             + "  Website  : " + website + "\n"
             + "  Contact  : " + contactName + " <" + contactEmail + ">\n"
             + "  About    : " + description;
    }

    @Override
    public String toString() {
        return String.format("#%d %-24s %-18s %s", id, name, industry, location);
    }
}
