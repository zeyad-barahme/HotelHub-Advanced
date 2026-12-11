package ui;

import model.*;
import command.*;
import exception.*;

import java.time.*;
import java.nio.file.Path;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public final class AcceptanceScenarios {

    private int passed;
    private int failed;

    @FunctionalInterface
    private interface Scenario {
        String execute() throws Exception;
    }

    private Main.Components system(String today)
            throws Exception {

        Clock clock = Clock.fixed(
            LocalDate.parse(today)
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

    private BookingBuilder builder(
            Main.Components s,
            int id,
            Membership membership,
            int room,
            String checkIn,
            int nights,
            boolean bed,
            boolean pickup,
            boolean late,
            boolean phone) {

        LocalDate start = LocalDate.parse(checkIn);

        Guest guest = new Guest(
            "Test Guest",
            new Email("test@example.com"),
            phone ? "0500000000" : null,
            membership
        );

        return new BookingBuilder(id)
            .guest(guest)
            .room(s.bookings().findRoom(room))
            .dates(new DateRange(
                start, start.plusDays(nights)
            ))
            .extraBed(bed)
            .airportPickup(pickup)
            .lateCheckout(late);
    }

    private Booking p1(Main.Components s) {

        return s.bookings().createBooking(
            builder(s, 1, Membership.REGULAR,
                101, "2026-03-10", 3,
                false, false, false, true)
        );
    }

    private Booking p2(Main.Components s) {

        return s.bookings().createBooking(
            builder(s, 2, Membership.SILVER,
                201, "2026-11-05", 2,
                true, false, false, true)
        );
    }

    private Booking p3(Main.Components s) {

        return s.bookings().createBooking(
            builder(s, 3, Membership.GOLD,
                301, "2026-07-01", 8,
                false, true, true, true)
        );
    }

    private Booking y2(Main.Components s) {

        return s.bookings().createBooking(
            builder(s, 20, Membership.REGULAR,
                301, "2026-11-01", 20,
                false, false, false, true)
        );
    }

    private void require(
            boolean condition, String message) {

        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private String expectError(
            Class<? extends RuntimeException> type,
            Runnable action) {

        try {
            action.run();
        } catch (RuntimeException e) {

            if (type.isInstance(e)) {
                return e.getMessage();
            }

            throw e;
        }

        throw new AssertionError(
            "Expected error: " + type.getSimpleName()
        );
    }

    private String capture(Runnable action) {

        PrintStream original = System.out;

        ByteArrayOutputStream buffer =
            new ByteArrayOutputStream();

        try (PrintStream output =
                new PrintStream(buffer)) {

            System.setOut(output);
            action.run();

        } finally {
            System.setOut(original);
        }

        return buffer.toString();
    }

    private void test(
            String id,
            String expected,
            Scenario scenario) {

        PrintStream original = System.out;

        ByteArrayOutputStream buffer =
            new ByteArrayOutputStream();

        String actual;

        try (PrintStream output =
                new PrintStream(buffer)) {

            System.setOut(output);

            actual = scenario.execute();

        } catch (Exception | AssertionError e) {

            actual = "ERROR: " + e.getMessage();

        } finally {

            System.setOut(original);
        }

        boolean success = expected.equals(actual);

        if (success) {
            passed++;
        } else {
            failed++;
        }

        System.out.println(
            id + " [" + (success ? "PASS" : "FAIL") + "]"
        );

        System.out.println("  Expected: " + expected);
        System.out.println("  Actual:   " + actual);

        if (!success) {
            System.out.print(buffer.toString());
        }
    }

    private String refund(String date, boolean gold)
            throws Exception {

        Main.Components s = system(date);

        Booking b = gold ? p3(s) : p1(s);

        s.bookings().pay(b.getId());
        s.bookings().cancel(b.getId());

        require(
            b.getStatus() == BookingStatus.CANCELLED,
            "Booking was not cancelled"
        );

        return b.getRefund().toString();
    }

    private void fullFlow(Main.Components s) {

        CreateBookingCommand create =
            new CreateBookingCommand(
                s.bookings(),
                builder(s, 1, Membership.REGULAR,
                    101, "2026-03-10", 3,
                    false, false, false, true)
            );

        s.history().execute(create);

        s.bookings().pay(1);

        s.history().execute(
            new CheckInCommand(s.bookings(), 1)
        );

        s.history().execute(
            new CheckOutCommand(
                s.bookings(), s.housekeeping(), 1
            )
        );
    }

    private String lifecycle(Main.Components s) {

        Booking b = s.bookings().findBooking(1);

        HousekeepingTask task =
            s.housekeeping().findTask(1);

        return b.getStatus()
            + " / " + b.getRoom().getStatus()
            + " / Task: "
            + (task == null ? "NONE"
                : task.isCompleted()
                    ? "COMPLETED" : "PENDING");
    }

    public void runAll() {

        passed = 0;
        failed = 0;

        System.out.println(
            "\n===== HOTELHUB ACCEPTANCE SCENARIOS ====="
        );

        System.out.println("\n--- PRICING ---");

        test("P1", "174.00", () ->
            p1(system("2026-03-01"))
                .getTotal().toString()
        );

        test("P2", "231.42", () ->
            p2(system("2026-11-01"))
                .getTotal().toString()
        );

        test("P3", "1702.56", () ->
            p3(system("2026-06-01"))
                .getTotal().toString()
        );

        test("P4", "266.22", () -> {

            Main.Components s = system("2026-02-01");

            s.pricing().setPolicy(
                s.policies().get("RAMADAN")
            );

            Booking b = s.bookings().createBooking(
                builder(s, 4, Membership.REGULAR,
                    201, "2026-02-15", 3,
                    false, false, false, true)
            );

            return b.getTotal().toString();
        });

        test("P5", "231.42", () -> {

            Main.Components s = system("2026-11-01");

            Booking b = p2(s);

            s.pricing().setPolicy(
                s.policies().get("RAMADAN")
            );

            return b.getTotal().toString();
        });

        System.out.println("\n--- PAYMENTS ---");

        test("Y1", "CONFIRMED", () -> {

            Main.Components s = system("2026-03-01");

            Booking b = p1(s);

            s.bookings().pay(b.getId());

            return b.getStatus().toString();
        });

        test("Y2", "3784.50 / PENDING / Declined", () -> {

            Main.Components s = system("2026-11-01");

            s.payments().setGateway(
                s.gateways().get("GLOBALPAY")
            );

            Booking b = y2(s);

            String message = expectError(
                PaymentException.class,
                () -> s.bookings().pay(b.getId())
            );

            require(
                message.contains("exceeds"),
                "Missing clear decline message"
            );

            return b.getTotal()
                + " / " + b.getStatus()
                + " / Declined";
        });

        test("Y3", "CONFIRMED", () -> {

            Main.Components s = system("2026-11-01");

            s.payments().setGateway(
                s.gateways().get("GLOBALPAY")
            );

            Booking b = y2(s);

            expectError(
                PaymentException.class,
                () -> s.bookings().pay(b.getId())
            );

            s.payments().setGateway(
                s.gateways().get("PAYFAST")
            );

            s.bookings().pay(b.getId());

            return b.getStatus().toString();
        });

        System.out.println("\n--- REFUNDS ---");

        test("R1", "174.00", () ->
            refund("2026-03-01", false)
        );

        test("R2", "87.00", () ->
            refund("2026-03-06", false)
        );

        test("R3", "0.00", () ->
            refund("2026-03-09", false)
        );

        test("R4", "1702.56", () ->
            refund("2026-06-30", true)
        );

        test("R5", "CANCELLED / 0.00", () -> {

            Main.Components s = system("2026-03-01");

            Booking b = p1(s);

            s.bookings().cancel(b.getId());

            require(
                b.getReceipt() == null,
                "Unpaid booking has a receipt"
            );

            return b.getStatus()
                + " / " + b.getRefund();
        });

        System.out.println("\n--- ROOM & LIFECYCLE ---");

        test("L1", "Rejected: overlapping dates", () -> {

            Main.Components s = system("2026-03-01");

            s.bookings().createBooking(
                builder(s, 1, Membership.REGULAR,
                    201, "2026-03-10", 3,
                    false, false, false, true)
            );

            expectError(
                RoomNotAvailableException.class,
                () -> s.bookings().createBooking(
                    builder(s, 2, Membership.REGULAR,
                        201, "2026-03-12", 2,
                        false, false, false, true)
                )
            );

            return "Rejected: overlapping dates";
        });

        test("L2", "PENDING", () -> {

            Main.Components s = system("2026-03-01");

            s.bookings().createBooking(
                builder(s, 1, Membership.REGULAR,
                    201, "2026-03-10", 3,
                    false, false, false, true)
            );

            Booking b = s.bookings().createBooking(
                builder(s, 2, Membership.REGULAR,
                    201, "2026-03-13", 2,
                    false, false, false, true)
            );

            return b.getStatus().toString();
        });

        test("L3", "Room 302 is under maintenance", () -> {

            Main.Components s = system("2026-03-01");

            return expectError(
                RoomNotAvailableException.class,
                () -> s.bookings().createBooking(
                    builder(s, 1, Membership.REGULAR,
                        302, "2026-03-10", 3,
                        false, false, false, true)
                )
            );
        });

        test("L4", "Cannot check in a booking in state PENDING", () -> {

            Main.Components s = system("2026-03-10");

            Booking b = p1(s);

            return expectError(
                InvalidStateTransitionException.class,
                () -> s.bookings().checkIn(b.getId())
            );
        });

        test("L5",
            "CHECKED_OUT / DIRTY / Task: PENDING / Notifications OK / Audit OK",
            () -> {

            Main.Components s = system("2026-03-10");

            String output = capture(() -> fullFlow(s));

            String[] transitions = {
                "NEW -> PENDING",
                "PENDING -> CONFIRMED",
                "CONFIRMED -> CHECKED_IN",
                "CHECKED_IN -> CHECKED_OUT"
            };

            for (String transition : transitions) {

                String event =
                    "Booking #1: " + transition;

                require(
                    output.contains(
                        "[EMAIL] To: test@example.com | "
                        + event
                    ),
                    "Missing email: " + transition
                );

                require(
                    output.contains(
                        "[SMS] To: 0500000000 | "
                        + event
                    ),
                    "Missing SMS: " + transition
                );

                require(
                    s.audit().getEntries().contains(event),
                    "Missing audit event: " + transition
                );
            }

            return lifecycle(s)
                + " / Notifications OK / Audit OK";
        });

        test("L6", "CHECKED_OUT / AVAILABLE / Task: COMPLETED",
            () -> {

            Main.Components s = system("2026-03-10");

            fullFlow(s);

            s.housekeeping().markCleaned(1);

            return lifecycle(s);
        });

        test("L7", "Email sent / No SMS", () -> {

            Main.Components s = system("2026-03-01");

            Booking b = s.bookings().createBooking(
                builder(s, 1, Membership.REGULAR,
                    101, "2026-03-10", 3,
                    false, false, false, false)
            );

            String output = capture(
                () -> s.bookings().pay(b.getId())
            );

            require(
                output.contains("[EMAIL]"),
                "Email was not sent"
            );

            require(
                !output.contains("[SMS]"),
                "Unexpected SMS"
            );

            return "Email sent / No SMS";
        });

        test("L8", "Invalid email address: ahmad.mail.com",
            () -> expectError(
                InvalidEmailException.class,
                () -> new Email("ahmad.mail.com")
            )
        );

        System.out.println("\n--- UNDO & REDO ---");

        test("U1", "CHECKED_IN / OCCUPIED / Task: NONE",
            () -> {

            Main.Components s = system("2026-03-10");

            fullFlow(s);

            s.history().undo();

            return lifecycle(s);
        });

        test("U2", "CHECKED_OUT / DIRTY / Task: PENDING",
            () -> {

            Main.Components s = system("2026-03-10");

            fullFlow(s);

            s.history().undo();
            s.history().redo();

            return lifecycle(s);
        });

        test("U3",
            "CANCELLED / 174.00 / Undo refused",
            () -> {

            Main.Components s = system("2026-03-01");

            Booking b = p1(s);

            s.bookings().pay(b.getId());

            s.history().execute(
                new CancelBookingCommand(
                    s.bookings(), b.getId()
                )
            );

            String message = expectError(
                UndoNotAllowedException.class,
                () -> s.history().undo()
            );

            require(
                message.contains("refund"),
                "Missing refund explanation"
            );

            return b.getStatus()
                + " / " + b.getRefund()
                + " / Undo refused";
        });

        System.out.println(
            "\n========================================"
        );

        System.out.println(
            "TOTAL: " + (passed + failed)
        );

        System.out.println("PASSED: " + passed);
        System.out.println("FAILED: " + failed);

        System.out.println(
            failed == 0
                ? "ALL ACCEPTANCE SCENARIOS PASSED"
                : "SOME ACCEPTANCE SCENARIOS FAILED"
        );

        System.out.println(
            "========================================"
        );
    }
}
