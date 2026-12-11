package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import exception.InvalidBookingException;

public final class DateRange {

    private final LocalDate checkIn;
    private final LocalDate checkOut;

    public DateRange(LocalDate checkIn, LocalDate checkOut) {

        if (checkIn == null || checkOut == null) {
            throw new InvalidBookingException(
                "Check-in and check-out dates are required"
            );
        }

        if (!checkOut.isAfter(checkIn)) {
            throw new InvalidBookingException(
                "Check-out must be after check-in"
            );
        }

        this.checkIn = checkIn;
        this.checkOut = checkOut;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public long nights() {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public boolean overlaps(DateRange other) {
        return checkIn.isBefore(other.checkOut)
            && other.checkIn.isBefore(checkOut);
    }

    @Override
    public String toString() {
        return checkIn + " to " + checkOut;
    }
}
