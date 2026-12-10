package factory;

import model.Room;
import model.RoomStatus;
import model.SuiteRoom;

public final class SuiteRoomFactory extends RoomFactory {

    @Override
    public Room create(int number, RoomStatus status) {
        return new SuiteRoom(number, status);
    }
}
