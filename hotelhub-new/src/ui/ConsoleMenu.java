package ui;

import model.*;
import command.*;
import payment.PaymentGateway;
import pricing.PricingPolicy;

import java.time.LocalDate;
import java.time.YearMonth;
import java.nio.file.Path;
import java.util.Scanner;
import java.util.Locale;

public final class ConsoleMenu {

    private final Main.Components system;
    private final Scanner input = new Scanner(System.in);

    private int nextBookingId = 1;

    public ConsoleMenu(Main.Components system) {
        this.system = system;
    }

    public void run() {

        while (true) {

            System.out.println(
                "\n========== HOTELHUB =========="
            );

            System.out.println(
                "Today: " + LocalDate.now(system.clock())
            );

            System.out.println("1. Receptionist");
            System.out.println("2. Housekeeping");
            System.out.println("3. Manager");
            System.out.println("4. Run acceptance scenarios");
            System.out.println("0. Exit");

            switch (read("Select option: ")) {

                case "1" -> receptionistMenu();

                case "2" -> housekeepingMenu();

                case "3" -> managerMenu();

                case "4" -> System.out.println(
                    "Acceptance scenarios will be added next."
                );

                case "0" -> {
                    System.out.println("Goodbye!");
                    return;
                }

                default -> invalidOption();
            }
        }
    }

    private void receptionistMenu() {

        while (true) {

            System.out.println(
                "\n====== RECEPTIONIST ======"
            );

            System.out.println("1. List rooms");
            System.out.println("2. Create booking");
            System.out.println("3. Pay booking");
            System.out.println("4. Check in");
            System.out.println("5. Check out");
            System.out.println("6. Cancel booking");
            System.out.println("7. Mark no-show");
            System.out.println("8. List bookings");
            System.out.println("9. Undo");
            System.out.println("10. Redo");
            System.out.println("0. Back");

            String option = read("Select option: ");

            try {

                switch (option) {

                    case "1" -> system.bookings()
                        .listRooms()
                        .forEach(System.out::println);

                    case "2" -> createBooking();

                    case "3" -> {
                        system.bookings().pay(bookingId());
                        System.out.println("Payment successful.");
                    }

                    case "4" -> {
                        system.history().execute(
                            new CheckInCommand(
                                system.bookings(),
                                bookingId()
                            )
                        );

                        System.out.println("Check-in successful.");
                    }

                    case "5" -> {
                        system.history().execute(
                            new CheckOutCommand(
                                system.bookings(),
                                system.housekeeping(),
                                bookingId()
                            )
                        );

                        System.out.println("Check-out successful.");
                    }

                    case "6" -> {

                        int id = bookingId();

                        system.history().execute(
                            new CancelBookingCommand(
                                system.bookings(), id
                            )
                        );

                        System.out.println(
                            "Refund: " + system.bookings()
                                .findBooking(id).getRefund()
                        );
                    }

                    case "7" -> {
                        system.bookings()
                            .markNoShow(bookingId());

                        System.out.println("Marked as no-show.");
                    }

                    case "8" -> system.bookings()
                        .listBookings()
                        .forEach(System.out::println);

                    case "9" -> {
                        system.history().undo();
                        System.out.println("Undo successful.");
                    }

                    case "10" -> {
                        system.history().redo();
                        System.out.println("Redo successful.");
                    }

                    case "0" -> {
                        return;
                    }

                    default -> invalidOption();
                }

            } catch (RuntimeException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }

    private void createBooking() {

        System.out.println("\n--- CREATE BOOKING ---");

        String name = read("Guest name: ");

        Email email = new Email(read("Email: "));

        String phone = read(
            "Phone (leave empty if none): "
        );

        Membership membership = Membership.valueOf(
            read("Membership (REGULAR/SILVER/GOLD): ")
                .toUpperCase(Locale.ROOT)
        );

        Guest guest = new Guest(
            name, email, phone, membership
        );

        system.bookings().listRooms()
            .forEach(System.out::println);

        int number = readInt("Room number: ");

        Room room = system.bookings().findRoom(number);

        LocalDate checkIn = LocalDate.parse(
            read("Check-in (YYYY-MM-DD): ")
        );

        LocalDate checkOut = LocalDate.parse(
            read("Check-out (YYYY-MM-DD): ")
        );

        DateRange dates = new DateRange(
            checkIn, checkOut
        );

        BookingBuilder builder =
            new BookingBuilder(nextBookingId)
                .guest(guest)
                .room(room)
                .dates(dates)
                .extraBed(yes("Extra bed (y/n): "))
                .airportPickup(yes("Airport pickup (y/n): "))
                .lateCheckout(yes("Late checkout (y/n): "))
                .specialRequests(read("Special requests: "));

        CreateBookingCommand command =
            new CreateBookingCommand(
                system.bookings(), builder
            );

        system.history().execute(command);

        nextBookingId++;

        System.out.println("Booking created successfully.");
        System.out.println(command.getBooking());
    }

    private void housekeepingMenu() {

        while (true) {

            System.out.println(
                "\n====== HOUSEKEEPING ======"
            );

            System.out.println("1. List cleaning tasks");
            System.out.println("2. Mark room as cleaned");
            System.out.println("0. Back");

            String option = read("Select option: ");

            try {

                switch (option) {

                    case "1" -> system.housekeeping()
                        .listTasks()
                        .forEach(System.out::println);

                    case "2" -> system.housekeeping()
                        .markCleaned(readInt("Task ID: "));

                    case "0" -> {
                        return;
                    }

                    default -> invalidOption();
                }

            } catch (RuntimeException e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }

    private void managerMenu() {

        while (true) {

            System.out.println(
                "\n========== MANAGER =========="
            );

            System.out.println("1. Change pricing policy");
            System.out.println("2. Change payment provider");
            System.out.println("3. Monthly report");
            System.out.println("4. Export monthly report");
            System.out.println("5. View audit log");
            System.out.println("6. List all bookings");
            System.out.println("0. Back");

            String option = read("Select option: ");

            try {

                switch (option) {

                    case "1" -> changePricing();

                    case "2" -> changePayment();

                    case "3" -> {

                        YearMonth month = YearMonth.parse(
                            read("Month (YYYY-MM): ")
                        );

                        System.out.println(
                            system.reports().generate(month)
                        );
                    }

                    case "4" -> {

                        YearMonth month = YearMonth.parse(
                            read("Month (YYYY-MM): ")
                        );

                        Path file = Path.of(
                            "report-" + month + ".txt"
                        );

                        system.reports().export(month, file);

                        System.out.println(
                            "Report saved: "
                            + file.toAbsolutePath()
                        );
                    }

                    case "5" -> system.audit()
                        .getEntries()
                        .forEach(System.out::println);

                    case "6" -> system.bookings()
                        .listBookings()
                        .forEach(System.out::println);

                    case "0" -> {
                        return;
                    }

                    default -> invalidOption();
                }

            } catch (Exception e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }

    private void changePricing() {

        String name = read(
            "Policy (STANDARD/RAMADAN): "
        ).toUpperCase(Locale.ROOT);

        PricingPolicy policy =
            system.policies().get(name);

        if (policy == null) {
            throw new IllegalArgumentException(
                "Unknown pricing policy"
            );
        }

        system.pricing().setPolicy(policy);

        system.audit().record(
            "Pricing policy changed to " + name
        );

        System.out.println(
            "Pricing policy changed successfully."
        );
    }

    private void changePayment() {

        String name = read(
            "Provider (PAYFAST/GLOBALPAY): "
        ).toUpperCase(Locale.ROOT);

        PaymentGateway gateway =
            system.gateways().get(name);

        if (gateway == null) {
            throw new IllegalArgumentException(
                "Unknown payment provider"
            );
        }

        system.payments().setGateway(gateway);

        system.audit().record(
            "Payment provider changed to " + name
        );

        System.out.println(
            "Payment provider changed successfully."
        );
    }

    private String read(String prompt) {

        System.out.print(prompt);
        return input.nextLine().trim();
    }

    private int readInt(String prompt) {
        return Integer.parseInt(read(prompt));
    }

    private int bookingId() {
        return readInt("Booking ID: ");
    }

    private boolean yes(String prompt) {

        while (true) {

            String value = read(prompt);

            if (value.equalsIgnoreCase("y")) {
                return true;
            }

            if (value.equalsIgnoreCase("n")) {
                return false;
            }

            System.out.println("Please enter y or n.");
        }
    }

    private void invalidOption() {
        System.out.println("Invalid option.");
    }
}
