package state;

import model.BookingStatus;

public final class CheckedInState
        extends AbstractBookingState {

    @Override
    public BookingStatus getStatus() {
        return BookingStatus.CHECKED_IN;
    }

    @Override
    public BookingState checkOut() {
        return new CheckedOutState();
    }

    @Override
    public BookingState undoCheckIn() {
        return new ConfirmedState();
    }

}
