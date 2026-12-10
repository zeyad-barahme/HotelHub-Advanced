package state;

import model.Booking;
import model.BookingStatus;
import java.time.LocalDate;
import exception.InvalidStateTransitionException;

public final class ConfirmedState
        extends AbstractBookingState {

    @Override
    public BookingStatus getStatus() {
        return BookingStatus.CONFIRMED;
    }

    @Override
    public BookingState checkIn(
            Booking booking, LocalDate today) {

        if (!today.equals(
                booking.getDates().getCheckIn())) {

            throw new InvalidStateTransitionException(
                "Check-in is only allowed on the check-in date"
            );
        }

        return new CheckedInState();
    }

    @Override
    public BookingState cancel() {
        return new CancelledState();
    }

    @Override
    public boolean requiresRefund() {
        return true;
    }

    @Override
    public BookingState markNoShow(
            Booking booking, LocalDate today) {

        if (today.isBefore(
                booking.getDates().getCheckIn())) {

            throw new InvalidStateTransitionException(
                "Cannot mark no-show before the check-in date"
            );
        }

        return new NoShowState();
    }
}
