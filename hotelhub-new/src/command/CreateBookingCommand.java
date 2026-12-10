package command;

import model.Booking;
import model.BookingBuilder;
import service.BookingService;

public final class CreateBookingCommand
        implements Command {

    private final BookingService service;
    private final BookingBuilder builder;

    private Booking booking;

    public CreateBookingCommand(
            BookingService service,
            BookingBuilder builder) {

        this.service = service;
        this.builder = builder;
    }

    @Override
    public void execute() {

        if (booking == null) {

            booking = service.createBooking(builder);

        } else {

            service.restoreCreatedBooking(booking);
        }
    }

    @Override
    public void undo() {

        service.undoCreateBooking(booking.getId());
    }

    public Booking getBooking() {
        return booking;
    }
}
