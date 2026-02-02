
public final class NewState implements TicketState {
    @Override public String name() { return "NEW"; }

    @Override public void startWork(Ticket t) { t.setStateInternal(new InProgressState()); }
    @Override public void requestInfo(Ticket t) { t.setStateInternal(new WaitingForClientState()); }
}
