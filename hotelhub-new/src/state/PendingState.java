package state;

import model.BookingStatus;

public final class PendingState
        extends AbstractBookingState {

    @Override
    public BookingStatus getStatus() {
        return BookingStatus.PENDING;
    }

    @Override
    public BookingState pay() {
        return new ConfirmedState();
    }

    @Override
    public BookingState cancel() {
        return new CancelledState();
    }

    @Override
    public void verifyUndoCreation() {
        // Only an unpaid pending booking can be removed.
    }

}
