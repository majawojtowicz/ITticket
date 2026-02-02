
public final class ClosedState implements TicketState {
    @Override public String name() { return "CLOSED"; }

    @Override public void reopen(Ticket t) { t.setStateInternal(new InProgressState()); }
}
