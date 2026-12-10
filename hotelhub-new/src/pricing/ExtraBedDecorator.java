package pricing;

import model.Booking;
import java.math.BigDecimal;

public final class ExtraBedDecorator
        extends ExtraDecorator {

    private static final BigDecimal RATE =
        new BigDecimal("15.00");

    public ExtraBedDecorator(PriceCalculator wrapped) {
        super(wrapped);
    }

    @Override
    public BigDecimal calculate(Booking booking) {
        return wrapped.calculate(booking)
            .add(RATE.multiply(
                BigDecimal.valueOf(booking.getNights())
            ));
    }
}
