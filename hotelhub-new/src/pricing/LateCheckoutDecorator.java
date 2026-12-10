package pricing;

import model.Booking;
import java.math.BigDecimal;

public final class LateCheckoutDecorator
        extends ExtraDecorator {

    private static final BigDecimal RATE =
        new BigDecimal("25.00");

    public LateCheckoutDecorator(
            PriceCalculator wrapped) {
        super(wrapped);
    }

    @Override
    public BigDecimal calculate(Booking booking) {
        return wrapped.calculate(booking).add(RATE);
    }
}
