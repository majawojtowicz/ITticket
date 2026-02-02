import java.util.List;

public interface AssignmentStrategy {
    String pickAssignee(Ticket ticket, List<String> availableAgents);
}
