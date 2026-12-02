package careerhub.ui;

import careerhub.model.*;
import careerhub.service.CareerHub;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class AdminMenu extends RoleMenu {
    private final Administrator me;

    public AdminMenu(CareerHub hub, ConsoleIO io, Administrator me) {
        super(hub, io);
        this.me = me;
    }

    @Override
    protected String title() { return "System Administrator - " + me.getFullName(); }

    @Override
    protected String[] options() {
        return new String[] {
            "List all user accounts",
            "List accounts by role",
            "Create Career Services Coordinator account",
            "Create Administrator account",
            "Enable / disable an account",
            "Reset a user's password",
            "System statistics",
            "Back up data file",
            "Change my password"
        };
    }

    @Override
    protected void handle(int choice) {
        switch (choice) {
            case 1: listUsers(null); break;
            case 2: listUsers(io.choose("Role", User.Role.values())); break;
            case 3: {
                CareerCoordinator c = hub.auth.createCoordinator(io.text("Username"), io.text("Temporary password (min 6)"),
                        io.text("Full name"), io.text("Email"), io.line("Department"), io.line("Office location"));
                io.success("Coordinator account #" + c.getId() + " created.");
                break;
            }
            case 4: {
                Administrator a = hub.auth.createAdministrator(io.text("Username"), io.text("Temporary password (min 6)"),
                        io.text("Full name"), io.text("Email"));
                io.success("Administrator account #" + a.getId() + " created.");
                break;
            }
            case 5: {
                int id = io.id("User ID");
                if (id < 0) return;
                User u = hub.auth.getUser(id);
                hub.auth.setActive(me, id, !u.isActive());
                io.success(u.getUsername() + " is now " + (u.isActive() ? "enabled" : "disabled") + ".");
                break;
            }
            case 6: {
                int id = io.id("User ID");
                if (id < 0) return;
                hub.auth.resetPassword(me, id, io.text("New password (min 6)"));
                io.success("Password reset.");
                break;
            }
            case 7: io.println(hub.reports.systemStatistics()); break;
            case 8: backup(); break;
            case 9: changePassword(me); break;
            default: break;
        }
    }

    private void listUsers(User.Role role) {
        io.println(String.format("%-4s %-22s %-12s %-28s %s", "ID", "Name", "Role", "Email", "Status"));
        io.println(ConsoleIO.repeat('-', 80));
        for (User u : role == null ? hub.auth.allUsers() : hub.auth.usersByRole(role))
            io.println(u + "   (" + u.getUsername() + ")");
    }

    private void backup() {
        Path source = hub.getDataFile();
        if (source == null) { io.info("This session is not using a data file."); return; }
        try {
            hub.save();
            String stamp = hub.time().now().toString().replace(':', '-').substring(0, 16);
            Path target = Paths.get(source.toString() + ".backup-" + stamp);
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            io.success("Backup written to " + target.toAbsolutePath());
        } catch (IOException e) {
            io.error("Backup failed: " + e.getMessage());
        }
    }
}
