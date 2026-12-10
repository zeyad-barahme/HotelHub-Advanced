package pricing;

import model.Booking;
import java.math.BigDecimal;

public interface PriceCalculator {

    BigDecimal calculate(Booking booking);
}
