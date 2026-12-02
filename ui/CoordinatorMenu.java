package careerhub.ui;

import careerhub.model.*;
import careerhub.service.CareerHub;
import careerhub.service.Fmt;
import careerhub.service.MentorshipService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Everything a Career Services Coordinator can do. */
public class CoordinatorMenu extends RoleMenu {
    private final CareerCoordinator me;

    public CoordinatorMenu(CareerHub hub, ConsoleIO io, CareerCoordinator me) {
        super(hub, io);
        this.me = me;
    }

    @Override
    protected String title() { return "Career Services Coordinator - " + me.getFullName(); }

    @Override
    protected String[] options() {
        return new String[] {
            "Employers",
            "Internship opportunities",
            "Job postings",
            "Applications",
            "Career fairs and workshops",
            "Mentorship programs",
            "Mentor matching and mentorship records",
            "Monitor student participation (reports)",
            "Change password"
        };
    }

    @Override
    protected void handle(int choice) {
        switch (choice) {
            case 1: employers(); break;
            case 2: postings(Opportunity.Type.INTERNSHIP); break;
            case 3: postings(Opportunity.Type.JOB); break;
            case 4: applications(); break;
            case 5: events(); break;
            case 6: programs(); break;
            case 7: matching(); break;
            case 8: reports(); break;
            case 9: changePassword(me); break;
            default: break;
        }
    }

    // ================================================================ employers

    private void employers() {
        submenu("Employers", new String[] {
            "List employers", "View employer details and postings", "Add employer", "Edit employer", "Remove employer"
        }, new ChoiceHandler() {
            public void handle(int c) {
                switch (c) {
                    case 1: listEmployers(); break;
                    case 2: {
                        int id = io.id("Employer ID");
                        if (id < 0) return;
                        io.println(hub.opportunities.getEmployer(id).formatDetails());
                        io.println("Postings:");
                        List<Opportunity> list = new java.util.ArrayList<Opportunity>();
                        for (Opportunity o : hub.opportunities.all(null)) if (o.getEmployerId() == id) list.add(o);
                        views.opportunityTable(list);
                        break;
                    }
                    case 3: {
                        Employer e = hub.opportunities.addEmployer(io.text("Company name"), io.text("Industry"),
                                io.text("Location"), io.line("Website"), io.line("Recruiter / contact name"),
                                io.line("Contact email"), io.line("Short description"));
                        io.success("Employer #" + e.getId() + " added.");
                        break;
                    }
                    case 4: {
                        int id = io.id("Employer ID");
                        if (id < 0) return;
                        Employer e = hub.opportunities.getEmployer(id);
                        io.info("Press Enter to keep the current value.");
                        e.setName(io.edit("Company name", e.getName()));
                        e.setIndustry(io.edit("Industry", e.getIndustry()));
                        e.setLocation(io.edit("Location", e.getLocation()));
                        e.setWebsite(io.edit("Website", e.getWebsite()));
                        e.setContactName(io.edit("Contact name", e.getContactName()));
                        e.setContactEmail(io.edit("Contact email", e.getContactEmail()));
                        e.setDescription(io.edit("Description", e.getDescription()));
                        io.success("Employer updated.");
                        break;
                    }
                    case 5: {
                        int id = io.id("Employer ID");
                        if (id < 0) return;
                        hub.opportunities.removeEmployer(id);
                        io.success("Employer removed.");
                        break;
                    }
                    default: break;
                }
            }
        });
    }

    private void listEmployers() {
        List<Employer> list = hub.opportunities.employers();
        if (list.isEmpty()) { io.info("No employers yet."); return; }
        io.println(String.format("%-4s %-24s %-18s %s", "ID", "Name", "Industry", "Location"));
        for (Employer e : list) io.println(e.toString());
    }

    // ================================================================ postings

    private void postings(final Opportunity.Type type) {
        final String label = type == Opportunity.Type.INTERNSHIP ? "Internship" : "Job";
        submenu(label + " Postings", new String[] {
            "List all " + label.toLowerCase() + " postings",
            "View posting details and applicants",
            "Add a new " + label.toLowerCase() + " posting",
            "Edit posting details",
            "Close / reopen / mark as filled",
            "Extend application deadline"
        }, new ChoiceHandler() {
            public void handle(int c) {
                switch (c) {
                    case 1: views.opportunityTable(hub.opportunities.all(type)); break;
                    case 2: {
                        int id = io.id("Posting ID");
                        if (id < 0) return;
                        views.opportunityDetails(hub.opportunities.getOpportunity(id));
                        io.println("Applicants:");
                        views.applicationTable(hub.applications.forOpportunity(id), true);
                        break;
                    }
                    case 3: addPosting(type); break;
                    case 4: editPosting(); break;
                    case 5: {
                        int id = io.id("Posting ID");
                        if (id < 0) return;
                        Opportunity.Status st = io.choose("New status", Opportunity.Status.values());
                        hub.opportunities.setStatus(id, st);
                        io.success("Posting #" + id + " is now " + st + ".");
                        break;
                    }
                    case 6: {
                        int id = io.id("Posting ID");
                        if (id < 0) return;
                        hub.opportunities.extendDeadline(id, io.date("New deadline"));
                        io.success("Deadline updated.");
                        break;
                    }
                    default: break;
                }
            }
        });
    }

    private void addPosting(Opportunity.Type type) {
        listEmployers();
        if (hub.opportunities.employers().isEmpty()) { io.info("Add an employer first."); return; }
        int employerId = io.id("Employer ID");
        if (employerId < 0) return;
        hub.opportunities.getEmployer(employerId);
        String title = io.text("Title");
        String description = io.text("Description");
        String location = io.text("Location");
        io.println("  1. On-site   2. Remote   3. Hybrid");
        int m = io.integer("Work mode", 1, 3);
        String mode = m == 1 ? "On-site" : m == 2 ? "Remote" : "Hybrid";
        String pay = io.line("Compensation (e.g. $30/hour)");
        String duration = io.line(type == Opportunity.Type.INTERNSHIP ? "Duration / term (e.g. Summer, 12 weeks)" : "Employment type (e.g. Full-time)");
        double gpa = io.decimal("Minimum GPA (0 for none)", 0, 4.0);
        int openings = io.integer("Number of openings", 1, 1000);
        LocalDate deadline = io.date("Application deadline");
        List<String> skills = io.list("Required skills");
        List<String> majors = io.list("Eligible majors (Enter for all majors)");
        Opportunity o = hub.opportunities.addOpportunity(me, type, title, employerId, description, location, mode,
                pay, duration, gpa, openings, deadline, skills, majors);
        io.success(type + " posting #" + o.getId() + " published.");
    }

    private void editPosting() {
        int id = io.id("Posting ID");
        if (id < 0) return;
        Opportunity o = hub.opportunities.getOpportunity(id);
        io.info("Press Enter to keep the current value.");
        o.setTitle(io.edit("Title", o.getTitle()));
        o.setDescription(io.edit("Description", o.getDescription()));
        o.setLocation(io.edit("Location", o.getLocation()));
        o.setWorkMode(io.edit("Work mode", o.getWorkMode()));
        o.setCompensation(io.edit("Compensation", o.getCompensation()));
        o.setDuration(io.edit("Duration / employment type", o.getDuration()));
        o.setMinimumGpa(io.editDecimal("Minimum GPA", o.getMinimumGpa(), 0, 4.0));
        o.setOpenings(io.editInt("Openings", o.getOpenings(), 1, 1000));
        io.editList("Required skills", o.getRequiredSkills());
        io.editList("Eligible majors", o.getEligibleMajors());
        io.success("Posting updated.");
    }

    // ================================================================ applications

    private void applications() {
        submenu("Applications", new String[] {
            "List all applications",
            "List applications for one posting",
            "List one student's application history",
            "View application history",
            "Update application status"
        }, new ChoiceHandler() {
            public void handle(int c) {
                switch (c) {
                    case 1: views.applicationTable(hub.applications.all(), true); io.println(hub.reports.applicationSummary()); break;
                    case 2: {
                        int id = io.id("Posting ID");
                        if (id >= 0) views.applicationTable(hub.applications.forOpportunity(id), true);
                        break;
                    }
                    case 3: {
                        int id = io.id("Student ID");
                        if (id < 0) return;
                        hub.auth.getStudent(id);
                        views.applicationTable(hub.applications.forStudent(id), true);
                        break;
                    }
                    case 4: {
                        int id = io.id("Application ID");
                        if (id >= 0) views.applicationHistory(hub.applications.get(id));
                        break;
                    }
                    case 5: {
                        int id = io.id("Application ID");
                        if (id < 0) return;
                        views.applicationHistory(hub.applications.get(id));
                        Application.Status[] choices = {
                            Application.Status.UNDER_REVIEW, Application.Status.INTERVIEW, Application.Status.OFFERED,
                            Application.Status.ACCEPTED, Application.Status.REJECTED };
                        Application.Status st = io.choose("New status", choices);
                        hub.applications.updateStatus(me, id, st, io.line("Note (visible to the student)"));
                        io.success("Application #" + id + " is now " + st + ".");
                        break;
                    }
                    default: break;
                }
            }
        });
    }

    // ================================================================ events

    private void events() {
        submenu("Career Fairs and Workshops", new String[] {
            "List all events",
            "View event details and registrations",
            "Organize a career fair",
            "Organize a professional development workshop",
            "Add a participating employer to a career fair",
            "Change event capacity",
            "Record attendance",
            "Mark event completed",
            "Cancel event"
        }, new ChoiceHandler() {
            public void handle(int c) {
                switch (c) {
                    case 1: views.eventTable(hub.events.allEvents()); break;
                    case 2: {
                        int id = io.id("Event ID");
                        if (id < 0) return;
                        views.eventDetails(hub.events.getEvent(id));
                        io.println("Registered students:");
                        views.registrationList(id);
                        break;
                    }
                    case 3: createFair(); break;
                    case 4: createWorkshop(); break;
                    case 5: {
                        int id = io.id("Career fair ID");
                        if (id < 0) return;
                        listEmployers();
                        int eid = io.id("Employer ID");
                        if (eid < 0) return;
                        hub.events.addEmployerToFair(id, hub.opportunities.getEmployer(eid));
                        io.success("Employer added to the fair.");
                        break;
                    }
                    case 6: {
                        int id = io.id("Event ID");
                        if (id < 0) return;
                        CareerEvent e = hub.events.getEvent(id);
                        io.info("Currently " + hub.events.activeRegistrationCount(id) + " registered, capacity " + e.getCapacity());
                        hub.events.changeCapacity(id, io.integer("New capacity", 1, 100000));
                        io.success("Capacity updated.");
                        break;
                    }
                    case 7: recordAttendance(); break;
                    case 8: {
                        int id = io.id("Event ID");
                        if (id < 0) return;
                        hub.events.completeEvent(id);
                        io.success("Event completed. Unmarked registrants were recorded as NO_SHOW.");
                        break;
                    }
                    case 9: {
                        int id = io.id("Event ID");
                        if (id < 0 || !io.yesNo("Cancel this event for all registrants?")) return;
                        hub.events.cancelEvent(id);
                        io.success("Event cancelled.");
                        break;
                    }
                    default: break;
                }
            }
        });
    }

    private void createFair() {
        io.info("Current time: " + Fmt.dateTime(hub.time().now()));
        String title = io.text("Career fair title");
        String desc = io.text("Description");
        LocalDateTime start = io.dateTime("Starts");
        LocalDateTime end = io.dateTime("Ends");
        String loc = io.text("Location");
        int cap = io.integer("Capacity (max students)", 1, 100000);
        CareerFair f = hub.events.createCareerFair(me, title, desc, start, end, loc, cap);
        f.setDressCode(io.edit("Dress code", f.getDressCode()));
        io.success("Career fair #" + f.getId() + " created. Add employers with option 5.");
    }

    private void createWorkshop() {
        io.info("Current time: " + Fmt.dateTime(hub.time().now()));
        String title = io.text("Workshop title");
        String desc = io.text("Description");
        String topic = io.text("Topic (e.g. Resume writing, Interviewing, Networking)");
        String presenter = io.text("Presenter");
        LocalDateTime start = io.dateTime("Starts");
        LocalDateTime end = io.dateTime("Ends");
        String loc = io.text("Location");
        int cap = io.integer("Capacity (max students)", 1, 100000);
        List<String> skills = io.list("Skills covered");
        Workshop w = hub.events.createWorkshop(me, title, desc, start, end, loc, cap, presenter, topic, skills);
        io.success("Workshop #" + w.getId() + " created.");
    }

    private void recordAttendance() {
        int id = io.id("Event ID");
        if (id < 0) return;
        CareerEvent e = hub.events.getEvent(id);
        List<EventRegistration> regs = hub.events.activeRegistrations(id);
        if (regs.isEmpty()) { io.info("Nobody registered for this event."); return; }
        io.info("Recording attendance for \"" + e.getTitle() + "\"");
        for (EventRegistration r : regs) {
            Student s = hub.auth.getStudent(r.getStudentId());
            boolean attended = io.yesNo("  " + s.getFullName() + " [" + r.getAttendance() + "] attended?");
            hub.events.recordAttendance(id, s.getId(), attended);
        }
        io.success("Attendance saved.");
    }

    // ================================================================ mentorship programs

    private void programs() {
        submenu("Mentorship Programs", new String[] {
            "List programs",
            "View program details and participants",
            "Create a program",
            "Add a mentor to a program",
            "Activate / deactivate a program"
        }, new ChoiceHandler() {
            public void handle(int c) {
                switch (c) {
                    case 1: {
                        List<MentorshipProgram> list = hub.mentorship.programs();
                        if (list.isEmpty()) io.info("No programs yet.");
                        for (MentorshipProgram p : list)
                            io.println(p + "   participants " + hub.mentorship.programParticipantCount(p.getId()) + "/" + p.getMaxParticipants());
                        break;
                    }
                    case 2: {
                        int id = io.id("Program ID");
                        if (id < 0) return;
                        MentorshipProgram p = hub.mentorship.getProgram(id);
                        io.println(p.toString());
                        io.println("  " + p.getDescription());
                        io.println("  Focus areas: " + String.join(", ", p.getFocusAreas()));
                        io.println("  Mentors:");
                        for (Integer mid : p.getMentorIds()) io.println("    " + hub.auth.getMentor(mid).shortLabel());
                        io.println("  Pairings:");
                        List<MentorshipAssignment> list = new java.util.ArrayList<MentorshipAssignment>();
                        for (MentorshipAssignment a : hub.mentorship.allAssignments())
                            if (a.getProgramId() != null && a.getProgramId() == id) list.add(a);
                        views.assignmentTable(list);
                        break;
                    }
                    case 3: {
                        String name = io.text("Program name");
                        String desc = io.text("Description");
                        LocalDate start = io.date("Start date");
                        LocalDate end = io.date("End date");
                        int max = io.integer("Maximum participants", 1, 10000);
                        List<String> focus = io.list("Focus areas");
                        MentorshipProgram p = hub.mentorship.createProgram(me, name, desc, start, end, max, focus);
                        io.success("Program #" + p.getId() + " created.");
                        break;
                    }
                    case 4: {
                        int id = io.id("Program ID");
                        if (id < 0) return;
                        views.mentorTable(hub.auth.mentors());
                        int mid = io.id("Mentor ID");
                        if (mid < 0) return;
                        hub.mentorship.addMentorToProgram(id, mid);
                        io.success("Mentor added to the program.");
                        break;
                    }
                    case 5: {
                        int id = io.id("Program ID");
                        if (id < 0) return;
                        MentorshipProgram p = hub.mentorship.getProgram(id);
                        p.setActive(!p.isActive());
                        io.success("Program is now " + (p.isActive() ? "ACTIVE" : "inactive") + ".");
                        break;
                    }
                    default: break;
                }
            }
        });
    }

    // ================================================================ matching & records

    private void matching() {
        submenu("Mentor Matching and Mentorship Records", new String[] {
            "Suggested mentors for a student (match by interests and skills)",
            "Assign a mentor to a student",
            "Auto-match all unpaired students",
            "All mentorship assignments",
            "All mentorship requests",
            "All mentoring session records",
            "End a mentorship"
        }, new ChoiceHandler() {
            public void handle(int c) {
                switch (c) {
                    case 1: {
                        views.studentTable(hub.auth.students());
                        int id = io.id("Student ID");
                        if (id < 0) return;
                        Student s = hub.auth.getStudent(id);
                        io.info("Interests: " + String.join(", ", s.getCareerInterests()) + " | Skills: " + String.join(", ", s.getTechnicalSkills()));
                        views.matchTable(hub.mentorship.findMatches(s));
                        break;
                    }
                    case 2: {
                        int sid = io.id("Student ID");
                        if (sid < 0) return;
                        List<MentorshipService.MatchResult> matches = hub.mentorship.findMatches(hub.auth.getStudent(sid));
                        views.matchTable(matches);
                        int mid = io.id("Mentor ID");
                        if (mid < 0) return;
                        int pid = io.id("Program ID (0 for none)");
                        MentorshipAssignment a = hub.mentorship.assignDirectly(me, sid, mid, pid < 0 ? null : pid);
                        io.success("Mentorship #" + a.getId() + " created (match score " + a.getMatchScore() + "%).");
                        break;
                    }
                    case 3: {
                        int pid = io.id("Program ID to assign under (0 for none)");
                        io.info("Pairs each unpaired student (complete profile) with their best available mentor, if the score is at least "
                                + MentorshipService.MIN_AUTO_MATCH_SCORE + "%.");
                        if (!io.yesNo("Proceed?")) return;
                        List<MentorshipAssignment> made = hub.mentorship.autoMatch(me, pid < 0 ? null : pid);
                        io.success(made.size() + " new mentorship(s) created.");
                        views.assignmentTable(made);
                        break;
                    }
                    case 4: views.assignmentTable(hub.mentorship.allAssignments()); break;
                    case 5: views.requestTable(hub.mentorship.allRequests()); break;
                    case 6: views.sessionTable(hub.mentorship.allSessions()); break;
                    case 7: {
                        int id = io.id("Mentorship (assignment) ID");
                        if (id < 0) return;
                        io.println("  1. Completed   2. Ended early");
                        MentorshipAssignment.Status st = io.integer("Outcome", 1, 2) == 1
                                ? MentorshipAssignment.Status.COMPLETED : MentorshipAssignment.Status.ENDED;
                        hub.mentorship.endAssignment(id, st, io.line("Closing note"));
                        io.success("Mentorship closed.");
                        break;
                    }
                    default: break;
                }
            }
        });
    }

    // ================================================================ reports

    private void reports() {
        submenu("Student Participation and Application Monitoring", new String[] {
            "Student participation overview",
            "Event participation and attendance",
            "Application status summary",
            "Mentorship summary",
            "Full record for one student",
            "List students"
        }, new ChoiceHandler() {
            public void handle(int c) {
                switch (c) {
                    case 1: io.println(hub.reports.studentParticipationReport()); break;
                    case 2: io.println(hub.reports.eventParticipationReport()); break;
                    case 3: io.println(hub.reports.applicationSummary()); break;
                    case 4: io.println(hub.reports.mentorshipSummary()); break;
                    case 5: {
                        int id = io.id("Student ID");
                        if (id < 0) return;
                        Student s = hub.auth.getStudent(id);
                        io.header("Student record: " + s.getFullName());
                        io.println(s.formatProfile());
                        io.println("\nApplications:");
                        views.applicationTable(hub.applications.forStudent(id), false);
                        io.println("\nEvents:");
                        views.studentEventHistory(id);
                        io.println("\nMentorships:");
                        views.assignmentTable(hub.mentorship.assignmentsForStudent(id));
                        io.println("\nMentoring sessions:");
                        views.sessionTable(hub.mentorship.sessionsForStudent(id));
                        break;
                    }
                    case 6: views.studentTable(hub.auth.students()); break;
                    default: break;
                }
            }
        });
    }
}
