package pricing;

import model.Booking;
import model.Money;

import java.math.BigDecimal;
import java.util.Objects;

public final class PricingService {

    private static final BigDecimal VAT =
        new BigDecimal("1.16");

    private final PriceCalculator baseCalculator;
    private PricingPolicy policy;

    public PricingService(
            PriceCalculator baseCalculator,
            PricingPolicy policy) {

        this.baseCalculator =
            Objects.requireNonNull(baseCalculator);

        this.policy =
            Objects.requireNonNull(policy);
    }

    public void setPolicy(PricingPolicy policy) {
        this.policy = Objects.requireNonNull(policy);
    }

    public Money calculateTotal(Booking booking) {

        PriceCalculator calculator = baseCalculator;

        if (booking.hasExtraBed()) {
            calculator =
                new ExtraBedDecorator(calculator);
        }

        if (booking.hasAirportPickup()) {
            calculator =
                new AirportPickupDecorator(calculator);
        }

        if (booking.hasLateCheckout()) {
            calculator =
                new LateCheckoutDecorator(calculator);
        }

        BigDecimal subtotal =
            calculator.calculate(booking);

        BigDecimal adjusted =
            policy.adjust(booking, subtotal);

        return new Money(adjusted.multiply(VAT));
    }
}
