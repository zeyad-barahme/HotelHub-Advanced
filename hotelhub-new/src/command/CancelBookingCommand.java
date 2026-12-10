package command;

import service.BookingService;
import state.BookingState;

public final class CancelBookingCommand
        implements Command {

    private final BookingService service;
    private final int bookingId;

    private BookingState previousState;

    public CancelBookingCommand(
            BookingService service, int bookingId) {

        this.service = service;
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {

        previousState = service
            .findBooking(bookingId).getState();

        service.cancel(bookingId);
    }

    @Override
    public void undo() {

        service.undoCancellation(
            bookingId, previousState
        );
    }
}
