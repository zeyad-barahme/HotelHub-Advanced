package factory;

import model.Room;
import model.RoomStatus;

public abstract class RoomFactory {

    public abstract Room create(
        int number, RoomStatus status
    );
}
