import ui.Main;
import model.*;
import command.*;
import exception.*;

import java.time.*;
import java.nio.file.*;
import java.io.*;

public class ExtraScenarios {

    private static int passed = 0;
    private static int failed = 0;

    interface Test {
        void run() throws Exception;
    }

    static Main.Components system(String date)
            throws Exception {

        Clock clock = Clock.fixed(
            LocalDate.parse(date)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant(),
            ZoneOffset.UTC
        );

        Main.Components s = Main.createSystem(
            clock, Path.of("rooms.txt")
        );

        s.payments().setGateway(
            s.gateways().get("PAYFAST")
        );

        return s;
    }

    static BookingBuilder builder(Main.Components s) {

        return new BookingBuilder(1)
            .guest(new Guest(
                "Test Guest",
                new Email("test@example.com"),
                null,
                Membership.REGULAR
            ))
            .room(s.bookings().findRoom(101))
            .dates(new DateRange(
                LocalDate.parse("2026-03-10"),
                LocalDate.parse("2026-03-13")
            ));
    }

    static void check(boolean condition) {

        if (!condition) {
            throw new AssertionError("Unexpected result");
        }
    }

    static void expectError(
            Class<? extends RuntimeException> type,
            Runnable action) {

        try {
            action.run();
        } catch (RuntimeException e) {

            if (type.isInstance(e)) {
                return;
            }

            throw e;
        }

        throw new AssertionError("Expected exception");
    }

    static void test(String name, Test test) {

        try {
            test.run();
            passed++;
            System.out.println("[PASS] " + name);

        } catch (Exception | AssertionError e) {

            failed++;
            System.out.println(
                "[FAIL] " + name + ": " + e.getMessage()
            );
        }
    }

    public static void main(String[] args) {

        test("E1 - Invalid booking dates", () -> {

            expectError(
                InvalidBookingException.class,
                () -> new DateRange(
                    LocalDate.parse("2026-03-10"),
                    LocalDate.parse("2026-03-10")
                )
            );
        });

        test("E2 - Early check-in rejected", () -> {

            var s = system("2026-03-09");

            Booking b = s.bookings()
                .createBooking(builder(s));

            s.bookings().pay(1);

            expectError(
                InvalidStateTransitionException.class,
                () -> s.bookings().checkIn(1)
            );

            check(b.getStatus() == BookingStatus.CONFIRMED);
        });

        test("E3 - Dirty room check-in rejected", () -> {

            var s = system("2026-03-10");

            Room room = s.bookings().findRoom(101);

            room.occupy();
            room.markDirty();

            Booking b = s.bookings()
                .createBooking(builder(s));

            s.bookings().pay(1);

            expectError(
                RoomNotAvailableException.class,
                () -> s.bookings().checkIn(1)
            );

            check(b.getStatus() == BookingStatus.CONFIRMED);
            check(room.getStatus() == RoomStatus.DIRTY);

            room.clean();

            s.bookings().checkIn(1);

            check(b.getStatus() == BookingStatus.CHECKED_IN);
        });

        test("E4 - No-show rules", () -> {

            var early = system("2026-03-09");

            early.bookings().createBooking(builder(early));
            early.bookings().pay(1);

            expectError(
                InvalidStateTransitionException.class,
                () -> early.bookings().markNoShow(1)
            );

            var s = system("2026-03-10");

            Booking b = s.bookings()
                .createBooking(builder(s));

            s.bookings().pay(1);
            s.bookings().markNoShow(1);

            check(b.getStatus() == BookingStatus.NO_SHOW);
            check(b.getRefund().toString().equals("0.00"));
            check(!b.blocksDates());
        });

        test("E5 - Refund through original provider", () -> {

            var s = system("2026-03-01");

            Booking b = s.bookings()
                .createBooking(builder(s));

            s.bookings().pay(1);

            s.payments().setGateway(
                s.gateways().get("GLOBALPAY")
            );

            PrintStream original = System.out;

            ByteArrayOutputStream buffer =
                new ByteArrayOutputStream();

            try (PrintStream output =
                    new PrintStream(buffer)) {

                System.setOut(output);
                s.bookings().cancel(1);

            } finally {
                System.setOut(original);
            }

            check(buffer.toString().contains(
                "[PayFast] refunded 17400 cents"
            ));

            check(b.getRefund().toString().equals("174.00"));
        });

        test("E6 - Multi-level undo and redo", () -> {

            var s = system("2026-03-10");

            s.history().execute(
                new CreateBookingCommand(
                    s.bookings(), builder(s)
                )
            );

            s.bookings().pay(1);

            s.history().execute(
                new CheckInCommand(s.bookings(), 1)
            );

            s.history().execute(
                new CheckOutCommand(
                    s.bookings(), s.housekeeping(), 1
                )
            );

            s.history().undo();
            s.history().undo();

            Booking b = s.bookings().findBooking(1);

            check(b.getStatus() == BookingStatus.CONFIRMED);
            check(b.getRoom().getStatus() == RoomStatus.AVAILABLE);
            check(s.housekeeping().findTask(1) == null);

            s.history().redo();
            s.history().redo();

            check(b.getStatus() == BookingStatus.CHECKED_OUT);
            check(b.getRoom().getStatus() == RoomStatus.DIRTY);
            check(s.housekeeping().findTask(1) != null);

            check(s.audit().getEntries().contains(
                "UNDO: CheckOutCommand"
            ));

            check(s.audit().getEntries().contains(
                "REDO: CheckOutCommand"
            ));
        });

        test("E7 - Monthly report calculation", () -> {

            var s = system("2026-03-01");

            s.bookings().createBooking(builder(s));
            s.bookings().pay(1);

            String report = s.reports().generate(
                YearMonth.parse("2026-03")
            );

            System.out.println(report);

            check(report.contains("Total rooms: 8"));
            check(report.contains("Booked room-nights: 3"));
            check(report.contains("Total capacity: 248"));
            check(report.contains("Occupancy rate: 1.21%"));
            check(report.contains("Net revenue: 174.00"));
        });

        test("E8 - Report export", () -> {

            var s = system("2026-03-01");

            s.bookings().createBooking(builder(s));
            s.bookings().pay(1);

            Path file = Files.createTempFile(
                "hotelhub-report-", ".txt"
            );

            try {

                YearMonth month = YearMonth.parse("2026-03");

                s.reports().export(month, file);

                check(Files.readString(file).equals(
                    s.reports().generate(month)
                ));

            } finally {
                Files.deleteIfExists(file);
            }
        });

        System.out.println("\n======================");
        System.out.println("EXTRA TESTS: " + (passed + failed));
        System.out.println("PASSED: " + passed);
        System.out.println("FAILED: " + failed);
        System.out.println("======================");

        if (failed > 0) {
            System.exit(1);
        }
    }
}
