package careerhub.ui;

import careerhub.model.*;
import careerhub.service.CareerHub;
import careerhub.service.Fmt;

import java.time.LocalDateTime;
import java.util.List;

/** Everything an industry mentor can do. */
public class MentorMenu extends RoleMenu {
    private final Mentor me;

    public MentorMenu(CareerHub hub, ConsoleIO io, Mentor me) {
        super(hub, io);
        this.me = me;
    }

    @Override
    protected String title() { return "Mentor Menu - " + me.getFullName(); }

    @Override
    protected String[] options() {
        return new String[] {
            "View my professional profile",
            "Edit profile, experience and technical expertise",
            "Review mentorship requests (accept / decline)",
            "My mentees",
            "Schedule a mentoring session",
            "Record a session outcome",
            "Cancel a scheduled session",
            "My sessions",
            "Change password"
        };
    }

    @Override
    public void run() {
        int pending = hub.mentorship.requestsForMentor(me.getId(), true).size();
        if (pending > 0) io.info("You have " + pending + " pending mentorship request(s).");
        super.run();
    }

    @Override
    protected void handle(int choice) {
        switch (choice) {
            case 1: io.header("My Profile"); io.println(me.formatProfile()); break;
            case 2: editProfile(); break;
            case 3: reviewRequests(); break;
            case 4: mentees(); break;
            case 5: schedule(); break;
            case 6: record(); break;
            case 7: cancel(); break;
            case 8: views.sessionTable(hub.mentorship.sessionsForMentor(me.getId())); break;
            case 9: changePassword(me); break;
            default: break;
        }
    }

    private void editProfile() {
        io.header("Edit Profile (press Enter to keep a value)");
        me.setFullName(io.edit("Full name", me.getFullName()));
        me.setEmail(io.edit("Email", me.getEmail()));
        me.setJobTitle(io.edit("Job title", me.getJobTitle()));
        me.setCompany(io.edit("Company", me.getCompany()));
        me.setIndustry(io.edit("Industry", me.getIndustry()));
        me.setYearsOfExperience(io.editInt("Years of experience", me.getYearsOfExperience(), 0, 60));
        me.setBio(io.edit("Short bio", me.getBio()));
        io.editList("Professional experience (e.g. 'Engineer, Acme (2018-2022)')", me.getProfessionalExperience());
        io.editList("Technical expertise", me.getTechnicalExpertise());
        io.editList("Career areas you can advise on", me.getCareerAreas());
        if (io.yesNo("Are you an alumnus/alumna of the university?")) {
            me.setAlumnus(true);
            me.setGraduationYear(io.editInt("Graduation year", me.getGraduationYear() == 0 ? 2015 : me.getGraduationYear(), 1950, 2100));
        } else {
            me.setAlumnus(false);
        }
        me.setMaxMentees(io.editInt("Maximum number of active mentees", me.getMaxMentees(), 1, 20));
        me.setAcceptingRequests(io.yesNo("Accepting new mentorship requests?"));
        io.success("Profile saved.");
    }

    private void reviewRequests() {
        while (true) {
            List<MentorshipRequest> pending = hub.mentorship.requestsForMentor(me.getId(), true);
            io.header("Pending Mentorship Requests");
            io.info("Active mentees: " + hub.mentorship.activeMenteeCount(me.getId()) + " of " + me.getMaxMentees());
            if (pending.isEmpty()) { io.info("No pending requests."); return; }
            views.requestTable(pending);
            int id = io.id("Request ID to review");
            if (id < 0) return;
            try {
                MentorshipRequest r = hub.mentorship.getRequest(id);
                Student s = hub.auth.getStudent(r.getStudentId());
                io.header("Request #" + r.getId() + " from " + s.getFullName());
                io.println(s.formatProfile());
                io.println("Goals: " + r.getGoals());
                io.println("Match score with you: " + hub.mentorship.score(s, me).score + "%");
                io.println("  1. Accept   2. Decline   0. Decide later");
                int c = io.integer("Decision", 0, 2);
                if (c == 1) {
                    MentorshipAssignment a = hub.mentorship.acceptRequest(me, id, io.line("Message to the student (optional)"));
                    io.success("Accepted. Mentorship #" + a.getId() + " created - you can now schedule sessions.");
                } else if (c == 2) {
                    hub.mentorship.declineRequest(me, id, io.line("Reason (shared with the student, optional)"));
                    io.success("Request declined.");
                }
                save();
            } catch (RuntimeException e) {
                io.error(e.getMessage());
            }
        }
    }

    private void mentees() {
        submenu("My Mentees", new String[] {
            "List my mentorships",
            "View a mentee's profile",
            "End a mentorship"
        }, new ChoiceHandler() {
            public void handle(int c) {
                if (c == 1) {
                    views.assignmentTable(hub.mentorship.assignmentsForMentor(me.getId()));
                } else if (c == 2) {
                    int id = io.id("Mentorship (assignment) ID");
                    if (id < 0) return;
                    MentorshipAssignment a = ownAssignment(id);
                    io.println(hub.auth.getStudent(a.getStudentId()).formatProfile());
                } else {
                    int id = io.id("Mentorship (assignment) ID");
                    if (id < 0) return;
                    ownAssignment(id);
                    io.println("  1. Completed (goals met)   2. Ended early");
                    MentorshipAssignment.Status st = io.integer("Outcome", 1, 2) == 1
                            ? MentorshipAssignment.Status.COMPLETED : MentorshipAssignment.Status.ENDED;
                    hub.mentorship.endAssignment(id, st, io.line("Closing note"));
                    io.success("Mentorship closed; any scheduled sessions were cancelled.");
                }
            }
        });
    }

    private MentorshipAssignment ownAssignment(int id) {
        MentorshipAssignment a = hub.mentorship.getAssignment(id);
        if (a.getMentorId() != me.getId()) throw new IllegalArgumentException("That mentorship is not yours.");
        return a;
    }

    private void schedule() {
        io.header("Schedule a Mentoring Session");
        boolean any = false;
        for (MentorshipAssignment a : hub.mentorship.assignmentsForMentor(me.getId())) {
            if (!a.isActive()) continue;
            any = true;
            io.println("  Mentorship #" + a.getId() + " with " + hub.auth.getUser(a.getStudentId()).getFullName());
        }
        if (!any) { io.info("You have no active mentees yet."); return; }
        int id = io.id("Mentorship ID");
        if (id < 0) return;
        io.info("Current time: " + Fmt.dateTime(hub.time().now()));
        LocalDateTime when = io.dateTime("Date and time");
        int minutes = io.integer("Length in minutes (15-240)", 15, 240);
        io.println("  1. Video call   2. In person   3. Phone");
        int f = io.integer("Format", 1, 3);
        String format = f == 1 ? "Video call" : f == 2 ? "In person" : "Phone";
        String topic = io.text("Topic / agenda");
        MentoringSession s = hub.mentorship.scheduleSession(me, id, when, minutes, format, topic);
        io.success("Session #" + s.getId() + " scheduled for " + Fmt.dateTime(s.getScheduledAt()) + ".");
    }

    private void record() {
        io.header("Record Session Outcome");
        boolean any = false;
        for (MentoringSession s : hub.mentorship.sessionsForMentor(me.getId())) {
            if (s.getStatus() == MentoringSession.Status.SCHEDULED && !s.getScheduledAt().isAfter(hub.time().now())) {
                any = true;
                io.println("  Session #" + s.getId() + "  " + Fmt.dateTime(s.getScheduledAt()) + "  " + s.getTopic());
            }
        }
        if (!any) { io.info("No past sessions waiting for an outcome."); return; }
        int id = io.id("Session ID");
        if (id < 0) return;
        boolean held = io.yesNo("Did the session take place?");
        String notes = io.line(held ? "Session notes (topics discussed, progress)" : "Note (e.g. reason missed)");
        String actions = held ? io.line("Action items / next steps") : "";
        hub.mentorship.recordSession(me, id, held, notes, actions);
        io.success("Session recorded as " + (held ? "COMPLETED" : "MISSED") + ".");
    }

    private void cancel() {
        int id = io.id("Session ID to cancel");
        if (id < 0) return;
        hub.mentorship.cancelSession(me, id);
        io.success("Session cancelled.");
    }
}
