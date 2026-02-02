
import java.util.*;

public final class ActivityLog implements Iterable<Activity> {
    private final List<Activity> items = new ArrayList<>();

    public void add(Activity a) {
        items.add(Objects.requireNonNull(a));
    }

    public int size() { return items.size(); }

    public List<Activity> snapshot() {
        return List.copyOf(items);
    }

    @Override
    public Iterator<Activity> iterator() {
        return Collections.unmodifiableList(items).iterator();
    }

    //iterator filtrowany po typie
    public Iterable<Activity> byType(ActivityType type) {
        Objects.requireNonNull(type);
        return () -> new Iterator<>() {
            private int idx = 0;
            private Activity next = findNext();

            private Activity findNext() {
                while (idx < items.size()) {
                    Activity a = items.get(idx++);
                    if (a.type() == type) return a;
                }
                return null;
            }

            @Override public boolean hasNext() { return next != null; }
            @Override public Activity next() {
                if (next == null) throw new NoSuchElementException();
                Activity cur = next;
                next = findNext();
                return cur;
            }
        };
    }
}
