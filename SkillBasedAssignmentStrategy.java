
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class SkillBasedAssignmentStrategy implements AssignmentStrategy {

    private final Map<String, String> categoryToAgent;

    public SkillBasedAssignmentStrategy(Map<String, String> categoryToAgent) {
        this.categoryToAgent = Objects.requireNonNull(categoryToAgent);
    }

    @Override
    public String pickAssignee(Ticket ticket, List<String> availableAgents) {
        if (availableAgents == null || availableAgents.isEmpty()) return null;

        String cat = ticket.getCategory();
        String preferred = categoryToAgent.getOrDefault(cat, null);

        // jeśli agent od tej kategorii jest dostępny — bierzemy
        if (preferred != null && availableAgents.contains(preferred)) return preferred;

        // inaczej pierwszy dostepny
        return availableAgents.get(0);
    }
}
