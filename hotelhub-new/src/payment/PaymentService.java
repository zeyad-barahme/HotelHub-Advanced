package payment;

import model.Booking;
import model.Money;
import exception.PaymentException;

import java.util.Objects;

public final class PaymentService {

    private PaymentGateway gateway;

    public PaymentService(PaymentGateway gateway) {
        this.gateway = Objects.requireNonNull(gateway);
    }

    public void setGateway(PaymentGateway gateway) {
        this.gateway = Objects.requireNonNull(gateway);
    }

    public PaymentReceipt pay(Booking booking) {

        return gateway.pay(
            booking.getTotal(),
            "BOOKING-" + booking.getId()
        );
    }

    public void refund(
            PaymentReceipt receipt, Money amount) {

        Objects.requireNonNull(receipt);
        Objects.requireNonNull(amount);

        if (amount.getAmount().compareTo(
                receipt.getAmount().getAmount()) > 0) {

            throw new PaymentException(
                "Refund cannot exceed the original payment"
            );
        }

        if (amount.getAmount().signum() == 0) {
            return;
        }

        receipt.getProvider().refund(receipt, amount);
    }
}
