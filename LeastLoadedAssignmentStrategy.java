
import java.util.List;
import java.util.Objects;

public final class LeastLoadedAssignmentStrategy implements AssignmentStrategy {

    private final TicketService service;

    public LeastLoadedAssignmentStrategy(TicketService service) {
        this.service = Objects.requireNonNull(service);
    }

    @Override
    public String pickAssignee(Ticket ticket, List<String> availableAgents) {
        if (availableAgents == null || availableAgents.isEmpty()) return null;

        String bestAgent = null;
        int bestLoad = Integer.MAX_VALUE;

        for (String agent : availableAgents) {
            int load = service.countActiveTicketsFor(agent);
            if (load < bestLoad) {
                bestLoad = load;
                bestAgent = agent;
            }
        }
        return bestAgent;
    }
}
