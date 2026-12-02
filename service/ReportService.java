package careerhub.service;

import careerhub.model.*;

import java.util.Map;

/** Monitoring reports for Career Services and system statistics for administrators. */
public class ReportService {
    private final DataStore data;
    private final AuthService auth;
    private final ApplicationService applications;
    private final EventService events;
    private final MentorshipService mentorship;

    public ReportService(DataStore data, AuthService auth, ApplicationService applications, EventService events,
                         MentorshipService mentorship) {
        this.data = data;
        this.auth = auth;
        this.applications = applications;
        this.events = events;
        this.mentorship = mentorship;
    }

    /** One row per student: applications, event participation and mentorship activity. */
    public String studentParticipationReport() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-4s %-20s %-22s %5s %6s %5s %5s %6s %-8s %5s%n",
                "ID", "Student", "Major", "Apps", "Active", "Regs", "Att.", "NoShow", "Mentor", "Sess."));
        sb.append(repeat('-', 98)).append('\n');
        for (Student s : auth.students()) {
            int apps = 0, activeApps = 0;
            for (Application a : applications.forStudent(s.getId())) {
                apps++;
                if (!a.getStatus().isFinal()) activeApps++;
            }
            int[] p = events.participationSummary(s.getId());
            boolean hasMentor = !mentorship.activeAssignmentsForStudent(s.getId()).isEmpty();
            int completedSessions = 0;
            for (MentoringSession ms : mentorship.sessionsForStudent(s.getId()))
                if (ms.getStatus() == MentoringSession.Status.COMPLETED) completedSessions++;
            sb.append(String.format("%-4d %-20s %-22s %5d %6d %5d %5d %6d %-8s %5d%n", s.getId(), cut(s.getFullName(), 20),
                    cut(s.getMajor(), 22), apps, activeApps, p[0], p[1], p[2], hasMentor ? "Yes" : "No", completedSessions));
        }
        sb.append("Apps = all applications, Active = still in progress, Regs = active event registrations,\n")
          .append("Att./NoShow = recorded attendance, Sess. = completed mentoring sessions.");
        return sb.toString();
    }

    public String eventParticipationReport() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-4s %-12s %-34s %-16s %-10s %9s %6s %6s%n",
                "ID", "Type", "Title", "Date", "Status", "Reg/Cap", "Att.", "Rate"));
        sb.append(repeat('-', 104)).append('\n');
        for (CareerEvent e : events.allEvents()) {
            int reg = events.activeRegistrationCount(e.getId());
            int att = 0;
            for (EventRegistration r : events.activeRegistrations(e.getId()))
                if (r.getAttendance() == EventRegistration.Attendance.ATTENDED) att++;
            String rate = (e.getStatus() == CareerEvent.Status.COMPLETED && reg > 0) ? (100 * att / reg) + "%" : "-";
            sb.append(String.format("%-4d %-12s %-34s %-16s %-10s %4d/%-4d %6d %6s%n", e.getId(), e.getTypeName(),
                    cut(e.getTitle(), 34), Fmt.dateTime(e.getStart()), e.getStatus(), reg, e.getCapacity(), att, rate));
        }
        return sb.toString();
    }

    public String applicationSummary() {
        StringBuilder sb = new StringBuilder("Applications by status:\n");
        for (Map.Entry<Application.Status, Integer> e : applications.countByStatus().entrySet())
            sb.append(String.format("  %-13s %d%n", e.getKey(), e.getValue()));
        sb.append(String.format("  %-13s %d", "TOTAL", data.applications.size()));
        return sb.toString();
    }

    public String mentorshipSummary() {
        int active = 0, closed = 0, pending = 0, completedSessions = 0, scheduled = 0;
        for (MentorshipAssignment a : data.assignments.values()) { if (a.isActive()) active++; else closed++; }
        for (MentorshipRequest r : data.requests.values()) if (r.getStatus() == MentorshipRequest.Status.PENDING) pending++;
        for (MentoringSession s : data.sessions.values()) {
            if (s.getStatus() == MentoringSession.Status.COMPLETED) completedSessions++;
            if (s.getStatus() == MentoringSession.Status.SCHEDULED) scheduled++;
        }
        return "Mentorship overview:\n"
             + "  Mentors registered      : " + auth.mentors().size() + "\n"
             + "  Pending requests        : " + pending + "\n"
             + "  Active mentorships      : " + active + "\n"
             + "  Closed mentorships      : " + closed + "\n"
             + "  Sessions scheduled      : " + scheduled + "\n"
             + "  Sessions completed      : " + completedSessions;
    }

    public String systemStatistics() {
        int[] byRole = new int[User.Role.values().length];
        for (User u : data.users.values()) byRole[u.getRole().ordinal()]++;
        StringBuilder sb = new StringBuilder("System statistics\n");
        for (User.Role r : User.Role.values()) sb.append(String.format("  %-24s %d%n", "Users - " + r, byRole[r.ordinal()]));
        sb.append(String.format("  %-24s %d%n", "Employers", data.employers.size()));
        sb.append(String.format("  %-24s %d%n", "Postings", data.opportunities.size()));
        sb.append(String.format("  %-24s %d%n", "Applications", data.applications.size()));
        sb.append(String.format("  %-24s %d%n", "Career events", data.events.size()));
        sb.append(String.format("  %-24s %d%n", "Event registrations", data.registrations.size()));
        sb.append(String.format("  %-24s %d%n", "Mentorship programs", data.programs.size()));
        sb.append(String.format("  %-24s %d%n", "Mentorship requests", data.requests.size()));
        sb.append(String.format("  %-24s %d%n", "Mentorship assignments", data.assignments.size()));
        sb.append(String.format("  %-24s %d", "Mentoring sessions", data.sessions.size()));
        return sb.toString();
    }

    static String cut(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 1) + "~";
    }

    static String repeat(char c, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(c);
        return sb.toString();
    }
}
