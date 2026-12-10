package model;

import java.math.BigDecimal;

public final class SingleRoom extends Room {

    private static final BigDecimal RATE =
        new BigDecimal("50.00");

    public SingleRoom(int number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public String getType() {
        return "SINGLE";
    }

    @Override
    public BigDecimal calculateCharge(long nights) {
        return RATE.multiply(BigDecimal.valueOf(nights));
    }
}
