package careerhub.ui;

import careerhub.model.User;
import careerhub.service.BusinessRuleException;
import careerhub.service.CareerHub;

import java.io.IOException;

/**
 * Base class for the four role menus. Runs the menu loop, reports rule violations
 * as friendly messages, and saves data after every action.
 */
public abstract class RoleMenu {
    protected final CareerHub hub;
    protected final ConsoleIO io;
    protected final Views views;

    protected RoleMenu(CareerHub hub, ConsoleIO io) {
        this.hub = hub;
        this.io = io;
        this.views = new Views(hub, io);
    }

    protected abstract String title();
    protected abstract String[] options();

    /** Handles a menu choice (1..n). */
    protected abstract void handle(int choice);

    public void run() {
        while (true) {
            int choice = io.menuWithExit(title(), "Log out", options());
            if (choice == 0) {
                io.success("Logged out.");
                return;
            }
            guarded(choice);
        }
    }

    /** Runs a submenu loop with the same error handling. */
    protected void submenu(String title, String[] options, ChoiceHandler handler) {
        while (true) {
            int c = io.menu(title, options);
            if (c == 0) return;
            try {
                handler.handle(c);
                save();
            } catch (BusinessRuleException e) {
                io.error(e.getMessage());
            } catch (IllegalArgumentException e) {
                io.error(e.getMessage());
            }
        }
    }

    protected interface ChoiceHandler { void handle(int choice); }

    private void guarded(int choice) {
        try {
            handle(choice);
            save();
        } catch (BusinessRuleException e) {
            io.error(e.getMessage());
        } catch (IllegalArgumentException e) {
            io.error(e.getMessage());
        }
    }

    protected void save() {
        try {
            hub.save();
        } catch (IOException e) {
            io.error("Could not save data: " + e.getMessage());
        }
    }

    protected void changePassword(User user) {
        String old = io.text("Current password");
        String pw = io.text("New password (min 6 characters)");
        String again = io.text("Repeat new password");
        if (!pw.equals(again)) { io.error("Passwords do not match."); return; }
        hub.auth.changePassword(user, old, pw);
        io.success("Password changed.");
    }
}
