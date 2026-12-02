package careerhub.service;

import careerhub.model.*;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Career fairs and workshops. Enforces the system rules:
 *  - a student cannot hold two active registrations for the same event (no duplicates), and
 *  - an event never has more active registrations than its capacity.
 */
public class EventService {
    private final DataStore data;
    private final TimeProvider time;

    public EventService(DataStore data, TimeProvider time) {
        this.data = data;
        this.time = time;
    }

    // ================================================================ organising events

    public CareerFair createCareerFair(User organizer, String title, String description, LocalDateTime start,
                                       LocalDateTime end, String location, int capacity) {
        validateNewEvent(title, start, end, capacity);
        CareerFair f = new CareerFair(data.nextId("event"), title.trim(), description, start, end, location, capacity, organizer.getId());
        data.events.put(f.getId(), f);
        return f;
    }

    public Workshop createWorkshop(User organizer, String title, String description, LocalDateTime start,
                                   LocalDateTime end, String location, int capacity, String presenter, String topic,
                                   List<String> skillsCovered) {
        validateNewEvent(title, start, end, capacity);
        Workshop w = new Workshop(data.nextId("event"), title.trim(), description, start, end, location, capacity,
                organizer.getId(), presenter, topic);
        if (skillsCovered != null) w.getSkillsCovered().addAll(skillsCovered);
        data.events.put(w.getId(), w);
        return w;
    }

    public void addEmployerToFair(int fairId, Employer employer) {
        CareerEvent e = getEvent(fairId);
        if (!(e instanceof CareerFair)) throw new BusinessRuleException("Event #" + fairId + " is not a career fair.");
        CareerFair f = (CareerFair) e;
        if (f.getParticipatingEmployerIds().contains(employer.getId()))
            throw new BusinessRuleException(employer.getName() + " is already attending this fair.");
        f.getParticipatingEmployerIds().add(employer.getId());
    }

    public void changeCapacity(int eventId, int newCapacity) {
        CareerEvent e = getEvent(eventId);
        int registered = activeRegistrationCount(eventId);
        if (newCapacity < registered)
            throw new BusinessRuleException("Capacity cannot be lower than the " + registered + " students already registered.");
        e.setCapacity(newCapacity);
    }

    public void cancelEvent(int eventId) {
        CareerEvent e = getEvent(eventId);
        if (e.getStatus() != CareerEvent.Status.SCHEDULED) throw new BusinessRuleException("Event is already " + e.getStatus() + ".");
        e.setStatus(CareerEvent.Status.CANCELLED);
    }

    public void completeEvent(int eventId) {
        CareerEvent e = getEvent(eventId);
        if (e.getStatus() != CareerEvent.Status.SCHEDULED) throw new BusinessRuleException("Event is already " + e.getStatus() + ".");
        if (time.now().isBefore(e.getStart())) throw new BusinessRuleException("Event has not started yet.");
        e.setStatus(CareerEvent.Status.COMPLETED);
        // Anyone not marked as attended by the time the event is closed is recorded as a no-show.
        for (EventRegistration r : activeRegistrations(eventId))
            if (r.getAttendance() == EventRegistration.Attendance.PENDING) r.setAttendance(EventRegistration.Attendance.NO_SHOW);
    }

    // ================================================================ student registration

    public EventRegistration register(Student student, int eventId) {
        CareerEvent e = getEvent(eventId);
        if (e.getStatus() != CareerEvent.Status.SCHEDULED)
            throw new BusinessRuleException("Registration is closed: event is " + e.getStatus() + ".");
        if (!time.now().isBefore(e.getStart()))
            throw new BusinessRuleException("Registration is closed: the event has already started.");
        // Rule: prevent duplicate registrations.
        if (findActiveRegistration(student.getId(), eventId) != null)
            throw new BusinessRuleException("You are already registered for \"" + e.getTitle() + "\".");
        // Rule: enforce capacity limits.
        if (activeRegistrationCount(eventId) >= e.getCapacity())
            throw new BusinessRuleException("\"" + e.getTitle() + "\" is full (capacity " + e.getCapacity() + ").");
        EventRegistration r = new EventRegistration(data.nextId("registration"), student.getId(), eventId, time.now());
        data.registrations.put(r.getId(), r);
        return r;
    }

    public void cancelRegistration(Student student, int eventId) {
        EventRegistration r = findActiveRegistration(student.getId(), eventId);
        if (r == null) throw new BusinessRuleException("You are not registered for this event.");
        if (!time.now().isBefore(getEvent(eventId).getStart()))
            throw new BusinessRuleException("The event has already started; registration can no longer be cancelled.");
        r.cancel(time.now());
    }

    public void recordAttendance(int eventId, int studentId, boolean attended) {
        CareerEvent e = getEvent(eventId);
        if (e.getStatus() == CareerEvent.Status.CANCELLED) throw new BusinessRuleException("Event was cancelled.");
        if (time.now().isBefore(e.getStart())) throw new BusinessRuleException("Attendance can only be recorded once the event has started.");
        EventRegistration r = findActiveRegistration(studentId, eventId);
        if (r == null) throw new BusinessRuleException("Student #" + studentId + " is not registered for this event.");
        r.setAttendance(attended ? EventRegistration.Attendance.ATTENDED : EventRegistration.Attendance.NO_SHOW);
    }

    // ================================================================ queries

    public CareerEvent getEvent(int id) {
        CareerEvent e = data.events.get(id);
        if (e == null) throw new BusinessRuleException("No event with id " + id + ".");
        return e;
    }

    public List<CareerEvent> allEvents() { return sortByStart(new ArrayList<CareerEvent>(data.events.values())); }

    public List<CareerEvent> upcomingEvents() {
        List<CareerEvent> out = new ArrayList<CareerEvent>();
        LocalDateTime now = time.now();
        for (CareerEvent e : data.events.values())
            if (e.getStatus() == CareerEvent.Status.SCHEDULED && e.getStart().isAfter(now)) out.add(e);
        return sortByStart(out);
    }

    public int activeRegistrationCount(int eventId) { return activeRegistrations(eventId).size(); }

    public int seatsRemaining(int eventId) { return getEvent(eventId).getCapacity() - activeRegistrationCount(eventId); }

    public List<EventRegistration> activeRegistrations(int eventId) {
        List<EventRegistration> out = new ArrayList<EventRegistration>();
        for (EventRegistration r : data.registrations.values()) if (r.getEventId() == eventId && r.isActive()) out.add(r);
        return out;
    }

    /** Every registration a student has ever made (including cancelled ones). */
    public List<EventRegistration> registrationsForStudent(int studentId) {
        List<EventRegistration> out = new ArrayList<EventRegistration>();
        for (EventRegistration r : data.registrations.values()) if (r.getStudentId() == studentId) out.add(r);
        return out;
    }

    public EventRegistration findActiveRegistration(int studentId, int eventId) {
        for (EventRegistration r : data.registrations.values())
            if (r.getStudentId() == studentId && r.getEventId() == eventId && r.isActive()) return r;
        return null;
    }

    /** Participation counts for one student: [registered, attended, no-show, cancelled]. */
    public int[] participationSummary(int studentId) {
        int[] counts = new int[4];
        for (EventRegistration r : registrationsForStudent(studentId)) {
            if (!r.isActive()) { counts[3]++; continue; }
            counts[0]++;
            if (r.getAttendance() == EventRegistration.Attendance.ATTENDED) counts[1]++;
            else if (r.getAttendance() == EventRegistration.Attendance.NO_SHOW) counts[2]++;
        }
        return counts;
    }

    private void validateNewEvent(String title, LocalDateTime start, LocalDateTime end, int capacity) {
        if (title == null || title.trim().isEmpty()) throw new BusinessRuleException("Event title is required.");
        if (start == null || end == null) throw new BusinessRuleException("Start and end times are required.");
        if (!start.isAfter(time.now())) throw new BusinessRuleException("Event must start in the future.");
        if (!end.isAfter(start)) throw new BusinessRuleException("Event must end after it starts.");
        if (capacity <= 0) throw new BusinessRuleException("Capacity must be at least 1.");
    }

    private static List<CareerEvent> sortByStart(List<CareerEvent> list) {
        Collections.sort(list, new Comparator<CareerEvent>() {
            public int compare(CareerEvent a, CareerEvent b) { return a.getStart().compareTo(b.getStart()); }
        });
        return list;
    }
}
