package payment;

import com.thirdparty.GlobalPayGateway;
import exception.PaymentException;
import model.Money;

import java.math.BigDecimal;
import java.util.Objects;

public final class GlobalPayAdapter
        implements PaymentGateway {

    private final GlobalPayGateway gateway;
    private final String apiToken;

    public GlobalPayAdapter(
            GlobalPayGateway gateway,
            String apiToken) {

        this.gateway = Objects.requireNonNull(gateway);
        this.apiToken = Objects.requireNonNull(apiToken);
    }

    @Override
    public PaymentReceipt pay(
            Money amount, String reference) {

        try {
            String transactionId = gateway.charge(
                apiToken,
                amount.getAmount(),
                "USD",
                reference
            );

            return new PaymentReceipt(
                transactionId,
                amount,
                this
            );

        } catch (GlobalPayGateway.GlobalPayException e) {

            if (amount.getAmount().compareTo(
                    new BigDecimal("3000.00")) > 0) {

                throw new PaymentException(
                    "GlobalPay declined: transaction exceeds 3000.00"
                );
            }

            throw new PaymentException(
                "GlobalPay declined the payment"
            );
        }
    }

    @Override
    public void refund(
            PaymentReceipt receipt, Money amount) {

        if (amount.getAmount().signum() == 0) {
            return;
        }

        try {
            gateway.refund(
                apiToken,
                receipt.getTransactionId(),
                amount.getAmount()
            );

        } catch (GlobalPayGateway.GlobalPayException e) {

            throw new PaymentException(
                "GlobalPay refund failed"
            );
        }
    }
}
