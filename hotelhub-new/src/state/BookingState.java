package state;

import model.Booking;
import model.BookingStatus;
import java.time.LocalDate;

public interface BookingState {

    BookingStatus getStatus();

    BookingState pay();

    BookingState checkIn(Booking booking, LocalDate today);

    BookingState checkOut();

    BookingState cancel();

    BookingState markNoShow(Booking booking, LocalDate today);

    boolean requiresRefund();

    boolean blocksDates();

    default exception.UndoNotAllowedException undoError() {
        return new exception.UndoNotAllowedException(
            "Undo is not allowed in state " + getStatus()
        );
    }

    default void verifyUndoCreation() {
        throw undoError();
    }

    default BookingState undoCheckIn() {
        throw undoError();
    }

    default BookingState undoCheckOut() {
        throw undoError();
    }

    default BookingState undoCancel(BookingState previous) {
        throw undoError();
    }

}
