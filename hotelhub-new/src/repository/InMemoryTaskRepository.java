package repository;

import model.HousekeepingTask;
import java.util.*;

public final class InMemoryTaskRepository
        implements TaskRepository {

    private final Map<Integer, HousekeepingTask> tasks =
        new LinkedHashMap<>();

    @Override
    public void save(HousekeepingTask task) {
        tasks.put(task.getId(), task);
    }

    @Override
    public HousekeepingTask findById(int id) {
        return tasks.get(id);
    }

    @Override
    public List<HousekeepingTask> findAll() {
        return List.copyOf(tasks.values());
    }

    @Override
    public void delete(int id) {
        tasks.remove(id);
    }
}
