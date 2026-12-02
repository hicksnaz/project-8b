package careerhub.service;

import careerhub.model.*;

import java.util.*;

/** Internship and job applications, status tracking and application history. */
public class ApplicationService {
    private final DataStore data;
    private final TimeProvider time;
    private final OpportunityService opportunities;

    public ApplicationService(DataStore data, TimeProvider time, OpportunityService opportunities) {
        this.data = data;
        this.time = time;
        this.opportunities = opportunities;
    }

    public Application submit(Student student, int opportunityId, String coverLetter) {
        Opportunity o = opportunities.getOpportunity(opportunityId);
        if (!student.isProfileComplete())
            throw new BusinessRuleException("Complete your profile (major, GPA, graduation date, skills, interests) before applying.");
        if (!o.isAcceptingApplications(time.today()))
            throw new BusinessRuleException("This posting is no longer accepting applications.");
        String problem = opportunities.eligibilityProblem(student, o);
        if (problem != null) throw new BusinessRuleException("Not eligible: this posting " + problem + ".");
        for (Application a : data.applications.values()) {
            if (a.getStudentId() == student.getId() && a.getOpportunityId() == opportunityId
                    && a.getStatus() != Application.Status.WITHDRAWN)
                throw new BusinessRuleException("You have already applied to this posting (application #" + a.getId() + ").");
        }
        Application app = new Application(data.nextId("application"), student.getId(), opportunityId, time.now(),
                coverLetter == null ? "" : coverLetter, student.getFullName());
        data.applications.put(app.getId(), app);
        return app;
    }

    public void withdraw(Student student, int applicationId, String reason) {
        Application a = get(applicationId);
        if (a.getStudentId() != student.getId()) throw new BusinessRuleException("That application does not belong to you.");
        if (a.getStatus().isFinal()) throw new BusinessRuleException("Application is already " + a.getStatus() + ".");
        a.changeStatus(Application.Status.WITHDRAWN, time.now(), student.getFullName(),
                reason == null || reason.trim().isEmpty() ? "Withdrawn by student" : reason);
    }

    /** Coordinator moves an application through the hiring pipeline. */
    public void updateStatus(User coordinator, int applicationId, Application.Status newStatus, String note) {
        Application a = get(applicationId);
        if (a.getStatus().isFinal())
            throw new BusinessRuleException("Application is " + a.getStatus() + " and can no longer be changed.");
        if (newStatus == Application.Status.SUBMITTED || newStatus == Application.Status.WITHDRAWN)
            throw new BusinessRuleException("Status " + newStatus + " cannot be set by a coordinator.");
        if (newStatus == a.getStatus()) throw new BusinessRuleException("Application is already " + newStatus + ".");
        a.changeStatus(newStatus, time.now(), coordinator.getFullName(), note == null ? "" : note);

        // When every opening is filled, mark the posting as FILLED so no further applications come in.
        if (newStatus == Application.Status.ACCEPTED) {
            Opportunity o = opportunities.getOpportunity(a.getOpportunityId());
            int accepted = 0;
            for (Application other : forOpportunity(o.getId())) if (other.getStatus() == Application.Status.ACCEPTED) accepted++;
            if (accepted >= o.getOpenings()) o.setStatus(Opportunity.Status.FILLED);
        }
    }

    public Application get(int id) {
        Application a = data.applications.get(id);
        if (a == null) throw new BusinessRuleException("No application with id " + id + ".");
        return a;
    }

    public List<Application> forStudent(int studentId) {
        List<Application> out = new ArrayList<Application>();
        for (Application a : data.applications.values()) if (a.getStudentId() == studentId) out.add(a);
        return newestFirst(out);
    }

    public List<Application> forOpportunity(int opportunityId) {
        List<Application> out = new ArrayList<Application>();
        for (Application a : data.applications.values()) if (a.getOpportunityId() == opportunityId) out.add(a);
        return out;
    }

    public List<Application> all() { return newestFirst(new ArrayList<Application>(data.applications.values())); }

    public Map<Application.Status, Integer> countByStatus() {
        Map<Application.Status, Integer> m = new EnumMap<Application.Status, Integer>(Application.Status.class);
        for (Application.Status s : Application.Status.values()) m.put(s, 0);
        for (Application a : data.applications.values()) m.put(a.getStatus(), m.get(a.getStatus()) + 1);
        return m;
    }

    private static List<Application> newestFirst(List<Application> list) {
        Collections.sort(list, new Comparator<Application>() {
            public int compare(Application a, Application b) { return b.getSubmittedAt().compareTo(a.getSubmittedAt()); }
        });
        return list;
    }
}
