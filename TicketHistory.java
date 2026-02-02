
import java.util.*;

public final class TicketHistory {
    private final Deque<TicketMemento> stack = new ArrayDeque<>();

    public void push(TicketMemento m) { stack.push(m); }
    public Optional<TicketMemento> pop() { return stack.isEmpty() ? Optional.empty() : Optional.of(stack.pop()); }
    public int size() { return stack.size(); }
}
