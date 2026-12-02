package careerhub.model;

/** Career Services Coordinator: manages postings, employers, events and mentorship programs. */
public class CareerCoordinator extends User {
    private static final long serialVersionUID = 1L;

    private String department;
    private String office;

    public CareerCoordinator(int id, String username, String password, String fullName, String email,
                             String department, String office) {
        super(id, username, password, fullName, email);
        this.department = department;
        this.office = office;
    }

    @Override
    public Role getRole() { return Role.COORDINATOR; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getOffice() { return office; }
    public void setOffice(String office) { this.office = office; }
}
