
import java.time.Instant;

public final class TicketMemento {
    private final String title;
    private final String description;
    private final String priority;
    private final String assignee;
    private final String stateName;
    private final String category;
    private final Instant savedAt;

    public TicketMemento(String title, String description, String priority, String assignee, String stateName, String category) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.assignee = assignee;
        this.stateName = stateName;
        this.category = category;
        this.savedAt = Instant.now();
    }

    public String title() { return title; }
    public String description() { return description; }
    public String priority() { return priority; }
    public String assignee() { return assignee; }
    public String stateName() { return stateName; }
    public String category() { return category; }
    public Instant savedAt() { return savedAt; }
}
