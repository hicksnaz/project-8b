package careerhub.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Application context: owns the data store and wires together every service.
 * The UI talks only to this object.
 */
public class CareerHub {
    private final DataStore data;
    private final Path dataFile;
    private final TimeProvider time;

    public final AuthService auth;
    public final OpportunityService opportunities;
    public final ApplicationService applications;
    public final EventService events;
    public final MentorshipService mentorship;
    public final ReportService reports;

    public CareerHub(DataStore data, Path dataFile, TimeProvider time) {
        this.data = data;
        this.dataFile = dataFile;
        this.time = time;
        this.auth = new AuthService(data);
        this.opportunities = new OpportunityService(data, time);
        this.applications = new ApplicationService(data, time, opportunities);
        this.events = new EventService(data, time);
        this.mentorship = new MentorshipService(data, time, auth);
        this.reports = new ReportService(data, auth, applications, events, mentorship);
    }

    /** Loads saved data if the file exists; otherwise starts with demo data. */
    public static CareerHub open(Path dataFile, boolean seedIfNew) throws IOException {
        TimeProvider time = TimeProvider.system();
        if (dataFile != null && Files.exists(dataFile)) {
            try {
                return new CareerHub(DataStore.load(dataFile), dataFile, time);
            } catch (ClassNotFoundException e) {
                throw new IOException("Data file is not a CareerHub data file: " + dataFile, e);
            } catch (ClassCastException e) {
                throw new IOException("Data file is not a CareerHub data file: " + dataFile, e);
            }
        }
        CareerHub hub = new CareerHub(new DataStore(), dataFile, time);
        if (seedIfNew) SeedData.populate(hub);
        return hub;
    }

    public void save() throws IOException {
        if (dataFile != null) data.save(dataFile);
    }

    public Path getDataFile() { return dataFile; }
    public TimeProvider time() { return time; }
}
