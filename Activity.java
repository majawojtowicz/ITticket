
import java.time.Instant;

public final class Activity {
    private final ActivityType type;
    private final Instant at;
    private final String message;

    public Activity(ActivityType type, String message) {
        this.type = type;
        this.at = Instant.now();
        this.message = message;
    }

    public ActivityType type() { return type; }
    public Instant at() { return at; }
    public String message() { return message; }

    @Override
    public String toString() {
        return "[" + at + "] " + type + " - " + message;
    }
}
