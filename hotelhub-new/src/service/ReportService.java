package service;

import model.Booking;
import model.BookingStatus;
import repository.BookingRepository;
import repository.RoomRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.util.Set;
import java.util.Objects;

public final class ReportService {

    private final BookingRepository bookings;
    private final RoomRepository rooms;

    private static final Set<BookingStatus>
        REVENUE_STATUSES = Set.of(
            BookingStatus.CONFIRMED,
            BookingStatus.CHECKED_IN,
            BookingStatus.CHECKED_OUT
        );

    public ReportService(
            BookingRepository bookings,
            RoomRepository rooms) {

        this.bookings = Objects.requireNonNull(bookings);
        this.rooms = Objects.requireNonNull(rooms);
    }

    public String generate(YearMonth month) {

        LocalDate monthStart = month.atDay(1);

        LocalDate monthEnd =
            month.plusMonths(1).atDay(1);

        long bookedNights = 0;

        BigDecimal revenue = BigDecimal.ZERO;
        BigDecimal refunds = BigDecimal.ZERO;

        for (Booking booking : bookings.findAll()) {

            LocalDate checkIn =
                booking.getDates().getCheckIn();

            LocalDate checkOut =
                booking.getDates().getCheckOut();

            if (booking.blocksDates()) {

                LocalDate start =
                    checkIn.isAfter(monthStart)
                        ? checkIn : monthStart;

                LocalDate end =
                    checkOut.isBefore(monthEnd)
                        ? checkOut : monthEnd;

                if (end.isAfter(start)) {

                    bookedNights += ChronoUnit.DAYS
                        .between(start, end);
                }
            }

            if (YearMonth.from(checkIn).equals(month)) {

                if (REVENUE_STATUSES.contains(
                        booking.getStatus())) {

                    revenue = revenue.add(
                        booking.getTotal().getAmount()
                    );
                }

                refunds = refunds.add(
                    booking.getRefund().getAmount()
                );
            }
        }

        long capacity =
            (long) rooms.findAll().size()
            * month.lengthOfMonth();

        BigDecimal occupancy = BigDecimal.ZERO
            .setScale(2);

        if (capacity > 0) {

            occupancy = BigDecimal.valueOf(bookedNights)
                .multiply(BigDecimal.valueOf(100))
                .divide(
                    BigDecimal.valueOf(capacity),
                    2,
                    RoundingMode.HALF_UP
                );
        }

        BigDecimal netRevenue = revenue
            .subtract(refunds)
            .setScale(2, RoundingMode.HALF_UP);

        return String.join(
            System.lineSeparator(),
            "================================",
            " HOTELHUB MONTHLY REPORT",
            "================================",
            "Month: " + month,
            "Total rooms: " + rooms.findAll().size(),
            "Booked room-nights: " + bookedNights,
            "Total capacity: " + capacity,
            "Occupancy rate: " + occupancy + "%",
            "Revenue: " + revenue.setScale(
                2, RoundingMode.HALF_UP),
            "Refunds: " + refunds.setScale(
                2, RoundingMode.HALF_UP),
            "Net revenue: " + netRevenue,
            "================================"
        );
    }

    public void export(YearMonth month, Path path)
            throws IOException {

        Files.writeString(path, generate(month));
    }
}
