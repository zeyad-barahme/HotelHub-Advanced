package state;

import model.Booking;
import java.time.LocalDate;
import exception.InvalidStateTransitionException;

public abstract class AbstractBookingState
        implements BookingState {

    protected InvalidStateTransitionException invalid(
            String action) {

        return new InvalidStateTransitionException(
            "Cannot " + action
            + " a booking in state " + getStatus()
        );
    }

    @Override
    public BookingState pay() {
        throw invalid("pay");
    }

    @Override
    public BookingState checkIn(
            Booking booking, LocalDate today) {
        throw invalid("check in");
    }

    @Override
    public BookingState checkOut() {
        throw invalid("check out");
    }

    @Override
    public BookingState cancel() {
        throw invalid("cancel");
    }

    @Override
    public BookingState markNoShow(
            Booking booking, LocalDate today) {
        throw invalid("mark as no-show");
    }

    @Override
    public boolean requiresRefund() {
        return false;
    }

    @Override
    public boolean blocksDates() {
        return true;
    }
}
