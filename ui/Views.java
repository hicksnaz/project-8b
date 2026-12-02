package careerhub.ui;

import careerhub.model.*;
import careerhub.service.CareerHub;
import careerhub.service.Fmt;
import careerhub.service.MentorshipService;

import java.util.List;

/** Shared table and detail views used by several role menus. */
public class Views {
    private final CareerHub hub;
    private final ConsoleIO io;

    public Views(CareerHub hub, ConsoleIO io) {
        this.hub = hub;
        this.io = io;
    }

    // ---------------------------------------------------------------- opportunities

    public void opportunityTable(List<Opportunity> list) {
        if (list.isEmpty()) { io.info("No postings found."); return; }
        io.println(String.format("%-4s %-10s %-32s %-20s %-14s %-10s %-7s", "ID", "Type", "Title", "Employer", "Location", "Deadline", "Status"));
        io.println(ConsoleIO.repeat('-', 103));
        for (Opportunity o : list) {
            io.println(String.format("%-4d %-10s %-32s %-20s %-14s %-10s %-7s", o.getId(), o.getType(), cut(o.getTitle(), 32),
                    cut(hub.opportunities.employerName(o.getEmployerId()), 20), cut(o.getLocation(), 14),
                    Fmt.date(o.getDeadline()), o.getStatus()));
        }
    }

    public void opportunityDetails(Opportunity o) {
        io.println(o.getType() + " #" + o.getId() + ": " + o.getTitle());
        io.println("  Employer       : " + hub.opportunities.employerName(o.getEmployerId()));
        io.println("  Description    : " + o.getDescription());
        io.println("  Location       : " + o.getLocation() + " (" + o.getWorkMode() + ")");
        io.println("  Compensation   : " + o.getCompensation());
        io.println("  Duration       : " + o.getDuration());
        io.println("  Required skills: " + (o.getRequiredSkills().isEmpty() ? "-" : String.join(", ", o.getRequiredSkills())));
        io.println("  Eligible majors: " + (o.getEligibleMajors().isEmpty() ? "All majors" : String.join(", ", o.getEligibleMajors())));
        io.println("  Minimum GPA    : " + (o.getMinimumGpa() > 0 ? String.format("%.2f", o.getMinimumGpa()) : "None"));
        io.println("  Openings       : " + o.getOpenings());
        io.println("  Posted / Due   : " + Fmt.date(o.getPostedDate()) + " / " + Fmt.date(o.getDeadline()));
        io.println("  Status         : " + o.getStatus());
    }

    // ---------------------------------------------------------------- applications

    public void applicationTable(List<Application> list, boolean showStudent) {
        if (list.isEmpty()) { io.info("No applications."); return; }
        io.println(String.format("%-4s %-20s %-30s %-20s %-16s %-13s", "ID", showStudent ? "Student" : "Employer",
                "Posting", showStudent ? "Employer" : "Type", "Submitted", "Status"));
        io.println(ConsoleIO.repeat('-', 108));
        for (Application a : list) {
            Opportunity o = hub.opportunities.getOpportunity(a.getOpportunityId());
            String employer = hub.opportunities.employerName(o.getEmployerId());
            String col2 = showStudent ? hub.auth.getUser(a.getStudentId()).getFullName() : employer;
            String col4 = showStudent ? employer : o.getType().toString();
            io.println(String.format("%-4d %-20s %-30s %-20s %-16s %-13s", a.getId(), cut(col2, 20), cut(o.getTitle(), 30),
                    cut(col4, 20), Fmt.dateTime(a.getSubmittedAt()), a.getStatus()));
        }
    }

    public void applicationHistory(Application a) {
        Opportunity o = hub.opportunities.getOpportunity(a.getOpportunityId());
        io.println("Application #" + a.getId() + " - " + hub.auth.getUser(a.getStudentId()).getFullName()
                + " -> " + o.getTitle() + " (" + hub.opportunities.employerName(o.getEmployerId()) + ")");
        io.println("  Current status: " + a.getStatus());
        if (!a.getCoverLetter().isEmpty()) io.println("  Cover note    : " + a.getCoverLetter());
        io.println("  History:");
        for (Application.StatusChange c : a.getHistory()) {
            io.println(String.format("    %s  %-13s by %-18s %s", Fmt.dateTime(c.getWhen()), c.getStatus(),
                    cut(c.getChangedBy(), 18), c.getNote()));
        }
    }

    // ---------------------------------------------------------------- events

    public void eventTable(List<CareerEvent> list) {
        if (list.isEmpty()) { io.info("No events."); return; }
        io.println(String.format("%-4s %-12s %-40s %-16s %-22s %-10s %s", "ID", "Type", "Title", "Starts", "Location", "Status", "Seats"));
        io.println(ConsoleIO.repeat('-', 118));
        for (CareerEvent e : list) {
            int seats = hub.events.seatsRemaining(e.getId());
            io.println(String.format("%-4d %-12s %-40s %-16s %-22s %-10s %s", e.getId(), e.getTypeName(), cut(e.getTitle(), 40),
                    Fmt.dateTime(e.getStart()), cut(e.getLocation(), 22), e.getStatus(),
                    seats <= 0 ? "FULL" : seats + "/" + e.getCapacity() + " left"));
        }
    }

    public void eventDetails(CareerEvent e) {
        io.println(e.getTypeName() + " #" + e.getId() + ": " + e.getTitle());
        io.println("  Description    : " + e.getDescription());
        io.println("  When           : " + Fmt.dateTime(e.getStart()) + " to " + Fmt.dateTime(e.getEnd()));
        io.println("  Where          : " + e.getLocation());
        io.println("  Capacity       : " + hub.events.activeRegistrationCount(e.getId()) + " registered / " + e.getCapacity());
        io.println("  Status         : " + e.getStatus());
        io.println(e.formatSpecificDetails());
        if (e instanceof CareerFair) {
            for (Integer id : ((CareerFair) e).getParticipatingEmployerIds())
                io.println("     - " + hub.opportunities.employerName(id));
        }
    }

    public void registrationList(int eventId) {
        List<EventRegistration> regs = hub.events.activeRegistrations(eventId);
        if (regs.isEmpty()) { io.info("Nobody is registered yet."); return; }
        io.println(String.format("%-6s %-22s %-22s %-16s %s", "Stu.ID", "Student", "Major", "Registered", "Attendance"));
        for (EventRegistration r : regs) {
            Student s = hub.auth.getStudent(r.getStudentId());
            io.println(String.format("%-6d %-22s %-22s %-16s %s", s.getId(), cut(s.getFullName(), 22), cut(s.getMajor(), 22),
                    Fmt.dateTime(r.getRegisteredAt()), r.getAttendance()));
        }
    }

    public void studentEventHistory(int studentId) {
        List<EventRegistration> regs = hub.events.registrationsForStudent(studentId);
        if (regs.isEmpty()) { io.info("No event registrations."); return; }
        io.println(String.format("%-5s %-12s %-40s %-16s %-11s %s", "Event", "Type", "Title", "Starts", "Reg.", "Attendance"));
        for (EventRegistration r : regs) {
            CareerEvent e = hub.events.getEvent(r.getEventId());
            String attendance = r.isActive() ? r.getAttendance().toString() : "-";
            if (e.getStatus() == CareerEvent.Status.CANCELLED) attendance = "EVENT CANCELLED";
            io.println(String.format("%-5d %-12s %-40s %-16s %-11s %s", e.getId(), e.getTypeName(), cut(e.getTitle(), 40),
                    Fmt.dateTime(e.getStart()), r.getStatus(), attendance));
        }
    }

    // ---------------------------------------------------------------- mentorship

    public void matchTable(List<MentorshipService.MatchResult> matches) {
        if (matches.isEmpty()) { io.info("No available mentors match these interests and skills yet."); return; }
        io.println(String.format("%-4s %-18s %-26s %-20s %5s  %s", "ID", "Mentor", "Title", "Company", "Match", "Why"));
        io.println(ConsoleIO.repeat('-', 110));
        for (MentorshipService.MatchResult r : matches) {
            StringBuilder why = new StringBuilder();
            if (!r.sharedInterests.isEmpty()) why.append("interests: ").append(String.join(", ", r.sharedInterests));
            if (!r.sharedSkills.isEmpty()) {
                if (why.length() > 0) why.append("; ");
                why.append("skills: ").append(String.join(", ", r.sharedSkills));
            }
            io.println(String.format("%-4d %-18s %-26s %-20s %4d%%  %s", r.mentor.getId(), cut(r.mentor.getFullName(), 18),
                    cut(r.mentor.getJobTitle(), 26), cut(r.mentor.getCompany(), 20), r.score, why));
        }
    }

    public void requestTable(List<MentorshipRequest> list) {
        if (list.isEmpty()) { io.info("No mentorship requests."); return; }
        io.println(String.format("%-4s %-20s %-20s %-16s %-10s %s", "ID", "Student", "Mentor", "Requested", "Status", "Goals"));
        io.println(ConsoleIO.repeat('-', 110));
        for (MentorshipRequest r : list) {
            io.println(String.format("%-4d %-20s %-20s %-16s %-10s %s", r.getId(),
                    cut(hub.auth.getUser(r.getStudentId()).getFullName(), 20), cut(hub.auth.getUser(r.getMentorId()).getFullName(), 20),
                    Fmt.dateTime(r.getRequestedAt()), r.getStatus(), cut(r.getGoals(), 40)));
            if (!r.getMentorResponse().isEmpty()) io.println("       Response: " + r.getMentorResponse());
        }
    }

    public void assignmentTable(List<MentorshipAssignment> list) {
        if (list.isEmpty()) { io.info("No mentorship assignments."); return; }
        io.println(String.format("%-4s %-20s %-20s %-26s %-10s %-10s %5s %s", "ID", "Student", "Mentor", "Program", "Started", "Status", "Match", "Sessions"));
        io.println(ConsoleIO.repeat('-', 116));
        for (MentorshipAssignment a : list) {
            String program = a.getProgramId() == null ? "(independent)" : hub.mentorship.getProgram(a.getProgramId()).getName();
            int done = 0;
            List<MentoringSession> sessions = hub.mentorship.sessionsForAssignment(a.getId());
            for (MentoringSession s : sessions) if (s.getStatus() == MentoringSession.Status.COMPLETED) done++;
            io.println(String.format("%-4d %-20s %-20s %-26s %-10s %-10s %4d%% %d done / %d total", a.getId(),
                    cut(hub.auth.getUser(a.getStudentId()).getFullName(), 20), cut(hub.auth.getUser(a.getMentorId()).getFullName(), 20),
                    cut(program, 26), Fmt.date(a.getStartDate()), a.getStatus(), a.getMatchScore(), done, sessions.size()));
        }
    }

    public void sessionTable(List<MentoringSession> list) {
        if (list.isEmpty()) { io.info("No mentoring sessions."); return; }
        io.println(String.format("%-4s %-16s %4s %-11s %-20s %-20s %-10s %s", "ID", "When", "Min", "Format", "Mentor", "Student", "Status", "Topic"));
        io.println(ConsoleIO.repeat('-', 116));
        for (MentoringSession s : list) {
            MentorshipAssignment a = hub.mentorship.getAssignment(s.getAssignmentId());
            io.println(String.format("%-4d %-16s %4d %-11s %-20s %-20s %-10s %s", s.getId(), Fmt.dateTime(s.getScheduledAt()),
                    s.getDurationMinutes(), cut(s.getFormat(), 11), cut(hub.auth.getUser(a.getMentorId()).getFullName(), 20),
                    cut(hub.auth.getUser(a.getStudentId()).getFullName(), 20), s.getStatus(), s.getTopic()));
            if (!s.getNotes().isEmpty()) io.println("       Notes  : " + s.getNotes());
            if (!s.getActionItems().isEmpty()) io.println("       Actions: " + s.getActionItems());
        }
    }

    public void mentorTable(List<Mentor> mentors) {
        if (mentors.isEmpty()) { io.info("No mentors registered."); return; }
        io.println(String.format("%-4s %-18s %-26s %-20s %-6s %-9s %s", "ID", "Name", "Title", "Company", "Alumni", "Mentees", "Career areas"));
        io.println(ConsoleIO.repeat('-', 110));
        for (Mentor m : mentors) {
            io.println(String.format("%-4d %-18s %-26s %-20s %-6s %-9s %s", m.getId(), cut(m.getFullName(), 18),
                    cut(m.getJobTitle(), 26), cut(m.getCompany(), 20), m.isAlumnus() ? "Yes" : "No",
                    hub.mentorship.activeMenteeCount(m.getId()) + "/" + m.getMaxMentees()
                            + (hub.mentorship.isAvailable(m) ? "" : "*"),
                    String.join(", ", m.getCareerAreas())));
        }
        io.info("* = not currently available for new mentees");
    }

    public void studentTable(List<Student> students) {
        io.println(String.format("%-4s %-20s %-8s %-22s %5s %-10s %s", "ID", "Name", "Number", "Major", "GPA", "Grad.", "Profile"));
        io.println(ConsoleIO.repeat('-', 88));
        for (Student s : students) {
            io.println(String.format("%-4d %-20s %-8s %-22s %5s %-10s %s", s.getId(), cut(s.getFullName(), 20), s.getStudentNumber(),
                    cut(s.getMajor(), 22), s.getGpa() > 0 ? String.format("%.2f", s.getGpa()) : "-",
                    Fmt.date(s.getExpectedGraduation()), s.isProfileComplete() ? "Complete" : "Incomplete"));
        }
    }

    public static String cut(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 1) + "~";
    }
}
