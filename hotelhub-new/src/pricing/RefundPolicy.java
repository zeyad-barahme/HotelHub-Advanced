package pricing;

import model.Booking;
import model.Money;
import java.time.LocalDate;

public interface RefundPolicy {

    Money calculate(Booking booking, LocalDate today);
}
