package notification;

import service.HousekeepingService;
import java.util.Objects;

public final class HousekeepingObserver
        implements BookingObserver {

    private final HousekeepingService housekeeping;

    public HousekeepingObserver(
            HousekeepingService housekeeping) {

        this.housekeeping =
            Objects.requireNonNull(housekeeping);
    }

    @Override
    public void update(BookingEvent event) {

        if (event.createsHousekeepingTask()) {
            housekeeping.createTask(event.booking());
        }
    }
}
