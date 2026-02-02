

public final class InProgressState implements TicketState {
    @Override public String name() { return "IN_PROGRESS"; }

    @Override public void requestInfo(Ticket t) { t.setStateInternal(new WaitingForClientState()); }
    @Override public void resolve(Ticket t) { t.setStateInternal(new ResolvedState()); }
}
