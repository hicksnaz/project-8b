package careerhub.service;

import careerhub.model.*;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * In-memory record store for every entity in the system, persisted to disk with Java serialization.
 * All records (applications, registrations, mentorship requests/assignments/sessions) are kept
 * permanently so that full histories are maintained.
 */
public class DataStore implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Map<String, Integer> sequences = new HashMap<String, Integer>();

    final Map<Integer, User> users = new LinkedHashMap<Integer, User>();
    final Map<Integer, Employer> employers = new LinkedHashMap<Integer, Employer>();
    final Map<Integer, Opportunity> opportunities = new LinkedHashMap<Integer, Opportunity>();
    final Map<Integer, Application> applications = new LinkedHashMap<Integer, Application>();
    final Map<Integer, CareerEvent> events = new LinkedHashMap<Integer, CareerEvent>();
    final Map<Integer, EventRegistration> registrations = new LinkedHashMap<Integer, EventRegistration>();
    final Map<Integer, MentorshipProgram> programs = new LinkedHashMap<Integer, MentorshipProgram>();
    final Map<Integer, MentorshipRequest> requests = new LinkedHashMap<Integer, MentorshipRequest>();
    final Map<Integer, MentorshipAssignment> assignments = new LinkedHashMap<Integer, MentorshipAssignment>();
    final Map<Integer, MentoringSession> sessions = new LinkedHashMap<Integer, MentoringSession>();

    /** Next id for the given entity kind, starting at 1 for each kind. */
    int nextId(String kind) {
        Integer current = sequences.get(kind);
        int next = current == null ? 1 : current + 1;
        sequences.put(kind, next);
        return next;
    }

    public void save(Path file) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        // Write to a temp file first so a crash mid-write never corrupts the existing data file.
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        ObjectOutputStream out = new ObjectOutputStream(new BufferedOutputStream(Files.newOutputStream(tmp)));
        try {
            out.writeObject(this);
        } finally {
            out.close();
        }
        Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
    }

    public static DataStore load(Path file) throws IOException, ClassNotFoundException {
        ObjectInputStream in = new ObjectInputStream(new BufferedInputStream(Files.newInputStream(file)));
        try {
            return (DataStore) in.readObject();
        } finally {
            in.close();
        }
    }
}
