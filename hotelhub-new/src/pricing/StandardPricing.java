package pricing;

import model.Booking;
import model.Membership;

import java.math.BigDecimal;
import java.time.Month;
import java.util.Map;

public final class StandardPricing
        implements PricingPolicy {

    private static final BigDecimal SUMMER =
        new BigDecimal("1.20");

    private static final BigDecimal LONG_STAY =
        new BigDecimal("0.90");

    private static final Map<Membership, BigDecimal>
        MEMBERSHIP_DISCOUNTS = Map.of(
            Membership.REGULAR, BigDecimal.ONE,
            Membership.SILVER, new BigDecimal("0.95"),
            Membership.GOLD, new BigDecimal("0.90")
        );

    @Override
    public BigDecimal adjust(
            Booking booking, BigDecimal subtotal) {

        BigDecimal result = subtotal;

        Month month = booking.getDates()
            .getCheckIn().getMonth();

        if (month == Month.JULY ||
            month == Month.AUGUST) {

            result = result.multiply(SUMMER);
        }

        if (booking.getNights() >= 7) {
            result = result.multiply(LONG_STAY);
        }

        return result.multiply(
            MEMBERSHIP_DISCOUNTS.get(
                booking.getGuest().getMembership()
            )
        );
    }
}
