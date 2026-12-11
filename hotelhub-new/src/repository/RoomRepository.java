package repository;

import model.Room;
import java.util.List;

public interface RoomRepository {

    void save(Room room);

    Room findByNumber(int number);

    List<Room> findAll();
}
