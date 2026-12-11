package command;

import service.BookingService;
import service.HousekeepingService;

public final class CheckOutCommand
        implements Command {

    private final BookingService service;
    private final HousekeepingService housekeeping;
    private final int bookingId;

    public CheckOutCommand(
            BookingService service,
            HousekeepingService housekeeping,
            int bookingId) {

        this.service = service;
        this.housekeeping = housekeeping;
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {

        service.checkOut(bookingId);
    }

    @Override
    public void undo() {

        service.undoCheckOut(
            bookingId, housekeeping
        );
    }
}
