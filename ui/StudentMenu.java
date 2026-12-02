package careerhub.ui;

import careerhub.model.*;
import careerhub.service.CareerHub;
import careerhub.service.MentorshipService;
import careerhub.service.OpportunityService;

import java.util.List;

/** Everything a student can do. */
public class StudentMenu extends RoleMenu {
    private final Student me;

    public StudentMenu(CareerHub hub, ConsoleIO io, Student me) {
        super(hub, io);
        this.me = me;
    }

    @Override
    protected String title() { return "Student Menu - " + me.getFullName(); }

    @Override
    protected String[] options() {
        return new String[] {
            "View my professional profile",
            "Edit my profile (major, GPA, skills, interests, resume, graduation)",
            "Search internships and jobs",
            "Recommended postings for my skills",
            "Apply to an internship or job",
            "Track my applications",
            "Career fairs and workshops",
            "Mentorship",
            "Change password"
        };
    }

    @Override
    protected void handle(int choice) {
        switch (choice) {
            case 1: viewProfile(); break;
            case 2: editProfile(); break;
            case 3: search(); break;
            case 4: recommended(); break;
            case 5: apply(); break;
            case 6: applications(); break;
            case 7: events(); break;
            case 8: mentorship(); break;
            case 9: changePassword(me); break;
            default: break;
        }
    }

    @Override
    public void run() {
        if (!me.isProfileComplete())
            io.info("Tip: your profile is incomplete. Complete it (option 2) before applying to postings.");
        super.run();
    }

    // ================================================================ profile

    private void viewProfile() {
        io.header("My Professional Profile");
        io.println(me.formatProfile());
    }

    private void editProfile() {
        submenu("Edit Profile", new String[] {
            "Contact info and headline",
            "Academic major and GPA",
            "Expected graduation date",
            "Technical skills",
            "Career interests",
            "Resume information"
        }, new ChoiceHandler() {
            public void handle(int c) {
                switch (c) {
                    case 1:
                        me.setFullName(io.edit("Full name", me.getFullName()));
                        me.setEmail(io.edit("Email", me.getEmail()));
                        me.setPhone(io.edit("Phone", me.getPhone()));
                        me.setHeadline(io.edit("Professional headline", me.getHeadline()));
                        break;
                    case 2:
                        me.setMajor(io.edit("Academic major", me.getMajor()));
                        me.setGpa(io.editDecimal("GPA (0.0-4.0)", me.getGpa(), 0.0, 4.0));
                        break;
                    case 3:
                        me.setExpectedGraduation(io.editDate("Expected graduation date", me.getExpectedGraduation()));
                        break;
                    case 4:
                        io.editList("Technical skills (e.g. Java, Python, SQL)", me.getTechnicalSkills());
                        break;
                    case 5:
                        io.editList("Career interests (e.g. Software Engineering, Data Science)", me.getCareerInterests());
                        break;
                    case 6:
                        editResume();
                        break;
                    default: break;
                }
                io.success("Profile updated." + (me.isProfileComplete() ? "" : " (Profile still incomplete.)"));
            }
        });
    }

    private void editResume() {
        Resume r = me.getResume();
        r.setSummary(io.edit("Professional summary", r.getSummary()));
        r.setEducation(io.edit("Education", r.getEducation()));
        io.editList("Work experience entries", r.getExperience());
        io.editList("Projects", r.getProjects());
        io.editList("Certifications", r.getCertifications());
        r.setResumeLink(io.edit("Link to full resume (URL or file name)", r.getResumeLink()));
    }

    // ================================================================ postings & applications

    private void search() {
        io.header("Search Internships and Jobs");
        OpportunityService.Criteria c = new OpportunityService.Criteria();
        io.println("  1. Internships   2. Jobs   3. Both");
        int t = io.integer("Type", 1, 3);
        c.type = t == 1 ? Opportunity.Type.INTERNSHIP : t == 2 ? Opportunity.Type.JOB : null;
        c.keyword = io.line("Keyword (title, employer, description) - Enter for any");
        c.skill = io.line("Required skill - Enter for any");
        c.location = io.line("Location or work mode (e.g. Boston, Remote) - Enter for any");
        if (io.yesNo("Only show postings I'm eligible for (GPA/major)?")) c.eligibleFor = me;
        List<Opportunity> results = hub.opportunities.search(c);
        io.println();
        io.println(results.size() + " open posting(s) found:");
        views.opportunityTable(results);
        offerDetailsAndApply();
    }

    private void recommended() {
        io.header("Recommended For You");
        if (me.getTechnicalSkills().isEmpty()) { io.info("Add technical skills to your profile to get recommendations."); return; }
        views.opportunityTable(hub.opportunities.recommendedFor(me));
        offerDetailsAndApply();
    }

    private void offerDetailsAndApply() {
        while (true) {
            int id = io.id("Enter a posting ID to view details");
            if (id < 0) return;
            Opportunity o = hub.opportunities.getOpportunity(id);
            io.println();
            views.opportunityDetails(o);
            String problem = hub.opportunities.eligibilityProblem(me, o);
            if (problem != null) io.info("Note: this posting " + problem + ".");
            else if (o.isAcceptingApplications(hub.time().today()) && io.yesNo("Apply now?")) submitApplication(o);
        }
    }

    private void apply() {
        io.header("Apply");
        int id = io.id("Posting ID");
        if (id < 0) return;
        Opportunity o = hub.opportunities.getOpportunity(id);
        views.opportunityDetails(o);
        submitApplication(o);
    }

    private void submitApplication(Opportunity o) {
        String cover = io.line("Short cover note to the employer (optional)");
        Application a = hub.applications.submit(me, o.getId(), cover);
        io.success("Application #" + a.getId() + " submitted to " + hub.opportunities.employerName(o.getEmployerId()) + ".");
    }

    private void applications() {
        submenu("My Applications", new String[] {
            "List my applications and their status",
            "View an application's full history",
            "Withdraw an application"
        }, new ChoiceHandler() {
            public void handle(int c) {
                if (c == 1) {
                    views.applicationTable(hub.applications.forStudent(me.getId()), false);
                } else if (c == 2) {
                    int id = io.id("Application ID");
                    if (id < 0) return;
                    Application a = hub.applications.get(id);
                    if (a.getStudentId() != me.getId()) { io.error("That application does not belong to you."); return; }
                    views.applicationHistory(a);
                } else {
                    int id = io.id("Application ID to withdraw");
                    if (id < 0) return;
                    if (!io.yesNo("Withdraw application #" + id + "? This cannot be undone")) return;
                    hub.applications.withdraw(me, id, io.line("Reason (optional)"));
                    io.success("Application withdrawn.");
                }
            }
        });
    }

    // ================================================================ events

    private void events() {
        submenu("Career Fairs and Workshops", new String[] {
            "Browse upcoming events",
            "View event details",
            "Register for an event",
            "Cancel a registration",
            "My registrations and attendance"
        }, new ChoiceHandler() {
            public void handle(int c) {
                switch (c) {
                    case 1: views.eventTable(hub.events.upcomingEvents()); break;
                    case 2: {
                        int id = io.id("Event ID");
                        if (id >= 0) views.eventDetails(hub.events.getEvent(id));
                        break;
                    }
                    case 3: {
                        int id = io.id("Event ID to register for");
                        if (id < 0) return;
                        hub.events.register(me, id);
                        io.success("Registered for \"" + hub.events.getEvent(id).getTitle() + "\". Seats left: "
                                + hub.events.seatsRemaining(id));
                        break;
                    }
                    case 4: {
                        int id = io.id("Event ID");
                        if (id < 0) return;
                        hub.events.cancelRegistration(me, id);
                        io.success("Registration cancelled; your seat has been released.");
                        break;
                    }
                    case 5: views.studentEventHistory(me.getId()); break;
                    default: break;
                }
            }
        });
    }

    // ================================================================ mentorship

    private void mentorship() {
        submenu("Mentorship", new String[] {
            "Find mentors matched to my interests and skills",
            "Browse all mentors",
            "View a mentor's profile",
            "Request mentorship",
            "My mentorship requests",
            "Withdraw a pending request",
            "My mentors and mentoring sessions"
        }, new ChoiceHandler() {
            public void handle(int c) {
                switch (c) {
                    case 1: {
                        if (me.getCareerInterests().isEmpty() && me.getTechnicalSkills().isEmpty()) {
                            io.info("Add career interests and skills to your profile to get matches.");
                            return;
                        }
                        List<MentorshipService.MatchResult> matches = hub.mentorship.findMatches(me);
                        views.matchTable(matches);
                        if (!matches.isEmpty() && io.yesNo("Send a request to one of these mentors?")) sendRequest();
                        break;
                    }
                    case 2: views.mentorTable(hub.auth.mentors()); break;
                    case 3: {
                        int id = io.id("Mentor ID");
                        if (id >= 0) io.println(hub.auth.getMentor(id).formatProfile());
                        break;
                    }
                    case 4: sendRequest(); break;
                    case 5: views.requestTable(hub.mentorship.requestsForStudent(me.getId())); break;
                    case 6: {
                        int id = io.id("Request ID");
                        if (id < 0) return;
                        hub.mentorship.withdrawRequest(me, id);
                        io.success("Request withdrawn.");
                        break;
                    }
                    case 7:
                        views.assignmentTable(hub.mentorship.assignmentsForStudent(me.getId()));
                        io.println();
                        views.sessionTable(hub.mentorship.sessionsForStudent(me.getId()));
                        break;
                    default: break;
                }
            }
        });
    }

    private void sendRequest() {
        int mentorId = io.id("Mentor ID");
        if (mentorId < 0) return;
        Mentor m = hub.auth.getMentor(mentorId);
        Integer programId = null;
        List<MentorshipProgram> programs = hub.mentorship.activePrograms();
        if (!programs.isEmpty()) {
            io.println("Active mentorship programs:");
            for (MentorshipProgram p : programs) io.println("  " + p);
            int pid = io.id("Program ID to request under (0 for an independent request)");
            if (pid > 0) programId = pid;
        }
        String goals = io.text("What would you like help with? (your goals)");
        MentorshipRequest r = hub.mentorship.request(me, m.getId(), programId, goals);
        io.success("Request #" + r.getId() + " sent to " + m.getFullName() + ". You'll see their reply under 'My mentorship requests'.");
    }
}
