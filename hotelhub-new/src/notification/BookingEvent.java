package notification;

import model.Booking;
import model.BookingStatus;

public record BookingEvent(
    Booking booking,
    BookingStatus previousStatus,
    BookingStatus newStatus,
    boolean createsHousekeepingTask
) {

    public String description() {

        String previous = previousStatus == null
            ? "NEW" : previousStatus.toString();

        return "Booking #" + booking.getId()
            + ": " + previous + " -> " + newStatus;
    }
}
