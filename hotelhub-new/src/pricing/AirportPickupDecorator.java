package pricing;

import model.Booking;
import java.math.BigDecimal;

public final class AirportPickupDecorator
        extends ExtraDecorator {

    private static final BigDecimal RATE =
        new BigDecimal("20.00");

    public AirportPickupDecorator(
            PriceCalculator wrapped) {
        super(wrapped);
    }

    @Override
    public BigDecimal calculate(Booking booking) {
        return wrapped.calculate(booking).add(RATE);
    }
}
