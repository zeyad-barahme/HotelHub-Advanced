package payment;

import model.Money;
import java.util.Objects;

public final class PaymentReceipt {

    private final String transactionId;
    private final Money amount;
    private final PaymentGateway provider;

    public PaymentReceipt(
            String transactionId,
            Money amount,
            PaymentGateway provider) {

        this.transactionId =
            Objects.requireNonNull(transactionId);

        this.amount =
            Objects.requireNonNull(amount);

        this.provider =
            Objects.requireNonNull(provider);
    }

    public String getTransactionId() {
        return transactionId;
    }

    public Money getAmount() {
        return amount;
    }

    public PaymentGateway getProvider() {
        return provider;
    }
}
