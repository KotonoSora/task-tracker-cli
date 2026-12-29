package services;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import models.Task;
import models.TaskStatus;

public final class TaskManager {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Map<Integer, Task> tasks = new LinkedHashMap<>();
    private int nextId;

    public TaskManager(List<Task> tasks) {
        for (Task task : tasks) {
            if (this.tasks.putIfAbsent(task.id(), task) != null) {
                throw new IllegalArgumentException(
                        "Duplicate task ID: " + task.id());
            }
        }

        int maxId = this.tasks.keySet().stream()
                .mapToInt(Integer::intValue)
                .max()
                .orElse(0);

        this.nextId = maxId == Integer.MAX_VALUE
                ? 0
                : maxId + 1;
    }

    public List<Task> all() {
        return List.copyOf(tasks.values());
    }

    public List<Task> listWithStatus(TaskStatus status) {
        return tasks.values().stream()
                .filter(t -> t.status() == status)
                .toList();
    }

    public List<Task> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException("Search keyword cannot be blank");
        }

        String needle = keyword.strip().toLowerCase(Locale.ROOT);

        return tasks.values().stream()
                .filter(t -> t.description()
                        .toLowerCase(Locale.ROOT)
                        .contains(needle))
                .toList();
    }

    public Map<TaskStatus, Long> statusCounts() {
        Map<TaskStatus, Long> counts = new EnumMap<>(TaskStatus.class);

        for (TaskStatus status : TaskStatus.values()) {
            counts.put(status, 0L);
        }

        for (Task task : tasks.values()) {
            counts.merge(task.status(), 1L, Long::sum);
        }

        return counts;
    }

    public int clearDone() {
        int removed = 0;
        Iterator<Task> iterator = tasks.values().iterator();

        while (iterator.hasNext()) {
            if (iterator.next().status() == TaskStatus.DONE) {
                iterator.remove();
                removed++;
            }
        }

        return removed;
    }

    public Task add(String description) {
        String text = requireText(description);
        String now = now();
        int id = allocateId();
        Task task = new Task(id, text, TaskStatus.TODO, now, now);
        tasks.put(id, task);
        return task;
    }

    private int allocateId() {
        if (nextId <= 0) {
            throw new IllegalArgumentException("Task ID limit reached");
        }

        int id = nextId;
        nextId = id == Integer.MAX_VALUE ? 0 : id + 1;
        return id;
    }

    public Task update(int id, String description) {
        String text = requireText(description);
        Task existing = require(id);
        Task updated = existing.withDescription(text, now());
        tasks.put(id, updated);
        return updated;
    }

    public Task mark(int id, TaskStatus status) {
        Task existing = require(id);
        Task updated = existing.withStatus(status, now());
        tasks.put(id, updated);
        return updated;
    }

    public Task delete(int id) {
        Task removed = tasks.remove(id);

        if (removed == null) {
            throw new IllegalArgumentException("Task not found with ID: " + id);
        }

        return removed;
    }

    private static String now() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS).format(FORMAT);
    }

    private static String requireText(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Description cannot be blank");
        }
        return text.strip();
    }

    private Task require(int id) {
        Task task = tasks.get(id);

        if (task == null) {
            throw new IllegalArgumentException("Task not found with ID: " + id);
        }

        return task;
    }
}
