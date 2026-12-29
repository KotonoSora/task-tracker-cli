package com.tests;

import java.util.List;
import java.util.Map;

import models.Task;
import models.TaskStatus;
import services.TaskManager;

import static com.tests.TestAssert.*;

final class TaskManagerTest {

    private TaskManagerTest() {
    }

    private static Task task(int id, String description, TaskStatus status) {
        return new Task(
                id,
                description,
                status,
                "2000-01-01 00:00:00",
                "2000-01-01 00:00:00");
    }

    static void testAddAssignsIdAndTrims() {
        TaskManager manager = new TaskManager(List.of());
        Task first = manager.add("  Buy groceries  ");

        assertEquals(1, first.id(), "first id");
        assertEquals("Buy groceries", first.description(), "description trimmed");
        assertEquals(TaskStatus.TODO, first.status(), "initial status");
        assertEquals(first.createdAt(), first.updatedAt(), "createdAt equals updatedAt");
        assertTrue(
                first.createdAt().matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"),
                "timestamp format");

        Task second = manager.add("Read book");
        assertEquals(2, second.id(), "second id");
    }

    static void testAddRejectsBlank() {
        TaskManager manager = new TaskManager(List.of());

        for (String invalid : new String[] {null, "", "   "}) {
            Throwable error = assertThrows(
                    IllegalArgumentException.class,
                    () -> manager.add(invalid),
                    "blank description");
            assertContains(error.getMessage(), "Description cannot be blank", "blank message");
        }

        assertTrue(manager.all().isEmpty(), "no task added on failure");
    }

    static void testUpdatePreservesFieldsAndRefreshesUpdatedAt() {
        Task original = new Task(
                5,
                "old",
                TaskStatus.TODO,
                "1900-01-01 00:00:00",
                "1900-01-01 00:00:00");
        TaskManager manager = new TaskManager(List.of(original));

        Task updated = manager.update(5, "  new description  ");

        assertEquals(5, updated.id(), "id preserved");
        assertEquals("new description", updated.description(), "description updated");
        assertEquals(TaskStatus.TODO, updated.status(), "status preserved");
        assertEquals(original.createdAt(), updated.createdAt(), "createdAt preserved");
        assertNotEquals(original.updatedAt(), updated.updatedAt(), "updatedAt refreshed");
        assertTrue(
                updated.updatedAt().matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"),
                "updatedAt format");
        assertEquals(updated, manager.all().get(0), "manager state updated");

        Throwable error = assertThrows(
                IllegalArgumentException.class,
                () -> manager.update(99, "x"),
                "unknown id");
        assertContains(error.getMessage(), "Task not found with ID: 99", "unknown id message");
    }

    static void testMarkStatuses() {
        Task original = new Task(
                1,
                "task",
                TaskStatus.TODO,
                "1900-01-01 00:00:00",
                "1900-01-01 00:00:00");
        TaskManager manager = new TaskManager(List.of(original));

        Task inProgress = manager.mark(1, TaskStatus.IN_PROGRESS);
        assertEquals(TaskStatus.IN_PROGRESS, inProgress.status(), "in progress status");
        assertEquals("task", inProgress.description(), "description preserved");
        assertEquals(original.createdAt(), inProgress.createdAt(), "createdAt preserved");
        assertNotEquals(original.updatedAt(), inProgress.updatedAt(), "updatedAt refreshed");

        Task done = manager.mark(1, TaskStatus.DONE);
        assertEquals(TaskStatus.DONE, done.status(), "done status");

        assertThrows(
                IllegalArgumentException.class,
                () -> manager.mark(2, TaskStatus.DONE),
                "missing id");
    }

    static void testDeleteRemovesAndUnknownThrows() {
        TaskManager manager = new TaskManager(List.of(
                task(2, "two", TaskStatus.TODO),
                task(1, "one", TaskStatus.TODO)));

        Task deleted = manager.delete(2);
        assertEquals(2, deleted.id(), "deleted id");
        assertEquals(1, manager.all().size(), "one task remains");
        assertEquals(1, manager.all().get(0).id(), "remaining task");

        Throwable error = assertThrows(
                IllegalArgumentException.class,
                () -> manager.delete(2),
                "delete missing");
        assertContains(error.getMessage(), "Task not found with ID: 2", "missing message");
    }

    static void testListWithStatusPreservesInsertionOrder() {
        TaskManager manager = new TaskManager(List.of(
                task(3, "a", TaskStatus.TODO),
                task(1, "b", TaskStatus.DONE),
                task(2, "c", TaskStatus.TODO)));

        List<Integer> todoIds = manager.listWithStatus(TaskStatus.TODO)
                .stream()
                .map(Task::id)
                .toList();
        assertEquals(List.of(3, 2), todoIds, "todo order");
        assertEquals(1, manager.listWithStatus(TaskStatus.DONE).size(), "done count");
        assertTrue(manager.listWithStatus(TaskStatus.IN_PROGRESS).isEmpty(), "empty in-progress");
    }

    static void testSearchCaseInsensitiveAndBlank() {
        TaskManager manager = new TaskManager(List.of(
                task(1, "Buy GROCERIES", TaskStatus.TODO),
                task(2, "Read book", TaskStatus.TODO),
                task(3, "Groceries list", TaskStatus.TODO)));

        List<Integer> matchIds = manager.search("grocer")
                .stream()
                .map(Task::id)
                .toList();
        assertEquals(List.of(1, 3), matchIds, "case-insensitive substring matches");
        assertEquals(
                List.of(2),
                manager.search("  BOOK  ").stream().map(Task::id).toList(),
                "trimmed keyword match");
        assertTrue(manager.search("zzz").isEmpty(), "no matches");

        assertThrows(
                IllegalArgumentException.class,
                () -> manager.search("   "),
                "blank search");
        assertThrows(
                IllegalArgumentException.class,
                () -> manager.search(null),
                "null search");
    }

    static void testClearDone() {
        TaskManager manager = new TaskManager(List.of(
                task(1, "todo", TaskStatus.TODO),
                task(2, "done", TaskStatus.DONE),
                task(3, "done2", TaskStatus.DONE),
                task(4, "active", TaskStatus.IN_PROGRESS)));

        assertEquals(2, manager.clearDone(), "removed count");
        assertEquals(
                List.of(1, 4),
                manager.all().stream().map(Task::id).toList(),
                "remaining ids");
        assertEquals(0, manager.clearDone(), "second clear");
    }

    static void testStatusCounts() {
        TaskManager manager = new TaskManager(List.of(
                task(1, "todo", TaskStatus.TODO),
                task(2, "done", TaskStatus.DONE),
                task(3, "done2", TaskStatus.DONE)));

        Map<TaskStatus, Long> counts = manager.statusCounts();
        assertEquals(1L, counts.get(TaskStatus.TODO), "todo count");
        assertEquals(0L, counts.get(TaskStatus.IN_PROGRESS), "in-progress count zero");
        assertEquals(2L, counts.get(TaskStatus.DONE), "done count");
    }

    static void testDuplicateIdsRejected() {
        Throwable error = assertThrows(
                IllegalArgumentException.class,
                () -> new TaskManager(List.of(
                        task(1, "a", TaskStatus.TODO),
                        task(1, "b", TaskStatus.DONE))),
                "duplicate ids");
        assertContains(error.getMessage(), "Duplicate task ID: 1", "duplicate message");
    }

    static void testNextIdContinuesFromMax() {
        TaskManager manager = new TaskManager(List.of(
                task(4, "four", TaskStatus.TODO),
                task(2, "two", TaskStatus.TODO)));

        assertEquals(5, manager.add("five").id(), "next id");
    }

    static void testIdOverflowGuard() {
        TaskManager manager = new TaskManager(List.of(
                new Task(
                        Integer.MAX_VALUE,
                        "max",
                        TaskStatus.TODO,
                        "2000-01-01 00:00:00",
                        "2000-01-01 00:00:00")));

        Throwable error = assertThrows(
                IllegalArgumentException.class,
                () -> manager.add("overflow"),
                "id overflow");
        assertContains(error.getMessage(), "Task ID limit reached", "overflow message");
        assertEquals(1, manager.all().size(), "existing task retained");
    }
}
