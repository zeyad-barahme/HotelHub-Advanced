package repository;

import model.HousekeepingTask;
import java.util.List;

public interface TaskRepository {

    void save(HousekeepingTask task);

    HousekeepingTask findById(int id);

    List<HousekeepingTask> findAll();

    void delete(int id);
}
