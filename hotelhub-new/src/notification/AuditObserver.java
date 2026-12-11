package notification;

import java.util.Objects;

public final class AuditObserver
        implements BookingObserver {

    private final AuditLog auditLog;

    public AuditObserver(AuditLog auditLog) {
        this.auditLog = Objects.requireNonNull(auditLog);
    }

    @Override
    public void update(BookingEvent event) {
        auditLog.record(event.description());
    }
}
