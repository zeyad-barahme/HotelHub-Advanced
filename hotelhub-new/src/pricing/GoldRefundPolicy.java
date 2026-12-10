package pricing;

import model.Booking;
import model.Money;
import java.time.LocalDate;

public final class GoldRefundPolicy
        implements RefundPolicy {

    @Override
    public Money calculate(
            Booking booking, LocalDate today) {

        return booking.getTotal();
    }
}
