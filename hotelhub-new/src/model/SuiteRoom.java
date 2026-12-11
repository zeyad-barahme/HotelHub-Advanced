package model;

import java.math.BigDecimal;

public final class SuiteRoom extends Room {

    private static final BigDecimal RATE =
        new BigDecimal("150.00");

    private static final BigDecimal BUTLER =
        new BigDecimal("30.00");

    private static final BigDecimal WELCOME_BASKET =
        new BigDecimal("25.00");

    public SuiteRoom(int number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public String getType() {
        return "SUITE";
    }

    @Override
    public BigDecimal calculateCharge(long nights) {
        return RATE.add(BUTLER)
            .multiply(BigDecimal.valueOf(nights))
            .add(WELCOME_BASKET);
    }
}
