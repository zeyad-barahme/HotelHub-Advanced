package ui;

import model.*;
import factory.*;
import pricing.*;
import payment.*;
import repository.*;
import notification.*;
import service.*;
import command.*;

import com.thirdparty.PayFastClient;
import com.thirdparty.GlobalPayGateway;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.nio.file.Path;
import java.io.IOException;
import java.util.Map;
import java.util.Locale;

public final class Main {

    public record Components(
        BookingService bookings,
        HousekeepingService housekeeping,
        ReportService reports,
        PricingService pricing,
        PaymentService payments,
        CommandHistory history,
        AuditLog audit,
        Map<String, PricingPolicy> policies,
        Map<String, PaymentGateway> gateways,
        Clock clock
    ) {}

    public static Components createSystem(
            Clock clock, Path roomFile)
            throws IOException {

        RoomRepository rooms =
            new InMemoryRoomRepository();

        BookingRepository bookings =
            new InMemoryBookingRepository();

        TaskRepository tasks =
            new InMemoryTaskRepository();

        Map<String, RoomFactory> factories = Map.of(
            "SINGLE", new SingleRoomFactory(),
            "DOUBLE", new DoubleRoomFactory(),
            "SUITE", new SuiteRoomFactory()
        );

        RoomLoader loader = new RoomLoader(factories);

        for (Room room : loader.load(roomFile)) {
            rooms.save(room);
        }

        Map<String, PricingPolicy> policies = Map.of(
            "STANDARD", new StandardPricing(),
            "RAMADAN", new RamadanPricing()
        );

        PricingService pricing = new PricingService(
            new BasePriceCalculator(),
            policies.get("STANDARD")
        );

        Map<String, PaymentGateway> gateways = Map.of(
            "PAYFAST", new PayFastAdapter(
                new PayFastClient(), "hotel-demo-key"
            ),
            "GLOBALPAY", new GlobalPayAdapter(
                new GlobalPayGateway(), "hotel-demo-token"
            )
        );

        String provider = System.getenv()
            .getOrDefault("HOTELHUB_PAYMENT", "PAYFAST")
            .trim().toUpperCase(Locale.ROOT);

        PaymentGateway initialGateway =
            gateways.get(provider);

        if (initialGateway == null) {
            throw new IllegalArgumentException(
                "Unknown payment provider: " + provider
            );
        }

        PaymentService payments =
            new PaymentService(initialGateway);

        RefundPolicy standardRefund =
            new StandardRefundPolicy();

        Map<Membership, RefundPolicy> refundPolicies =
            Map.of(
                Membership.REGULAR, standardRefund,
                Membership.SILVER, standardRefund,
                Membership.GOLD, new GoldRefundPolicy()
            );

        AuditLog audit = new AuditLog();

        HousekeepingService housekeeping =
            new HousekeepingService(tasks);

        EventPublisher events = new EventPublisher();

        events.subscribe(new EmailObserver());
        events.subscribe(new SmsObserver());
        events.subscribe(
            new HousekeepingObserver(housekeeping)
        );
        events.subscribe(new AuditObserver(audit));

        BookingService bookingService =
            new BookingService(
                bookings,
                rooms,
                pricing,
                payments,
                events,
                refundPolicies,
                clock
            );

        ReportService reports =
            new ReportService(bookings, rooms);

        CommandHistory history =
            new CommandHistory(audit);

        return new Components(
            bookingService,
            housekeeping,
            reports,
            pricing,
            payments,
            history,
            audit,
            policies,
            gateways,
            clock
        );
    }

    public static void main(String[] args)
            throws IOException {

        Clock clock = Clock.systemDefaultZone();

        if (args.length > 0) {

            ZoneId zone = ZoneId.systemDefault();

            clock = Clock.fixed(
                LocalDate.parse(args[0])
                    .atStartOfDay(zone).toInstant(),
                zone
            );
        }

        Components system = createSystem(
            clock, Path.of("rooms.txt")
        );

        new ConsoleMenu(system).run();
    }
}
