
public final class WaitingForClientState implements TicketState {
    @Override public String name() { return "WAITING_FOR_CLIENT"; }

    @Override public void startWork(Ticket t) { t.setStateInternal(new InProgressState()); }
}
