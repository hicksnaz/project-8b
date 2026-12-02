package careerhub.model;

/** System administrator: manages user accounts and system data. */
public class Administrator extends User {
    private static final long serialVersionUID = 1L;

    public Administrator(int id, String username, String password, String fullName, String email) {
        super(id, username, password, fullName, email);
    }

    @Override
    public Role getRole() { return Role.ADMINISTRATOR; }
}
