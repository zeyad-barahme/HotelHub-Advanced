package state;

import model.BookingStatus;

public final class CheckedOutState
        extends AbstractBookingState {

    @Override
    public BookingStatus getStatus() {
        return BookingStatus.CHECKED_OUT;
    }

    @Override
    public BookingState undoCheckOut() {
        return new CheckedInState();
    }

}
