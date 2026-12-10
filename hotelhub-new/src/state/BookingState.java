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
}
