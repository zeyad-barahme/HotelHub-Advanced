package model;

import state.BookingState;
import state.PendingState;

import java.util.Objects;

public final class Booking {

    private final int id;
    private final Guest guest;
    private final Room room;
    private final DateRange dates;

    private final boolean extraBed;
    private final boolean airportPickup;
    private final boolean lateCheckout;
    private final String specialRequests;

    private BookingState state;
    private Money total;

    Booking(int id, Guest guest, Room room,
            DateRange dates, boolean extraBed,
            boolean airportPickup, boolean lateCheckout,
            String specialRequests) {

        this.id = id;
        this.guest = guest;
        this.room = room;
        this.dates = dates;
        this.extraBed = extraBed;
        this.airportPickup = airportPickup;
        this.lateCheckout = lateCheckout;
        this.specialRequests = specialRequests;
        this.state = new PendingState();
    }

    public int getId() {
        return id;
    }

    public Guest getGuest() {
        return guest;
    }

    public Room getRoom() {
        return room;
    }

    public DateRange getDates() {
        return dates;
    }

    public long getNights() {
        return dates.nights();
    }

    public boolean hasExtraBed() {
        return extraBed;
    }

    public boolean hasAirportPickup() {
        return airportPickup;
    }

    public boolean hasLateCheckout() {
        return lateCheckout;
    }

    public String getSpecialRequests() {
        return specialRequests;
    }

    public BookingStatus getStatus() {
        return state.getStatus();
    }

    public BookingState getState() {
        return state;
    }

    public void assignTotal(Money total) {
        if (this.total != null) {
            throw new IllegalStateException(
                "Booking price is already fixed"
            );
        }

        this.total = Objects.requireNonNull(total);
    }

    public Money getTotal() {
        if (total == null) {
            throw new IllegalStateException(
                "Booking price has not been calculated"
            );
        }

        return total;
    }

    @Override
    public String toString() {
        return "Booking #" + id
            + " | Guest: " + guest.getName()
            + " | Room: " + room.getNumber()
            + " | Dates: " + dates
            + " | Status: " + getStatus()
            + " | Total: "
            + (total == null ? "Not calculated" : total);
    }
}
