package careerhub.service;

import careerhub.model.*;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * Demo data so the application can be explored immediately.
 * All records are created through the services, so they obey the same rules as real input.
 * Part of the history is created with the clock set three weeks back, so there are
 * past events and sessions with recorded attendance and notes.
 */
public final class SeedData {
    private SeedData() { }

    public static void populate(CareerHub hub) {
        TimeProvider time = hub.time();
        time.setClock(Clock.offset(Clock.systemDefaultZone(), Duration.ofDays(-21)));
        LocalDate today = time.today();
        LocalDateTime now = time.now().withMinute(0).withSecond(0).withNano(0);

        // ---------------------------------------------------------------- accounts
        AuthService auth = hub.auth;
        auth.createAdministrator("admin", "admin123", "Morgan Lee", "admin@university.edu");
        CareerCoordinator coord = auth.createCoordinator("coordinator", "career123", "Dana Whitfield",
                "careers@university.edu", "Career Services", "Student Center, Room 210");

        Student alice = auth.registerStudent("alice", "student123", "Alice Nguyen", "alice.nguyen@university.edu", "S1001");
        alice.setMajor("Computer Science");
        alice.setGpa(3.72);
        alice.setExpectedGraduation(LocalDate.of(today.getYear() + 1, 5, 15));
        alice.setHeadline("CS junior focused on backend and cloud systems");
        alice.getTechnicalSkills().addAll(list("Java", "Python", "SQL", "Git", "AWS"));
        alice.getCareerInterests().addAll(list("Software Engineering", "Cloud Computing"));
        alice.getResume().setSummary("Backend-focused CS student with internship-ready Java and cloud experience.");
        alice.getResume().setEducation("B.S. Computer Science, State University (expected " + (today.getYear() + 1) + ")");
        alice.getResume().getExperience().add("Teaching Assistant, Data Structures (2 semesters)");
        alice.getResume().getProjects().add("Campus Ride-Share API - Java/Spring Boot REST service");
        alice.getResume().getCertifications().add("AWS Certified Cloud Practitioner");

        Student bob = auth.registerStudent("bob", "student123", "Bob Martinez", "bob.martinez@university.edu", "S1002");
        bob.setMajor("Data Science");
        bob.setGpa(3.41);
        bob.setExpectedGraduation(LocalDate.of(today.getYear() + 2, 5, 15));
        bob.getTechnicalSkills().addAll(list("Python", "R", "SQL", "Machine Learning", "Tableau"));
        bob.getCareerInterests().addAll(list("Data Science", "Analytics"));
        bob.getResume().setSummary("Data science sophomore who enjoys turning messy data into decisions.");
        bob.getResume().getProjects().add("Predicting campus dining demand with scikit-learn");

        Student chloe = auth.registerStudent("chloe", "student123", "Chloe Kim", "chloe.kim@university.edu", "S1003");
        chloe.setMajor("Information Systems");
        chloe.setGpa(3.15);
        chloe.setExpectedGraduation(LocalDate.of(today.getYear() + 1, 12, 15));
        chloe.getTechnicalSkills().addAll(list("JavaScript", "React", "HTML", "CSS", "Figma"));
        chloe.getCareerInterests().addAll(list("Web Development", "UX Design"));

        // Deliberately incomplete profile, to show the "complete your profile before applying" rule.
        auth.registerStudent("david", "student123", "David Osei", "david.osei@university.edu", "S1004");

        Mentor priya = auth.registerMentor("priya", "mentor123", "Priya Patel", "priya.patel@northwind.example");
        priya.setCompany("Northwind Systems");
        priya.setJobTitle("Senior Software Engineer");
        priya.setIndustry("Software");
        priya.setYearsOfExperience(11);
        priya.setAlumnus(true);
        priya.setGraduationYear(2014);
        priya.setBio("Builds distributed backend services; enjoys helping students land their first internship.");
        priya.getTechnicalExpertise().addAll(list("Java", "Spring Boot", "AWS", "Kubernetes", "SQL"));
        priya.getCareerAreas().addAll(list("Software Engineering", "Cloud Computing"));
        priya.getProfessionalExperience().add("Senior Software Engineer, Northwind Systems (2019-present)");
        priya.getProfessionalExperience().add("Software Engineer, Fabrikam Payments (2014-2019)");

        Mentor james = auth.registerMentor("james", "mentor123", "James Okafor", "james.okafor@bluefin.example");
        james.setCompany("Bluefin Analytics");
        james.setJobTitle("Lead Data Scientist");
        james.setIndustry("Analytics");
        james.setYearsOfExperience(8);
        james.setBio("Leads a team building forecasting models for retail clients.");
        james.getTechnicalExpertise().addAll(list("Python", "Machine Learning", "SQL", "Statistics", "Spark"));
        james.getCareerAreas().addAll(list("Data Science", "Artificial Intelligence"));
        james.getProfessionalExperience().add("Lead Data Scientist, Bluefin Analytics (2020-present)");
        james.getProfessionalExperience().add("Data Analyst, Tailspin Retail (2017-2020)");

        Mentor sofia = auth.registerMentor("sofia", "mentor123", "Sofia Rossi", "sofia.rossi@brightleaf.example");
        sofia.setCompany("Brightleaf Studio");
        sofia.setJobTitle("UX Engineering Lead");
        sofia.setIndustry("Design");
        sofia.setYearsOfExperience(9);
        sofia.setAlumnus(true);
        sofia.setGraduationYear(2016);
        sofia.setMaxMentees(2);
        sofia.getTechnicalExpertise().addAll(list("JavaScript", "React", "CSS", "Figma", "Accessibility"));
        sofia.getCareerAreas().addAll(list("Web Development", "UX Design", "Product Management"));
        sofia.getProfessionalExperience().add("UX Engineering Lead, Brightleaf Studio (2021-present)");

        // ---------------------------------------------------------------- employers & postings
        OpportunityService ops = hub.opportunities;
        Employer northwind = ops.addEmployer("Northwind Systems", "Software", "Boston, MA", "northwind.example",
                "Rachel Green", "recruiting@northwind.example", "Cloud infrastructure and developer tools.");
        Employer bluefin = ops.addEmployer("Bluefin Analytics", "Analytics", "New York, NY", "bluefin.example",
                "Omar Haddad", "talent@bluefin.example", "Data science consultancy for retail and logistics.");
        Employer brightleaf = ops.addEmployer("Brightleaf Studio", "Design", "Remote", "brightleaf.example",
                "Lena Novak", "jobs@brightleaf.example", "Digital product design and web development studio.");
        Employer meridian = ops.addEmployer("Meridian Health Tech", "Healthcare IT", "Chicago, IL", "meridian.example",
                "Carlos Diaz", "hr@meridian.example", "Software for hospitals and clinics.");

        Opportunity nwIntern = ops.addOpportunity(coord, Opportunity.Type.INTERNSHIP, "Software Engineering Intern",
                northwind.getId(), "Build backend microservices with Java and AWS alongside a mentor engineer.",
                "Boston, MA", "Hybrid", "$38/hour", "Summer, 12 weeks", 3.0, 4, today.plusDays(60),
                list("Java", "SQL", "Git"), list("Computer Science", "Software Engineering", "Computer Engineering"));
        Opportunity bfIntern = ops.addOpportunity(coord, Opportunity.Type.INTERNSHIP, "Data Science Intern",
                bluefin.getId(), "Clean data and build forecasting models for client projects.",
                "New York, NY", "On-site", "$35/hour", "Summer, 10 weeks", 3.2, 2, today.plusDays(45),
                list("Python", "SQL", "Machine Learning"), null);
        ops.addOpportunity(coord, Opportunity.Type.INTERNSHIP, "Front-End Developer Intern", brightleaf.getId(),
                "Ship React components and help run usability tests.", "Remote", "Remote", "$30/hour",
                "Spring semester, part-time", 2.8, 2, today.plusDays(40), list("JavaScript", "React", "CSS"), null);
        ops.addOpportunity(coord, Opportunity.Type.JOB, "Associate Software Developer", meridian.getId(),
                "Full-time role on the patient scheduling platform team.", "Chicago, IL", "On-site",
                "$85,000/year", "Full-time", 3.0, 3, today.plusDays(90), list("Java", "SQL", "REST APIs"), null);
        ops.addOpportunity(coord, Opportunity.Type.JOB, "Junior Data Analyst", bluefin.getId(),
                "Dashboards and reporting for logistics clients.", "New York, NY", "Hybrid", "$72,000/year",
                "Full-time", 0, 2, today.plusDays(75), list("SQL", "Tableau", "Python"), null);

        // ---------------------------------------------------------------- applications
        ApplicationService apps = hub.applications;
        Application a1 = apps.submit(alice, nwIntern.getId(), "I'd love to grow my backend skills on your cloud team.");
        apps.submit(bob, bfIntern.getId(), "My dining-demand project is very close to your forecasting work.");

        // ---------------------------------------------------------------- events (one in the "past")
        EventService ev = hub.events;
        CareerFair fallFair = ev.createCareerFair(coord, "Fall Tech Career Fair", "Meet 30+ technology employers.",
                now.plusDays(7).withHour(10), now.plusDays(7).withHour(15), "Student Center Ballroom", 150);
        ev.addEmployerToFair(fallFair.getId(), northwind);
        ev.addEmployerToFair(fallFair.getId(), bluefin);
        ev.addEmployerToFair(fallFair.getId(), meridian);
        ev.register(alice, fallFair.getId());
        ev.register(bob, fallFair.getId());
        ev.register(chloe, fallFair.getId());

        Workshop resume = ev.createWorkshop(coord, "Resume Lab: Tech Resumes That Get Interviews",
                "Hands-on review of your resume with recruiters. Small group - bring a printed copy.",
                now.plusDays(28).withHour(14), now.plusDays(28).withHour(16), "Library Room 3B", 3,
                "Rachel Green (Northwind Systems)", "Resume writing", list("Resume writing", "Personal branding"));
        ev.register(alice, resume.getId());
        ev.register(bob, resume.getId());

        Workshop interview = ev.createWorkshop(coord, "Cracking the Technical Interview",
                "Data structures, live coding and how to talk through your solution.",
                now.plusDays(35).withHour(17), now.plusDays(35).withHour(19), "Engineering Hall 101", 25,
                "Priya Patel (Northwind Systems)", "Technical interviewing", list("Algorithms", "Problem solving"));
        ev.register(alice, interview.getId());

        CareerFair springFair = ev.createCareerFair(coord, "Spring All-Majors Career Fair",
                "Internships and full-time roles across every industry.", now.plusDays(120).withHour(10),
                now.plusDays(120).withHour(16), "Recreation Center", 300);
        ev.addEmployerToFair(springFair.getId(), brightleaf);
        ev.addEmployerToFair(springFair.getId(), meridian);

        // ---------------------------------------------------------------- mentorship
        MentorshipService ms = hub.mentorship;
        MentorshipProgram program = ms.createProgram(coord, "Tech Industry Mentorship " + today.getYear(),
                "Semester-long pairing of students with alumni and industry mentors.", today,
                today.plusMonths(6), 20, list("Software Engineering", "Data Science", "UX Design"));
        ms.addMentorToProgram(program.getId(), priya.getId());
        ms.addMentorToProgram(program.getId(), james.getId());
        ms.addMentorToProgram(program.getId(), sofia.getId());

        MentorshipRequest r1 = ms.request(alice, priya.getId(), program.getId(),
                "Prepare for backend internship interviews and learn about cloud careers.");
        MentorshipAssignment aliceWithPriya = ms.acceptRequest(priya, r1.getId(), "Happy to help, Alice!");
        MentoringSession first = ms.scheduleSession(priya, aliceWithPriya.getId(), now.plusDays(11).withHour(18), 45,
                "Video call", "Resume review and internship search plan");

        // ---------------------------------------------------------------- back to the present
        time.setClock(Clock.systemDefaultZone());
        apps.updateStatus(coord, a1.getId(), Application.Status.UNDER_REVIEW, "Forwarded to Northwind recruiting");
        apps.updateStatus(coord, a1.getId(), Application.Status.INTERVIEW, "Phone screen scheduled by employer");

        ev.recordAttendance(fallFair.getId(), alice.getId(), true);
        ev.recordAttendance(fallFair.getId(), bob.getId(), true);
        ev.completeEvent(fallFair.getId()); // Chloe is recorded as a no-show

        ms.recordSession(priya, first.getId(), true, "Reviewed resume; tightened project bullets. Discussed target companies.",
                "Alice: apply to 5 internships; Priya: send mock interview questions");
        ms.scheduleSession(priya, aliceWithPriya.getId(), time.now().plusDays(5).withHour(18).withMinute(0).withSecond(0).withNano(0),
                60, "Video call", "Mock technical interview");

        ms.request(bob, james.getId(), program.getId(), "Advice on breaking into data science and building a portfolio.");
    }

    private static List<String> list(String... items) { return Arrays.asList(items); }
}
