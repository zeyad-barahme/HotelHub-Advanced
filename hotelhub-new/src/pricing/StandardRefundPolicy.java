package pricing;

import model.Booking;
import model.Money;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class StandardRefundPolicy
        implements RefundPolicy {

    @Override
    public Money calculate(
            Booking booking, LocalDate today) {

        long days = ChronoUnit.DAYS.between(
            today,
            booking.getDates().getCheckIn()
        );

        BigDecimal rate;

        if (days >= 7) {
            rate = BigDecimal.ONE;
        } else if (days >= 2) {
            rate = new BigDecimal("0.50");
        } else {
            rate = BigDecimal.ZERO;
        }

        return new Money(
            booking.getTotal().getAmount().multiply(rate)
        );
    }
}
