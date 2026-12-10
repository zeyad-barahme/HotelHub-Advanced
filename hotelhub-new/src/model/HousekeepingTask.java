package model;

import java.util.Objects;

public final class HousekeepingTask {

    private final int id;
    private final Room room;
    private boolean completed;

    public HousekeepingTask(int id, Room room) {
        this.id = id;
        this.room = Objects.requireNonNull(room);
    }

    public int getId() {
        return id;
    }

    public Room getRoom() {
        return room;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void complete() {

        if (completed) {
            throw new IllegalStateException(
                "Task is already completed"
            );
        }

        room.clean();
        completed = true;
    }

    @Override
    public String toString() {

        return "Task #" + id
            + " | Room: " + room.getNumber()
            + " | "
            + (completed ? "COMPLETED" : "PENDING");
    }
}
