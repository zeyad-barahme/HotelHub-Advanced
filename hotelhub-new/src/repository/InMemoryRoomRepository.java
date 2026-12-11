package repository;

import model.Room;
import java.util.*;

public final class InMemoryRoomRepository
        implements RoomRepository {

    private final Map<Integer, Room> rooms =
        new LinkedHashMap<>();

    @Override
    public void save(Room room) {
        rooms.put(room.getNumber(), room);
    }

    @Override
    public Room findByNumber(int number) {
        return rooms.get(number);
    }

    @Override
    public List<Room> findAll() {
        return List.copyOf(rooms.values());
    }
}
