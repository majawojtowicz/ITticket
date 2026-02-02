
public final class ResolvedState implements TicketState {
    @Override public String name() { return "RESOLVED"; }

    @Override public void close(Ticket t) { t.setStateInternal(new ClosedState()); }
    @Override public void reopen(Ticket t) { t.setStateInternal(new InProgressState()); }
}
