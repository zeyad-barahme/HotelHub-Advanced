package service;

import model.*;
import repository.*;
import pricing.*;
import payment.*;
import notification.*;
import exception.*;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class BookingService {

    private final BookingRepository bookings;
    private final RoomRepository rooms;
    private final PricingService pricing;
    private final PaymentService payments;
    private final EventPublisher events;
    private final Map<Membership, RefundPolicy> refundPolicies;
    private final Clock clock;

    public BookingService(
            BookingRepository bookings,
            RoomRepository rooms,
            PricingService pricing,
            PaymentService payments,
            EventPublisher events,
            Map<Membership, RefundPolicy> refundPolicies,
            Clock clock) {

        this.bookings = Objects.requireNonNull(bookings);
        this.rooms = Objects.requireNonNull(rooms);
        this.pricing = Objects.requireNonNull(pricing);
        this.payments = Objects.requireNonNull(payments);
        this.events = Objects.requireNonNull(events);
        this.refundPolicies = Map.copyOf(refundPolicies);
        this.clock = Objects.requireNonNull(clock);
    }

    public Booking createBooking(BookingBuilder builder) {

        Booking booking = builder.build();

        if (bookings.findById(booking.getId()) != null) {
            throw new InvalidBookingException(
                "Booking ID already exists"
            );
        }

        Room room = findRoom(
            booking.getRoom().getNumber()
        );

        if (room != booking.getRoom()) {
            throw new InvalidBookingException(
                "Booking must use a registered room"
            );
        }

        validateAvailability(booking);

        booking.assignTotal(
            pricing.calculateTotal(booking)
        );

        bookings.save(booking);

        publish(booking, null, false);

        return booking;
    }

    private void validateAvailability(Booking booking) {

        Room room = booking.getRoom();

        if (room.getStatus() == RoomStatus.MAINTENANCE) {
            throw new RoomNotAvailableException(
                "Room " + room.getNumber()
                + " is under maintenance"
            );
        }

        for (Booking existing : bookings.findAll()) {

            boolean sameRoom =
                existing.getRoom().getNumber()
                    == room.getNumber();

            if (sameRoom
                    && existing.blocksDates()
                    && existing.getDates().overlaps(
                        booking.getDates())) {

                throw new RoomNotAvailableException(
                    "Room " + room.getNumber()
                    + " is not available for these dates"
                );
            }
        }
    }

    public void pay(int id) {

        Booking booking = findBooking(id);
        BookingStatus previous = booking.getStatus();

        booking.pay(payments);

        publish(booking, previous, false);
    }

    public void checkIn(int id) {

        Booking booking = findBooking(id);
        BookingStatus previous = booking.getStatus();

        booking.checkIn(LocalDate.now(clock));

        publish(booking, previous, false);
    }

    public void checkOut(int id) {

        Booking booking = findBooking(id);
        BookingStatus previous = booking.getStatus();

        booking.checkOut();

        publish(booking, previous, true);
    }

    public void cancel(int id) {

        Booking booking = findBooking(id);
        BookingStatus previous = booking.getStatus();

        RefundPolicy policy = refundPolicies.get(
            booking.getGuest().getMembership()
        );

        if (policy == null) {
            throw new InvalidBookingException(
                "Refund policy is not configured"
            );
        }

        booking.cancel(
            payments,
            policy,
            LocalDate.now(clock)
        );

        publish(booking, previous, false);
    }

    public void markNoShow(int id) {

        Booking booking = findBooking(id);
        BookingStatus previous = booking.getStatus();

        booking.markNoShow(LocalDate.now(clock));

        publish(booking, previous, false);
    }

    public Booking findBooking(int id) {

        Booking booking = bookings.findById(id);

        if (booking == null) {
            throw new InvalidBookingException(
                "Booking not found: " + id
            );
        }

        return booking;
    }

    public Room findRoom(int number) {

        Room room = rooms.findByNumber(number);

        if (room == null) {
            throw new RoomNotAvailableException(
                "Room not found: " + number
            );
        }

        return room;
    }

    public List<Booking> listBookings() {
        return bookings.findAll();
    }

    public List<Room> listRooms() {
        return rooms.findAll();
    }

    private void publish(
            Booking booking,
            BookingStatus previous,
            boolean createsTask) {

        events.publish(
            new BookingEvent(
                booking,
                previous,
                booking.getStatus(),
                createsTask
            )
        );
    }

    public void undoCreateBooking(int id) {

        Booking booking = findBooking(id);

        booking.getState().verifyUndoCreation();

        bookings.delete(id);
    }

    public void restoreCreatedBooking(Booking booking) {

        booking.getState().verifyUndoCreation();

        if (bookings.findById(booking.getId()) != null) {
            throw new InvalidBookingException(
                "Booking ID already exists"
            );
        }

        validateAvailability(booking);

        bookings.save(booking);

        publish(booking, null, false);
    }

    public void undoCheckIn(int id) {

        Booking booking = findBooking(id);

        BookingStatus previous = booking.getStatus();

        booking.undoCheckIn();

        publish(booking, previous, false);
    }

    public void undoCheckOut(
            int id, HousekeepingService housekeeping) {

        Booking booking = findBooking(id);

        HousekeepingTask task =
            housekeeping.findTask(id);

        if (task == null || task.isCompleted()) {
            throw new UndoNotAllowedException(
                "Cannot undo checkout after cleaning"
            );
        }

        BookingStatus previous = booking.getStatus();

        booking.undoCheckOut();

        housekeeping.removeTask(id);

        publish(booking, previous, false);
    }

    public void undoCancellation(
            int id, state.BookingState previousState) {

        Booking booking = findBooking(id);

        booking.validateUndoCancellation(previousState);

        validateAvailability(booking);

        BookingStatus previous = booking.getStatus();

        booking.undoCancellation(previousState);

        publish(booking, previous, false);
    }

}
