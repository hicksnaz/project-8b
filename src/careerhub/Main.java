package careerhub;

import careerhub.model.*;
import careerhub.service.BusinessRuleException;
import careerhub.service.CareerHub;
import careerhub.ui.*;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {

    public static void main(String[] args) {
        Path dataFile = Paths.get(args.length > 0 ? args[0] : "careerhub.dat");
        ConsoleIO io = new ConsoleIO(System.in, System.out);
        CareerHub hub;
        try {
            hub = CareerHub.open(dataFile, true);
            hub.save();
        } catch (IOException e) {
            System.err.println("Could not open data file " + dataFile.toAbsolutePath() + ": " + e.getMessage());
            System.err.println("Delete or rename the file to start fresh with demo data.");
            return;
        }

        io.println("+----------------------------------------------------------------+");
        io.println("|   CareerHub - Career Development, Internship & Mentorship      |");
        io.println("+----------------------------------------------------------------+");
        io.println("Data file: " + dataFile.toAbsolutePath());

        try {
            mainLoop(hub, io);
        } catch (ConsoleIO.EndOfInput e) {
            io.println();
            io.println("Input closed.");
        } finally {
            try {
                hub.save();
            } catch (IOException e) {
                System.err.println("Warning: could not save data: " + e.getMessage());
            }
        }
        io.println("Goodbye!");
    }

    private static void mainLoop(CareerHub hub, ConsoleIO io) {
        while (true) {
            io.header("Welcome");
            io.println("   1. Log in");
            io.println("   2. Register as a student");
            io.println("   3. Register as an industry mentor");
            io.println("   0. Exit");
            int choice = io.integer("Choose an option", 0, 3);
            try {
                switch (choice) {
                    case 0: return;
                    case 1: login(hub, io); break;
                    case 2: registerStudent(hub, io); break;
                    case 3: registerMentor(hub, io); break;
                    default: break;
                }
            } catch (BusinessRuleException e) {
                io.error(e.getMessage());
            }
        }
    }

    private static void login(CareerHub hub, ConsoleIO io) {
        User user = hub.auth.login(io.text("Username"), io.text("Password"));
        io.success("Welcome, " + user.getFullName() + " (" + user.getRole() + ")");
        menuFor(hub, io, user).run();
    }

    private static RoleMenu menuFor(CareerHub hub, ConsoleIO io, User user) {
        switch (user.getRole()) {
            case ADMINISTRATOR: return new AdminMenu(hub, io, (Administrator) user);
            case COORDINATOR:   return new CoordinatorMenu(hub, io, (CareerCoordinator) user);
            case STUDENT:       return new StudentMenu(hub, io, (Student) user);
            case MENTOR:        return new MentorMenu(hub, io, (Mentor) user);
            default: throw new IllegalStateException("Unknown role " + user.getRole());
        }
    }

    private static void registerStudent(CareerHub hub, ConsoleIO io) {
        io.header("Student Registration");
        Student s = hub.auth.registerStudent(io.text("Choose a username"), io.text("Choose a password (min 6)"),
                io.text("Full name"), io.text("University email"), io.text("Student number"));
        save(hub, io);
        io.success("Account created. Log in to complete your professional profile.");
        io.info("Your user id is #" + s.getId() + ".");
    }

    private static void registerMentor(CareerHub hub, ConsoleIO io) {
        io.header("Mentor Registration");
        Mentor m = hub.auth.registerMentor(io.text("Choose a username"), io.text("Choose a password (min 6)"),
                io.text("Full name"), io.text("Email"));
        save(hub, io);
        io.success("Account created. Log in to add your experience and expertise.");
        io.info("Your user id is #" + m.getId() + ".");
    }

    private static void save(CareerHub hub, ConsoleIO io) {
        try {
            hub.save();
        } catch (IOException e) {
            io.error("Could not save data: " + e.getMessage());
        }
    }
}
