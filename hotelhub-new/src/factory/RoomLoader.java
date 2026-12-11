package factory;

import model.Room;
import model.RoomStatus;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public final class RoomLoader {

    private final Map<String, RoomFactory> factories;

    public RoomLoader(Map<String, RoomFactory> factories) {
        this.factories = Map.copyOf(factories);
    }

    public List<Room> load(Path path) throws IOException {

        List<Room> rooms = new ArrayList<>();
        Set<Integer> numbers = new HashSet<>();

        for (String rawLine : Files.readAllLines(path)) {

            String line = rawLine.trim();

            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            String[] parts = line.split(";", -1);

            if (parts.length < 2 || parts.length > 3) {
                throw new IllegalArgumentException(
                    "Invalid room configuration: " + line
                );
            }

            String type = parts[0].trim()
                .toUpperCase(Locale.ROOT);

            int number = Integer.parseInt(parts[1].trim());

            RoomStatus status = parts.length == 3
                ? RoomStatus.valueOf(
                    parts[2].trim().toUpperCase(Locale.ROOT)
                )
                : RoomStatus.AVAILABLE;

            RoomFactory factory = factories.get(type);

            if (factory == null) {
                throw new IllegalArgumentException(
                    "Unknown room type: " + type
                );
            }

            if (!numbers.add(number)) {
                throw new IllegalArgumentException(
                    "Duplicate room number: " + number
                );
            }

            rooms.add(factory.create(number, status));
        }

        return List.copyOf(rooms);
    }
}
