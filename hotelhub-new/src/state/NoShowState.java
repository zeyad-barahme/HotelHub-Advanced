package state;

import model.BookingStatus;

public final class NoShowState
        extends AbstractBookingState {

    @Override
    public BookingStatus getStatus() {
        return BookingStatus.NO_SHOW;
    }

    @Override
    public boolean blocksDates() {
        return false;
    }
}
