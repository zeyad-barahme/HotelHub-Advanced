package service;

import model.Booking;
import model.HousekeepingTask;
import repository.TaskRepository;
import exception.InvalidTaskException;

import java.util.List;
import java.util.Objects;

public final class HousekeepingService {

    private final TaskRepository tasks;

    public HousekeepingService(TaskRepository tasks) {
        this.tasks = Objects.requireNonNull(tasks);
    }

    public void createTask(Booking booking) {

        HousekeepingTask task = new HousekeepingTask(
            booking.getId(),
            booking.getRoom()
        );

        tasks.save(task);

        System.out.println(
            "[HOUSEKEEPING] Task created for room "
            + booking.getRoom().getNumber()
        );
    }

    public List<HousekeepingTask> listTasks() {
        return tasks.findAll();
    }

    public HousekeepingTask findTask(int id) {
        return tasks.findById(id);
    }

    public void markCleaned(int id) {

        HousekeepingTask task = tasks.findById(id);

        if (task == null) {
            throw new InvalidTaskException(
                "Cleaning task not found: " + id
            );
        }

        if (task.isCompleted()) {
            throw new InvalidTaskException(
                "Task is already completed"
            );
        }

        task.complete();

        System.out.println(
            "[HOUSEKEEPING] Room "
            + task.getRoom().getNumber()
            + " cleaned"
        );
    }

    public void removeTask(int id) {
        tasks.delete(id);
    }
}
