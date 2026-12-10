package model;

import java.math.BigDecimal;
import java.util.Objects;
import exception.RoomNotAvailableException;

public abstract class Room {

    private final int number;
    private RoomStatus status;

    protected Room(int number, RoomStatus status) {
        if (number <= 0) {
            throw new IllegalArgumentException(
                "Invalid room number"
            );
        }

        this.number = number;
        this.status = Objects.requireNonNull(status);
    }

    public int getNumber() {
        return number;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public abstract String getType();

    public abstract BigDecimal calculateCharge(long nights);

    public void occupy() {
        requireStatus(RoomStatus.AVAILABLE);
        status = RoomStatus.OCCUPIED;
    }

    public void markDirty() {
        requireStatus(RoomStatus.OCCUPIED);
        status = RoomStatus.DIRTY;
    }

    public void clean() {
        requireStatus(RoomStatus.DIRTY);
        status = RoomStatus.AVAILABLE;
    }

    private void requireStatus(RoomStatus expected) {
        if (status != expected) {
            throw new RoomNotAvailableException(
                "Room " + number + " is " + status
                + "; expected " + expected
            );
        }
    }

    @Override
    public String toString() {
        return number + " - " + getType() + " - " + status;
    }

    public void undoOccupy() {
        requireStatus(RoomStatus.OCCUPIED);
        status = RoomStatus.AVAILABLE;
    }

    public void undoMarkDirty() {
        requireStatus(RoomStatus.DIRTY);
        status = RoomStatus.OCCUPIED;
    }

}
