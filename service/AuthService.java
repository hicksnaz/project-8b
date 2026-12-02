package careerhub.service;

import careerhub.model.*;

import java.util.ArrayList;
import java.util.List;

/** Account creation, login and user administration. */
public class AuthService {
    private final DataStore data;

    public AuthService(DataStore data) { this.data = data; }

    public User login(String username, String password) {
        User u = findByUsername(username);
        if (u == null || !u.checkPassword(password)) throw new BusinessRuleException("Invalid username or password.");
        if (!u.isActive()) throw new BusinessRuleException("This account has been disabled. Contact the system administrator.");
        return u;
    }

    public Student registerStudent(String username, String password, String fullName, String email, String studentNumber) {
        validateNewAccount(username, password, fullName, email);
        if (studentNumber == null || studentNumber.trim().isEmpty())
            throw new BusinessRuleException("Student number is required.");
        for (Student s : students()) {
            if (s.getStudentNumber().equalsIgnoreCase(studentNumber.trim()))
                throw new BusinessRuleException("A student with number " + studentNumber + " is already registered.");
        }
        Student s = new Student(data.nextId("user"), username.trim(), password, fullName.trim(), email.trim(), studentNumber.trim());
        data.users.put(s.getId(), s);
        return s;
    }

    public Mentor registerMentor(String username, String password, String fullName, String email) {
        validateNewAccount(username, password, fullName, email);
        Mentor m = new Mentor(data.nextId("user"), username.trim(), password, fullName.trim(), email.trim());
        data.users.put(m.getId(), m);
        return m;
    }

    public CareerCoordinator createCoordinator(String username, String password, String fullName, String email,
                                               String department, String office) {
        validateNewAccount(username, password, fullName, email);
        CareerCoordinator c = new CareerCoordinator(data.nextId("user"), username.trim(), password, fullName.trim(),
                email.trim(), department, office);
        data.users.put(c.getId(), c);
        return c;
    }

    public Administrator createAdministrator(String username, String password, String fullName, String email) {
        validateNewAccount(username, password, fullName, email);
        Administrator a = new Administrator(data.nextId("user"), username.trim(), password, fullName.trim(), email.trim());
        data.users.put(a.getId(), a);
        return a;
    }

    public void changePassword(User user, String oldPassword, String newPassword) {
        if (!user.checkPassword(oldPassword)) throw new BusinessRuleException("Current password is incorrect.");
        validatePassword(newPassword);
        user.setPassword(newPassword);
    }

    public void resetPassword(User acting, int userId, String newPassword) {
        requireAdmin(acting);
        validatePassword(newPassword);
        getUser(userId).setPassword(newPassword);
    }

    public void setActive(User acting, int userId, boolean active) {
        requireAdmin(acting);
        User target = getUser(userId);
        if (target.getId() == acting.getId() && !active)
            throw new BusinessRuleException("You cannot disable your own account.");
        if (!active && target instanceof Administrator && countActiveAdmins() <= 1)
            throw new BusinessRuleException("At least one active administrator must remain.");
        target.setActive(active);
    }

    public User getUser(int id) {
        User u = data.users.get(id);
        if (u == null) throw new BusinessRuleException("No user with id " + id + ".");
        return u;
    }

    public User findByUsername(String username) {
        if (username == null) return null;
        for (User u : data.users.values()) if (u.getUsername().equalsIgnoreCase(username.trim())) return u;
        return null;
    }

    public List<User> allUsers() { return new ArrayList<User>(data.users.values()); }

    public List<User> usersByRole(User.Role role) {
        List<User> out = new ArrayList<User>();
        for (User u : data.users.values()) if (u.getRole() == role) out.add(u);
        return out;
    }

    public List<Student> students() {
        List<Student> out = new ArrayList<Student>();
        for (User u : data.users.values()) if (u instanceof Student) out.add((Student) u);
        return out;
    }

    public List<Mentor> mentors() {
        List<Mentor> out = new ArrayList<Mentor>();
        for (User u : data.users.values()) if (u instanceof Mentor) out.add((Mentor) u);
        return out;
    }

    public Student getStudent(int id) {
        User u = getUser(id);
        if (!(u instanceof Student)) throw new BusinessRuleException("User #" + id + " is not a student.");
        return (Student) u;
    }

    public Mentor getMentor(int id) {
        User u = getUser(id);
        if (!(u instanceof Mentor)) throw new BusinessRuleException("User #" + id + " is not a mentor.");
        return (Mentor) u;
    }

    // ---------------------------------------------------------------- validation helpers

    private void validateNewAccount(String username, String password, String fullName, String email) {
        if (username == null || !username.trim().matches("[A-Za-z0-9._-]{3,20}"))
            throw new BusinessRuleException("Username must be 3-20 characters (letters, digits, . _ -).");
        if (findByUsername(username) != null)
            throw new BusinessRuleException("Username '" + username.trim() + "' is already taken.");
        validatePassword(password);
        if (fullName == null || fullName.trim().isEmpty()) throw new BusinessRuleException("Full name is required.");
        if (email == null || !email.trim().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"))
            throw new BusinessRuleException("Please enter a valid email address.");
    }

    private void validatePassword(String password) {
        if (password == null || password.length() < 6)
            throw new BusinessRuleException("Password must be at least 6 characters.");
    }

    private void requireAdmin(User acting) {
        if (!(acting instanceof Administrator)) throw new BusinessRuleException("Only administrators can do this.");
    }

    private int countActiveAdmins() {
        int n = 0;
        for (User u : data.users.values()) if (u instanceof Administrator && u.isActive()) n++;
        return n;
    }
}
