package careerhub.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** A professional development workshop (resume writing, interviewing, technical skills, ...). */
public class Workshop extends CareerEvent {
    private static final long serialVersionUID = 1L;

    private String presenter;
    private String topic;
    private final List<String> skillsCovered = new ArrayList<String>();

    public Workshop(int id, String title, String description, LocalDateTime start, LocalDateTime end,
                    String location, int capacity, int organizerId, String presenter, String topic) {
        super(id, title, description, start, end, location, capacity, organizerId);
        this.presenter = presenter;
        this.topic = topic;
    }

    @Override
    public String getTypeName() { return "Workshop"; }

    public String getPresenter() { return presenter; }
    public void setPresenter(String presenter) { this.presenter = presenter; }
    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }
    public List<String> getSkillsCovered() { return skillsCovered; }

    @Override
    public String formatSpecificDetails() {
        return "  Presenter      : " + presenter + "\n"
             + "  Topic          : " + topic + "\n"
             + "  Skills covered : " + (skillsCovered.isEmpty() ? "-" : String.join(", ", skillsCovered));
    }
}
