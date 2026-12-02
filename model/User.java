package careerhub.model;

import java.io.Serializable;

/**
 * Base class for every person who can log in to the system.
 * Each concrete subclass represents one of the four system roles.
 */
public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Role { ADMINISTRATOR, COORDINATOR, STUDENT, MENTOR }

    private final int id;
    private final String username;
    private String password;
    private String fullName;
    private String email;
    private String phone;
    private boolean active = true;

    protected User(int id, String username, String password, String fullName, String email) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
    }

    public abstract Role getRole();

    public int getId() { return id; }
    public String getUsername() { return username; }
    public boolean checkPassword(String attempt) { return password.equals(attempt); }
    public void setPassword(String password) { this.password = password; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public String toString() {
        return String.format("#%d %-22s %-12s %-28s %s", id, fullName, getRole(), email,
                active ? "active" : "DISABLED");
    }
}
