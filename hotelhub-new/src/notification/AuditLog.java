package notification;

import java.util.ArrayList;
import java.util.List;

public final class AuditLog {

    private final List<String> entries =
        new ArrayList<>();

    public void record(String message) {

        entries.add(message);

        System.out.println("[AUDIT] " + message);
    }

    public List<String> getEntries() {
        return List.copyOf(entries);
    }
}
