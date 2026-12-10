package repository;

import model.Booking;
import java.util.*;

public final class InMemoryBookingRepository
        implements BookingRepository {

    private final Map<Integer, Booking> bookings =
        new LinkedHashMap<>();

    @Override
    public void save(Booking booking) {
        bookings.put(booking.getId(), booking);
    }

    @Override
    public Booking findById(int id) {
        return bookings.get(id);
    }

    @Override
    public List<Booking> findAll() {
        return List.copyOf(bookings.values());
    }

    @Override
    public void delete(int id) {
        bookings.remove(id);
    }
}
