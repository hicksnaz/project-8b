package careerhub.service;

import careerhub.model.*;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Mentorship programs, requests, assignments, sessions, and student-mentor matching.
 */
public class MentorshipService {
    public static final int MIN_AUTO_MATCH_SCORE = 30;

    private final DataStore data;
    private final TimeProvider time;
    private final AuthService auth;

    public MentorshipService(DataStore data, TimeProvider time, AuthService auth) {
        this.data = data;
        this.time = time;
        this.auth = auth;
    }

    // ================================================================ matching

    /** Result of comparing one student with one mentor. */
    public static class MatchResult {
        public final Mentor mentor;
        public final int score;                  // 0-100
        public final List<String> sharedSkills;
        public final List<String> sharedInterests;

        MatchResult(Mentor mentor, int score, List<String> sharedSkills, List<String> sharedInterests) {
            this.mentor = mentor;
            this.score = score;
            this.sharedSkills = sharedSkills;
            this.sharedInterests = sharedInterests;
        }
    }

    /**
     * Match score out of 100:
     *   60 points for career interests (share of the student's interests the mentor's career areas or industry cover)
     *   40 points for technical skills (share of the student's skills found in the mentor's expertise).
     */
    public MatchResult score(Student s, Mentor m) {
        List<String> mentorAreas = new ArrayList<String>(m.getCareerAreas());
        if (!m.getIndustry().isEmpty()) mentorAreas.add(m.getIndustry());
        List<String> interests = TextMatch.overlap(s.getCareerInterests(), mentorAreas);
        List<String> skills = TextMatch.overlap(s.getTechnicalSkills(), m.getTechnicalExpertise());
        double interestPart = s.getCareerInterests().isEmpty() ? 0 : 60.0 * interests.size() / s.getCareerInterests().size();
        double skillPart = s.getTechnicalSkills().isEmpty() ? 0 : 40.0 * skills.size() / s.getTechnicalSkills().size();
        return new MatchResult(m, (int) Math.round(interestPart + skillPart), skills, interests);
    }

    /** Mentors who can take this student, best match first (only scores above zero). */
    public List<MatchResult> findMatches(Student s) {
        List<MatchResult> out = new ArrayList<MatchResult>();
        for (Mentor m : auth.mentors()) {
            if (!isAvailable(m) || hasActiveAssignment(s.getId(), m.getId())) continue;
            MatchResult r = score(s, m);
            if (r.score > 0) out.add(r);
        }
        Collections.sort(out, new Comparator<MatchResult>() {
            public int compare(MatchResult a, MatchResult b) { return b.score - a.score; }
        });
        return out;
    }

    /**
     * For every student with a complete profile and no active mentor, assigns the best available
     * mentor whose score is at least {@link #MIN_AUTO_MATCH_SCORE}. Returns the new assignments.
     */
    public List<MentorshipAssignment> autoMatch(User coordinator, Integer programId) {
        MentorshipProgram program = programId == null ? null : getProgram(programId);
        List<MentorshipAssignment> created = new ArrayList<MentorshipAssignment>();
        for (Student s : auth.students()) {
            if (!s.isActive() || !s.isProfileComplete() || !activeAssignmentsForStudent(s.getId()).isEmpty()) continue;
            for (MatchResult r : findMatches(s)) {
                if (r.score < MIN_AUTO_MATCH_SCORE) break;
                if (program != null && !program.getMentorIds().isEmpty() && !program.getMentorIds().contains(r.mentor.getId())) continue;
                if (program != null && programFull(program)) return created;
                created.add(createAssignment(s, r.mentor, programId, null, coordinator.getFullName()));
                break;
            }
        }
        return created;
    }

    // ================================================================ programs

    public MentorshipProgram createProgram(User coordinator, String name, String description, java.time.LocalDate start,
                                           java.time.LocalDate end, int maxParticipants, List<String> focusAreas) {
        if (name == null || name.trim().isEmpty()) throw new BusinessRuleException("Program name is required.");
        if (end.isBefore(start)) throw new BusinessRuleException("Program end date must be after the start date.");
        if (maxParticipants <= 0) throw new BusinessRuleException("Maximum participants must be at least 1.");
        MentorshipProgram p = new MentorshipProgram(data.nextId("program"), name.trim(), description, start, end,
                maxParticipants, coordinator.getId());
        if (focusAreas != null) p.getFocusAreas().addAll(focusAreas);
        data.programs.put(p.getId(), p);
        return p;
    }

    public void addMentorToProgram(int programId, int mentorId) {
        MentorshipProgram p = getProgram(programId);
        Mentor m = auth.getMentor(mentorId);
        if (p.getMentorIds().contains(mentorId)) throw new BusinessRuleException(m.getFullName() + " is already in this program.");
        p.getMentorIds().add(mentorId);
    }

    public MentorshipProgram getProgram(int id) {
        MentorshipProgram p = data.programs.get(id);
        if (p == null) throw new BusinessRuleException("No mentorship program with id " + id + ".");
        return p;
    }

    public List<MentorshipProgram> programs() { return new ArrayList<MentorshipProgram>(data.programs.values()); }

    public List<MentorshipProgram> activePrograms() {
        List<MentorshipProgram> out = new ArrayList<MentorshipProgram>();
        for (MentorshipProgram p : data.programs.values()) if (p.isActive()) out.add(p);
        return out;
    }

    public int programParticipantCount(int programId) {
        int n = 0;
        for (MentorshipAssignment a : data.assignments.values())
            if (a.getProgramId() != null && a.getProgramId() == programId && a.isActive()) n++;
        return n;
    }

    // ================================================================ requests

    public MentorshipRequest request(Student s, int mentorId, Integer programId, String goals) {
        Mentor m = auth.getMentor(mentorId);
        if (!m.isActive() || !m.isAcceptingRequests())
            throw new BusinessRuleException(m.getFullName() + " is not accepting mentorship requests right now.");
        if (hasActiveAssignment(s.getId(), mentorId))
            throw new BusinessRuleException(m.getFullName() + " is already your mentor.");
        for (MentorshipRequest r : data.requests.values())
            if (r.getStudentId() == s.getId() && r.getMentorId() == mentorId && r.getStatus() == MentorshipRequest.Status.PENDING)
                throw new BusinessRuleException("You already have a pending request with " + m.getFullName() + ".");
        if (programId != null) {
            MentorshipProgram p = getProgram(programId);
            if (!p.isActive()) throw new BusinessRuleException("Program \"" + p.getName() + "\" is not active.");
            if (!p.getMentorIds().isEmpty() && !p.getMentorIds().contains(mentorId))
                throw new BusinessRuleException(m.getFullName() + " is not a mentor in \"" + p.getName() + "\".");
        }
        MentorshipRequest req = new MentorshipRequest(data.nextId("request"), s.getId(), mentorId, programId,
                goals == null ? "" : goals, time.now());
        data.requests.put(req.getId(), req);
        return req;
    }

    public void withdrawRequest(Student s, int requestId) {
        MentorshipRequest r = getRequest(requestId);
        if (r.getStudentId() != s.getId()) throw new BusinessRuleException("That request does not belong to you.");
        if (r.getStatus() != MentorshipRequest.Status.PENDING) throw new BusinessRuleException("Request is already " + r.getStatus() + ".");
        r.respond(MentorshipRequest.Status.WITHDRAWN, "Withdrawn by student", time.now());
    }

    public MentorshipAssignment acceptRequest(Mentor m, int requestId, String response) {
        MentorshipRequest r = pendingRequestOwnedBy(m, requestId);
        Student s = auth.getStudent(r.getStudentId());
        if (activeMenteeCount(m.getId()) >= m.getMaxMentees())
            throw new BusinessRuleException("You have reached your limit of " + m.getMaxMentees()
                    + " active mentees. End a mentorship or raise your limit first.");
        if (r.getProgramId() != null && programFull(getProgram(r.getProgramId())))
            throw new BusinessRuleException("The mentorship program for this request is full.");
        r.respond(MentorshipRequest.Status.ACCEPTED, response, time.now());
        return createAssignment(s, m, r.getProgramId(), r.getId(), m.getFullName());
    }

    public void declineRequest(Mentor m, int requestId, String reason) {
        MentorshipRequest r = pendingRequestOwnedBy(m, requestId);
        r.respond(MentorshipRequest.Status.DECLINED, reason, time.now());
    }

    public MentorshipRequest getRequest(int id) {
        MentorshipRequest r = data.requests.get(id);
        if (r == null) throw new BusinessRuleException("No mentorship request with id " + id + ".");
        return r;
    }

    public List<MentorshipRequest> requestsForMentor(int mentorId, boolean pendingOnly) {
        List<MentorshipRequest> out = new ArrayList<MentorshipRequest>();
        for (MentorshipRequest r : data.requests.values())
            if (r.getMentorId() == mentorId && (!pendingOnly || r.getStatus() == MentorshipRequest.Status.PENDING)) out.add(r);
        return out;
    }

    public List<MentorshipRequest> requestsForStudent(int studentId) {
        List<MentorshipRequest> out = new ArrayList<MentorshipRequest>();
        for (MentorshipRequest r : data.requests.values()) if (r.getStudentId() == studentId) out.add(r);
        return out;
    }

    public List<MentorshipRequest> allRequests() { return new ArrayList<MentorshipRequest>(data.requests.values()); }

    // ================================================================ assignments

    /** Coordinator pairs a student with a mentor directly (e.g. from the match list). */
    public MentorshipAssignment assignDirectly(User coordinator, int studentId, int mentorId, Integer programId) {
        Student s = auth.getStudent(studentId);
        Mentor m = auth.getMentor(mentorId);
        if (hasActiveAssignment(studentId, mentorId)) throw new BusinessRuleException("These two are already paired.");
        if (activeMenteeCount(mentorId) >= m.getMaxMentees())
            throw new BusinessRuleException(m.getFullName() + " is at their limit of " + m.getMaxMentees() + " mentees.");
        if (programId != null && programFull(getProgram(programId)))
            throw new BusinessRuleException("That program is full.");
        return createAssignment(s, m, programId, null, coordinator.getFullName());
    }

    public void endAssignment(int assignmentId, MentorshipAssignment.Status finalStatus, String note) {
        MentorshipAssignment a = getAssignment(assignmentId);
        if (!a.isActive()) throw new BusinessRuleException("This mentorship is already " + a.getStatus() + ".");
        if (finalStatus == MentorshipAssignment.Status.ACTIVE) throw new BusinessRuleException("Choose COMPLETED or ENDED.");
        a.close(finalStatus, time.today(), note);
        for (MentoringSession s : sessionsForAssignment(assignmentId))
            if (s.getStatus() == MentoringSession.Status.SCHEDULED) s.setStatus(MentoringSession.Status.CANCELLED);
    }

    public MentorshipAssignment getAssignment(int id) {
        MentorshipAssignment a = data.assignments.get(id);
        if (a == null) throw new BusinessRuleException("No mentorship assignment with id " + id + ".");
        return a;
    }

    public List<MentorshipAssignment> allAssignments() { return new ArrayList<MentorshipAssignment>(data.assignments.values()); }

    public List<MentorshipAssignment> assignmentsForMentor(int mentorId) {
        List<MentorshipAssignment> out = new ArrayList<MentorshipAssignment>();
        for (MentorshipAssignment a : data.assignments.values()) if (a.getMentorId() == mentorId) out.add(a);
        return out;
    }

    public List<MentorshipAssignment> assignmentsForStudent(int studentId) {
        List<MentorshipAssignment> out = new ArrayList<MentorshipAssignment>();
        for (MentorshipAssignment a : data.assignments.values()) if (a.getStudentId() == studentId) out.add(a);
        return out;
    }

    public List<MentorshipAssignment> activeAssignmentsForStudent(int studentId) {
        List<MentorshipAssignment> out = new ArrayList<MentorshipAssignment>();
        for (MentorshipAssignment a : assignmentsForStudent(studentId)) if (a.isActive()) out.add(a);
        return out;
    }

    public int activeMenteeCount(int mentorId) {
        int n = 0;
        for (MentorshipAssignment a : data.assignments.values()) if (a.getMentorId() == mentorId && a.isActive()) n++;
        return n;
    }

    // ================================================================ sessions

    public MentoringSession scheduleSession(Mentor m, int assignmentId, LocalDateTime when, int minutes,
                                            String format, String topic) {
        MentorshipAssignment a = getAssignment(assignmentId);
        if (a.getMentorId() != m.getId()) throw new BusinessRuleException("That mentorship does not belong to you.");
        if (!a.isActive()) throw new BusinessRuleException("Sessions can only be scheduled for an active mentorship.");
        if (!when.isAfter(time.now())) throw new BusinessRuleException("Sessions must be scheduled in the future.");
        if (minutes < 15 || minutes > 240) throw new BusinessRuleException("Session length must be 15-240 minutes.");
        // Neither the mentor nor the student may be double-booked.
        for (MentoringSession other : data.sessions.values()) {
            if (other.getStatus() != MentoringSession.Status.SCHEDULED || !other.overlaps(when, minutes)) continue;
            MentorshipAssignment oa = data.assignments.get(other.getAssignmentId());
            if (oa.getMentorId() == m.getId())
                throw new BusinessRuleException("You already have a session at that time (session #" + other.getId() + ").");
            if (oa.getStudentId() == a.getStudentId())
                throw new BusinessRuleException("Your mentee already has a mentoring session at that time.");
        }
        MentoringSession s = new MentoringSession(data.nextId("session"), assignmentId, when, minutes, format, topic);
        data.sessions.put(s.getId(), s);
        return s;
    }

    /** Records the outcome of a session that has taken place. */
    public void recordSession(Mentor m, int sessionId, boolean held, String notes, String actionItems) {
        MentoringSession s = sessionOwnedBy(m, sessionId);
        if (s.getStatus() != MentoringSession.Status.SCHEDULED)
            throw new BusinessRuleException("Session is already " + s.getStatus() + ".");
        if (time.now().isBefore(s.getScheduledAt()))
            throw new BusinessRuleException("This session has not happened yet (scheduled for " + s.getScheduledAt() + ").");
        s.setStatus(held ? MentoringSession.Status.COMPLETED : MentoringSession.Status.MISSED);
        s.setNotes(notes == null ? "" : notes);
        s.setActionItems(actionItems == null ? "" : actionItems);
    }

    public void cancelSession(Mentor m, int sessionId) {
        MentoringSession s = sessionOwnedBy(m, sessionId);
        if (s.getStatus() != MentoringSession.Status.SCHEDULED) throw new BusinessRuleException("Session is already " + s.getStatus() + ".");
        s.setStatus(MentoringSession.Status.CANCELLED);
    }

    public List<MentoringSession> sessionsForAssignment(int assignmentId) {
        List<MentoringSession> out = new ArrayList<MentoringSession>();
        for (MentoringSession s : data.sessions.values()) if (s.getAssignmentId() == assignmentId) out.add(s);
        Collections.sort(out, new Comparator<MentoringSession>() {
            public int compare(MentoringSession a, MentoringSession b) { return a.getScheduledAt().compareTo(b.getScheduledAt()); }
        });
        return out;
    }

    public List<MentoringSession> sessionsForMentor(int mentorId) {
        List<MentoringSession> out = new ArrayList<MentoringSession>();
        for (MentorshipAssignment a : assignmentsForMentor(mentorId)) out.addAll(sessionsForAssignment(a.getId()));
        return out;
    }

    public List<MentoringSession> sessionsForStudent(int studentId) {
        List<MentoringSession> out = new ArrayList<MentoringSession>();
        for (MentorshipAssignment a : assignmentsForStudent(studentId)) out.addAll(sessionsForAssignment(a.getId()));
        return out;
    }

    public List<MentoringSession> allSessions() { return new ArrayList<MentoringSession>(data.sessions.values()); }

    public MentoringSession getSession(int id) {
        MentoringSession s = data.sessions.get(id);
        if (s == null) throw new BusinessRuleException("No session with id " + id + ".");
        return s;
    }

    // ================================================================ helpers

    public boolean isAvailable(Mentor m) {
        return m.isActive() && m.isAcceptingRequests() && activeMenteeCount(m.getId()) < m.getMaxMentees();
    }

    private boolean hasActiveAssignment(int studentId, int mentorId) {
        for (MentorshipAssignment a : data.assignments.values())
            if (a.getStudentId() == studentId && a.getMentorId() == mentorId && a.isActive()) return true;
        return false;
    }

    private boolean programFull(MentorshipProgram p) {
        return programParticipantCount(p.getId()) >= p.getMaxParticipants();
    }

    private MentorshipAssignment createAssignment(Student s, Mentor m, Integer programId, Integer requestId, String by) {
        MentorshipAssignment a = new MentorshipAssignment(data.nextId("assignment"), s.getId(), m.getId(), programId,
                requestId, time.today(), by, score(s, m).score);
        data.assignments.put(a.getId(), a);
        return a;
    }

    private MentorshipRequest pendingRequestOwnedBy(Mentor m, int requestId) {
        MentorshipRequest r = getRequest(requestId);
        if (r.getMentorId() != m.getId()) throw new BusinessRuleException("That request was not sent to you.");
        if (r.getStatus() != MentorshipRequest.Status.PENDING) throw new BusinessRuleException("Request is already " + r.getStatus() + ".");
        return r;
    }

    private MentoringSession sessionOwnedBy(Mentor m, int sessionId) {
        MentoringSession s = getSession(sessionId);
        if (getAssignment(s.getAssignmentId()).getMentorId() != m.getId())
            throw new BusinessRuleException("That session does not belong to you.");
        return s;
    }
}
