
import java.util.*;

public final class TicketService {
    private final List<Ticket> tickets = new ArrayList<>();
    private long nextId = 1;

    private AssignmentStrategy assignmentStrategy;
    private final List<String> agents;

    public TicketService(List<String> agents, AssignmentStrategy strategy) {
        this.agents = new ArrayList<>(Objects.requireNonNull(agents));
        this.assignmentStrategy = Objects.requireNonNull(strategy);
    }

    public void setAssignmentStrategy(AssignmentStrategy strategy) {
        this.assignmentStrategy = Objects.requireNonNull(strategy);
    }

    public Ticket createTicket(String title, String desc, String priority) {
        Ticket t = new Ticket(nextId++, title, desc, priority);
        tickets.add(t);
        return t;
    }

    public List<Ticket> allTickets() {
        return Collections.unmodifiableList(tickets);
    }

    public void autoAssign(Ticket t) {
        String assignee = assignmentStrategy.pickAssignee(t, agents);
        if (assignee == null) throw new IllegalStateException("No agents available");
        t.assignTo(assignee);
    }

    public List<Ticket> byState(String stateName) {
        List<Ticket> out = new ArrayList<>();
        for (Ticket t : tickets) {
            if (t.getState().equals(stateName)) out.add(t);
        }
        return out;
    }

    public int countActiveTicketsFor(String agent) {
        int count = 0;
        for (Ticket t : tickets) {
            if (agent != null && agent.equals(t.getAssignee())) {
                // aktywne = nie RESOLVED i nie CLOSED
                String st = t.getState();
                if (!st.equals("RESOLVED") && !st.equals("CLOSED")) count++;
            }
        }
        return count;
    }


    public String getAssignmentStrategyName() {
        return assignmentStrategy == null ? "<none>" : assignmentStrategy.getClass().getSimpleName();
    }



    //po tym jak overdue
    public int escalateOverdueTickets() {
        int escalated = 0;
        for (Ticket t : tickets) {
            if ("CLOSED".equals(t.getState())) continue;
            if (!t.isOverdue()) continue;

            String p = t.getPriority();
            if ("P3".equals(p)) {
                t.changePriority("P2");
                escalated++;
            } else if ("P2".equals(p)) {
                t.changePriority("P1");
                escalated++;
            }
        }
        return escalated;
    }

}
