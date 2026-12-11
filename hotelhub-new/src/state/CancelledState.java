package state;

import model.BookingStatus;

public final class CancelledState
        extends AbstractBookingState {

    @Override
    public BookingStatus getStatus() {
        return BookingStatus.CANCELLED;
    }

    @Override
    public boolean blocksDates() {
        return false;
    }

    @Override
    public BookingState undoCancel(BookingState previous) {
        previous.cancel();
        return previous;
    }

}
