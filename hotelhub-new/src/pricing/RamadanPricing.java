package pricing;

import model.Booking;
import java.math.BigDecimal;

public final class RamadanPricing
        implements PricingPolicy {

    private static final BigDecimal DISCOUNT =
        new BigDecimal("0.85");

    @Override
    public BigDecimal adjust(
            Booking booking, BigDecimal subtotal) {

        return subtotal.multiply(DISCOUNT);
    }
}
