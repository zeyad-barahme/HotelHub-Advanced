package pricing;

import model.Booking;
import java.math.BigDecimal;

public final class BasePriceCalculator
        implements PriceCalculator {

    @Override
    public BigDecimal calculate(Booking booking) {
        return booking.getRoom()
            .calculateCharge(booking.getNights());
    }
}
