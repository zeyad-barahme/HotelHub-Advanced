package pricing;

import model.Booking;
import java.math.BigDecimal;

public interface PricingPolicy {

    BigDecimal adjust(
        Booking booking, BigDecimal subtotal
    );
}
