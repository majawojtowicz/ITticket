
public final class TicketStateFactory {
    private TicketStateFactory() {}

    public static TicketState fromName(String name) {
        return switch (name) {
            case "NEW" -> new NewState();
            case "IN_PROGRESS" -> new InProgressState();
            case "WAITING_FOR_CLIENT" -> new WaitingForClientState();
            case "RESOLVED" -> new ResolvedState();
            case "CLOSED" -> new ClosedState();
            default -> throw new IllegalArgumentException("Unknown state: " + name);
        };
    }
}
