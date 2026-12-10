package payment;

import com.thirdparty.PayFastClient;
import exception.PaymentException;
import model.Money;

import java.util.Objects;
import java.util.UUID;

public final class PayFastAdapter
        implements PaymentGateway {

    private final PayFastClient client;
    private final String merchantKey;

    public PayFastAdapter(
            PayFastClient client,
            String merchantKey) {

        this.client = Objects.requireNonNull(client);
        this.merchantKey =
            Objects.requireNonNull(merchantKey);
    }

    private long toCents(Money amount) {
        try {
            return amount.getAmount()
                .movePointRight(2)
                .longValueExact();
        } catch (ArithmeticException e) {
            throw new PaymentException(
                "Payment amount is out of range"
            );
        }
    }

    @Override
    public PaymentReceipt pay(
            Money amount, String reference) {

        int result = client.makeTxn(
            merchantKey,
            toCents(amount),
            "USD"
        );

        if (result == 451) {
            throw new PaymentException(
                "PayFast declined: transaction exceeds 5000.00"
            );
        }

        if (result != 0) {
            throw new PaymentException(
                "PayFast declined the payment"
            );
        }

        return new PaymentReceipt(
            "PF-" + UUID.randomUUID(),
            amount,
            this
        );
    }

    @Override
    public void refund(
            PaymentReceipt receipt, Money amount) {

        if (amount.getAmount().signum() == 0) {
            return;
        }

        int result = client.reverseTxn(
            merchantKey,
            toCents(amount)
        );

        if (result != 0) {
            throw new PaymentException(
                "PayFast refund failed"
            );
        }
    }
}
