import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

public final class Ticket {
    private final long id;
    private String title;
    private String description;
    private String priority;   // np. P1/P2/P3
    private String assignee;   // np. "Ala"
    private TicketState state;
    private String category;   // e.g. "NETWORK", "HARDWARE", "ACCOUNT", "GENERAL"

    private final Instant createdAt;
    private Instant lastUpdatedAt;

    private final TicketHistory history = new TicketHistory();
    private final ActivityLog activityLog = new ActivityLog();

    public Ticket(long id, String title, String description, String priority) {
        this.id = id;
        this.title = Objects.requireNonNull(title);
        this.description = Objects.requireNonNull(description);
        this.priority = Objects.requireNonNull(priority);
        this.assignee = null;
        this.state = new NewState();
        this.category = "GENERAL";

        this.createdAt = Instant.now();
        this.lastUpdatedAt = this.createdAt;

        // snapshot startowy
        saveVersion();
        activityLog.add(new Activity(ActivityType.CREATED, "Ticket created: " + title));
    }

    public void edit(String newTitle, String newDescription) {
        saveVersion();
        this.title = Objects.requireNonNull(newTitle);
        this.description = Objects.requireNonNull(newDescription);
        touch();
        activityLog.add(new Activity(ActivityType.EDITED, "Edited ticket " + id));
    }

    public void assignTo(String assigneeName) {
        saveVersion();
        this.assignee = Objects.requireNonNull(assigneeName);
        touch();
        activityLog.add(new Activity(ActivityType.ASSIGNED, "Assigned to " + assigneeName));
    }

    public void changePriority(String newPriority) {
        saveVersion();
        this.priority = Objects.requireNonNull(newPriority);
        touch();
        activityLog.add(new Activity(ActivityType.PRIORITY_CHANGED, "Priority -> " + newPriority));
    }

    public String getCategory() { return category; }

    public void changeCategory(String newCategory) {
        saveVersion();
        this.category = Objects.requireNonNull(newCategory);
        touch();
        activityLog.add(new Activity(ActivityType.EDITED, "Category -> " + newCategory));
    }

    private void touch() {
        this.lastUpdatedAt = Instant.now();
    }

    public long slaSeconds() {
        if (priority == null) return Long.MAX_VALUE;
        return switch (priority) {
            case "P1" -> 30;
            case "P2" -> 60;
            case "P3" -> 90;
            default -> Long.MAX_VALUE;
        };
    }

    public long getAgeSeconds() {
        return Duration.between(createdAt, Instant.now()).getSeconds();
    }

    //kiedy not closed i powyzej swego czasu
    public boolean isOverdue() {
        if ("CLOSED".equals(getState())) return false;
        return getAgeSeconds() > slaSeconds();
    }

    public Instant getCreatedAt() { return createdAt; }
    public Instant getLastUpdatedAt() { return lastUpdatedAt; }

    public void startWork()   { changeStateWithSnapshot("startWork", () -> state.startWork(this)); }
    public void requestInfo() { changeStateWithSnapshot("requestInfo", () -> state.requestInfo(this)); }
    public void resolve()     { changeStateWithSnapshot("resolve", () -> state.resolve(this)); }
    public void close()       { changeStateWithSnapshot("close", () -> state.close(this)); }
    public void reopen()      { changeStateWithSnapshot("reopen", () -> state.reopen(this)); }


    private void changeStateWithSnapshot(String action, Runnable transition) {
        String before = state.name();

        // przygotuj snapshot "sprzed zmiany", ale nie zapisuj go jeszcze
        TicketMemento prev = new TicketMemento(title, description, priority, assignee, state.name(), category);

        // jeśli akcja niedozwolona -> transition rzuci wyjątek -> nie zapisujemy historii
        transition.run();

        // dopiero po udanej zmianie zapisujemy snapshot
        history.push(prev);
        touch();

        String after = state.name();
        if (!before.equals(after)) {
            activityLog.add(new Activity(ActivityType.STATE_CHANGED,
                    "Action " + action + ": " + before + " -> " + after));
        }
    }

    //cofa zmiany
    public boolean undo() {
        var m = history.pop();
        if (m.isEmpty()) return false;

        restoreFrom(m.get());
        touch();
        activityLog.add(new Activity(ActivityType.UNDO, "Undo -> restored previous version"));
        return true;
    }

    void setStateInternal(TicketState newState) {
        this.state = Objects.requireNonNull(newState);
    }

    private void saveVersion() {
        history.push(new TicketMemento(title, description, priority, assignee, state.name(), category));
    }

    private void restoreFrom(TicketMemento m) {
        this.title = m.title();
        this.description = m.description();
        this.priority = m.priority();
        this.assignee = m.assignee();
        this.state = TicketStateFactory.fromName(m.stateName());
        this.category = m.category();
    }

    // gettery
    public long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getPriority() { return priority; }
    public String getAssignee() { return assignee; }
    public String getState() { return state.name(); }
    public ActivityLog getActivityLog() { return activityLog; }

    @Override
    public String toString() {
        return "Ticket{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", priority='" + priority + '\'' +
                ", assignee='" + assignee + '\'' +
                ", state=" + state.name() +
                ", category=" + category +
                '}';
    }
}
