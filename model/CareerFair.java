package careerhub.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** A career fair where several employers meet students. */
public class CareerFair extends CareerEvent {
    private static final long serialVersionUID = 1L;

    private final List<Integer> participatingEmployerIds = new ArrayList<Integer>();
    private String dressCode = "Business casual";

    public CareerFair(int id, String title, String description, LocalDateTime start, LocalDateTime end,
                      String location, int capacity, int organizerId) {
        super(id, title, description, start, end, location, capacity, organizerId);
    }

    @Override
    public String getTypeName() { return "Career Fair"; }

    public List<Integer> getParticipatingEmployerIds() { return participatingEmployerIds; }
    public String getDressCode() { return dressCode; }
    public void setDressCode(String dressCode) { this.dressCode = dressCode; }

    @Override
    public String formatSpecificDetails() {
        return "  Dress code     : " + dressCode + "\n"
             + "  Employers      : " + participatingEmployerIds.size() + " registered";
    }
}
