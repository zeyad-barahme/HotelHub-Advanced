package model;

import java.math.BigDecimal;

public final class DoubleRoom extends Room {

    private static final BigDecimal RATE =
        new BigDecimal("80.00");

    private static final BigDecimal BREAKFAST =
        new BigDecimal("10.00");

    public DoubleRoom(int number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public String getType() {
        return "DOUBLE";
    }

    @Override
    public BigDecimal calculateCharge(long nights) {
        return RATE.add(BREAKFAST)
            .multiply(BigDecimal.valueOf(nights));
    }
}
