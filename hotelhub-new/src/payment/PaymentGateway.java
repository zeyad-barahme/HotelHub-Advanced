package payment;

import model.Money;

public interface PaymentGateway {

    PaymentReceipt pay(Money amount, String reference);

    void refund(PaymentReceipt receipt, Money amount);
}
