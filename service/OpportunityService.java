package careerhub.service;

import careerhub.model.*;

import java.time.LocalDate;
import java.util.*;

/** Employers plus internship and job postings, including search. */
public class OpportunityService {
    private final DataStore data;
    private final TimeProvider time;

    public OpportunityService(DataStore data, TimeProvider time) {
        this.data = data;
        this.time = time;
    }

    // ================================================================ employers

    public Employer addEmployer(String name, String industry, String location, String website,
                                String contactName, String contactEmail, String description) {
        if (name == null || name.trim().isEmpty()) throw new BusinessRuleException("Employer name is required.");
        for (Employer e : data.employers.values())
            if (e.getName().equalsIgnoreCase(name.trim()))
                throw new BusinessRuleException("Employer '" + name.trim() + "' already exists (#" + e.getId() + ").");
        Employer e = new Employer(data.nextId("employer"), name.trim(), industry, location, website,
                contactName, contactEmail, description);
        data.employers.put(e.getId(), e);
        return e;
    }

    public void removeEmployer(int employerId) {
        getEmployer(employerId);
        for (Opportunity o : data.opportunities.values())
            if (o.getEmployerId() == employerId)
                throw new BusinessRuleException("Employer has postings on record; close them instead of deleting the employer.");
        data.employers.remove(employerId);
    }

    public Employer getEmployer(int id) {
        Employer e = data.employers.get(id);
        if (e == null) throw new BusinessRuleException("No employer with id " + id + ".");
        return e;
    }

    public List<Employer> employers() { return new ArrayList<Employer>(data.employers.values()); }

    // ================================================================ opportunities

    public Opportunity addOpportunity(User postedBy, Opportunity.Type type, String title, int employerId,
                                      String description, String location, String workMode, String compensation,
                                      String duration, double minimumGpa, int openings, LocalDate deadline,
                                      List<String> requiredSkills, List<String> eligibleMajors) {
        if (title == null || title.trim().isEmpty()) throw new BusinessRuleException("Title is required.");
        getEmployer(employerId);
        if (minimumGpa < 0 || minimumGpa > 4.0) throw new BusinessRuleException("Minimum GPA must be between 0.0 and 4.0.");
        if (openings <= 0) throw new BusinessRuleException("Number of openings must be at least 1.");
        if (deadline != null && deadline.isBefore(time.today()))
            throw new BusinessRuleException("Application deadline cannot be in the past.");
        Opportunity o = new Opportunity(data.nextId("opportunity"), type, title.trim(), employerId, description,
                location, workMode, compensation, duration, minimumGpa, openings, time.today(), deadline, postedBy.getId());
        if (requiredSkills != null) o.getRequiredSkills().addAll(requiredSkills);
        if (eligibleMajors != null) o.getEligibleMajors().addAll(eligibleMajors);
        data.opportunities.put(o.getId(), o);
        return o;
    }

    public void setStatus(int opportunityId, Opportunity.Status status) {
        Opportunity o = getOpportunity(opportunityId);
        if (status == Opportunity.Status.OPEN && o.getDeadline() != null && o.getDeadline().isBefore(time.today()))
            throw new BusinessRuleException("Extend the deadline before reopening this posting.");
        o.setStatus(status);
    }

    public void extendDeadline(int opportunityId, LocalDate newDeadline) {
        if (newDeadline.isBefore(time.today())) throw new BusinessRuleException("New deadline cannot be in the past.");
        getOpportunity(opportunityId).setDeadline(newDeadline);
    }

    public Opportunity getOpportunity(int id) {
        Opportunity o = data.opportunities.get(id);
        if (o == null) throw new BusinessRuleException("No posting with id " + id + ".");
        return o;
    }

    public List<Opportunity> all(Opportunity.Type typeOrNull) {
        List<Opportunity> out = new ArrayList<Opportunity>();
        for (Opportunity o : data.opportunities.values()) if (typeOrNull == null || o.getType() == typeOrNull) out.add(o);
        return out;
    }

    /** Search criteria; any null/empty field is ignored. */
    public static class Criteria {
        public String keyword;
        public Opportunity.Type type;
        public String location;
        public String skill;
        public boolean openOnly = true;
        public Student eligibleFor;     // only show postings this student meets GPA/major requirements for
    }

    public List<Opportunity> search(Criteria c) {
        List<Opportunity> out = new ArrayList<Opportunity>();
        LocalDate today = time.today();
        for (Opportunity o : data.opportunities.values()) {
            if (c.type != null && o.getType() != c.type) continue;
            if (c.openOnly && !o.isAcceptingApplications(today)) continue;
            if (notBlank(c.keyword)) {
                Employer e = data.employers.get(o.getEmployerId());
                String haystack = o.getTitle() + " " + o.getDescription() + " " + (e == null ? "" : e.getName() + " " + e.getIndustry())
                        + " " + String.join(" ", o.getRequiredSkills());
                if (!TextMatch.containsIgnoreCase(haystack, c.keyword)) continue;
            }
            if (notBlank(c.location) && !TextMatch.containsIgnoreCase(o.getLocation() + " " + o.getWorkMode(), c.location)) continue;
            if (notBlank(c.skill) && !TextMatch.anyMatch(o.getRequiredSkills(), c.skill)) continue;
            if (c.eligibleFor != null && eligibilityProblem(c.eligibleFor, o) != null) continue;
            out.add(o);
        }
        Collections.sort(out, new Comparator<Opportunity>() {
            public int compare(Opportunity a, Opportunity b) {
                LocalDate da = a.getDeadline() == null ? LocalDate.MAX : a.getDeadline();
                LocalDate db = b.getDeadline() == null ? LocalDate.MAX : b.getDeadline();
                return da.compareTo(db);
            }
        });
        return out;
    }

    /** Open postings ranked by how many of their required skills the student has. */
    public List<Opportunity> recommendedFor(final Student s) {
        Criteria c = new Criteria();
        c.eligibleFor = s;
        List<Opportunity> list = search(c);
        final Map<Integer, Integer> scores = new HashMap<Integer, Integer>();
        for (Opportunity o : list) scores.put(o.getId(), TextMatch.overlap(o.getRequiredSkills(), s.getTechnicalSkills()).size());
        List<Opportunity> out = new ArrayList<Opportunity>();
        for (Opportunity o : list) if (scores.get(o.getId()) > 0) out.add(o);
        Collections.sort(out, new Comparator<Opportunity>() {
            public int compare(Opportunity a, Opportunity b) { return scores.get(b.getId()) - scores.get(a.getId()); }
        });
        return out;
    }

    /** Returns null if the student meets the posting's requirements, otherwise the reason they do not. */
    public String eligibilityProblem(Student s, Opportunity o) {
        if (o.getMinimumGpa() > 0 && s.getGpa() < o.getMinimumGpa())
            return String.format("requires a minimum GPA of %.2f (yours: %.2f)", o.getMinimumGpa(), s.getGpa());
        if (!o.getEligibleMajors().isEmpty() && !TextMatch.anyMatch(o.getEligibleMajors(), s.getMajor()))
            return "is limited to these majors: " + String.join(", ", o.getEligibleMajors());
        return null;
    }

    public String employerName(int employerId) {
        Employer e = data.employers.get(employerId);
        return e == null ? "(unknown employer)" : e.getName();
    }

    private static boolean notBlank(String s) { return s != null && !s.trim().isEmpty(); }
}
