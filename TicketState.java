
public interface TicketState {
    String name();

    default void startWork(Ticket t) { throw new IllegalStateException("Cannot startWork from " + name()); }
    default void requestInfo(Ticket t) { throw new IllegalStateException("Cannot requestInfo from " + name()); }
    default void resolve(Ticket t) { throw new IllegalStateException("Cannot resolve from " + name()); }
    default void close(Ticket t) { throw new IllegalStateException("Cannot close from " + name()); }
    default void reopen(Ticket t) { throw new IllegalStateException("Cannot reopen from " + name()); }
}
