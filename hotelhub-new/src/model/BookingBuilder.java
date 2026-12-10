package model;

import exception.InvalidBookingException;

public final class BookingBuilder {

    private final int id;

    private Guest guest;
    private Room room;
    private DateRange dates;

    private boolean extraBed;
    private boolean airportPickup;
    private boolean lateCheckout;
    private String specialRequests = "";

    public BookingBuilder(int id) {
        this.id = id;
    }

    public BookingBuilder guest(Guest guest) {
        this.guest = guest;
        return this;
    }

    public BookingBuilder room(Room room) {
        this.room = room;
        return this;
    }

    public BookingBuilder dates(DateRange dates) {
        this.dates = dates;
        return this;
    }

    public BookingBuilder extraBed(boolean value) {
        this.extraBed = value;
        return this;
    }

    public BookingBuilder airportPickup(boolean value) {
        this.airportPickup = value;
        return this;
    }

    public BookingBuilder lateCheckout(boolean value) {
        this.lateCheckout = value;
        return this;
    }

    public BookingBuilder specialRequests(String text) {
        this.specialRequests = text == null ? "" : text;
        return this;
    }

    public Booking build() {

        if (id <= 0) {
            throw new InvalidBookingException(
                "Invalid booking ID"
            );
        }

        if (guest == null) {
            throw new InvalidBookingException(
                "Guest is required"
            );
        }

        if (room == null) {
            throw new InvalidBookingException(
                "Room is required"
            );
        }

        if (dates == null) {
            throw new InvalidBookingException(
                "Booking dates are required"
            );
        }

        return new Booking(
            id,
            guest,
            room,
            dates,
            extraBed,
            airportPickup,
            lateCheckout,
            specialRequests
        );
    }
}
