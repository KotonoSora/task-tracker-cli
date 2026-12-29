package com.tests;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import exception.JsonParserException;
import models.Task;
import models.TaskStatus;
import storage.TaskStorage;
import utils.JsonUtils;

import static com.tests.TestAssert.*;

final class TaskStorageTest {

    private TaskStorageTest() {
    }

    private static Task task(int id, String description, TaskStatus status) {
        return new Task(
                id,
                description,
                status,
                "2000-01-01 00:00:00",
                "2000-01-01 00:00:00");
    }

    private static void writeFixture(Path path, String content) throws IOException {
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        Files.writeString(path, content);
    }

    static void testLoadMissingReturnsEmpty() throws Exception {
        try (TempDir temp = TempDir.create()) {
            Path file = temp.path().resolve("data/tasks.json");
            TaskStorage storage = new TaskStorage(file);

            assertTrue(storage.load().isEmpty(), "missing store is empty");
            assertFalse(Files.exists(file), "load does not create file");
        }
    }

    static void testSaveAndLoadRoundTrip() throws Exception {
        try (TempDir temp = TempDir.create()) {
            Path file = temp.path().resolve("data/tasks.json");
            TaskStorage storage = new TaskStorage(file);
            List<Task> tasks = List.of(
                    task(1, "Buy groceries", TaskStatus.TODO),
                    task(2, "Cook dinner", TaskStatus.IN_PROGRESS),
                    task(3, "Eat", TaskStatus.DONE));

            storage.save(tasks);

            assertTrue(Files.exists(file), "file created");
            String content = Files.readString(file);
            assertContains(content, "\"id\": 1", "pretty JSON id field");
            assertContains(content, "\"status\": 0", "JSON status code");
            assertEquals(tasks, storage.load(), "round-trip tasks");
        }
    }

    static void testSaveCreatesDirectoriesAndCleansTempFiles() throws Exception {
        try (TempDir temp = TempDir.create()) {
            Path file = temp.path().resolve("nested/deep/tasks.json");
            TaskStorage storage = new TaskStorage(file);

            storage.save(List.of(task(1, "one", TaskStatus.TODO)));

            assertTrue(Files.exists(file), "nested file created");
            List<Path> files;
            try (var stream = Files.list(file.getParent())) {
                files = stream.toList();
            }
            assertEquals(1, files.size(), "only final file remains");
            assertEquals("tasks.json", files.get(0).getFileName().toString(), "final filename");
        }
    }

    static void testExtraFieldsIgnoredAndNotPreserved() throws Exception {
        try (TempDir temp = TempDir.create()) {
            Path file = temp.path().resolve("data/tasks.json");
            writeFixture(file,
                    """
                    [
                      {
                        "id": 1,
                        "description": "x",
                        "status": 0,
                        "createdAt": "a",
                        "updatedAt": "b",
                        "extra": "drop-me"
                      }
                    ]
                    """);
            TaskStorage storage = new TaskStorage(file);
            List<Task> loaded = storage.load();

            assertEquals(1, loaded.size(), "loaded count");
            assertEquals("x", loaded.get(0).description(), "loaded description");

            storage.save(loaded);
            String rewritten = Files.readString(file);
            assertNotContains(rewritten, "drop-me", "extra field value dropped");
            assertNotContains(rewritten, "\"extra\"", "extra field key dropped");
        }
    }

    static void testMalformedJsonRejected() throws Exception {
        try (TempDir temp = TempDir.create()) {
            Path file = temp.path().resolve("data/tasks.json");
            writeFixture(file, "[");
            TaskStorage storage = new TaskStorage(file);

            assertThrows(
                    JsonParserException.class,
                    () -> {
                        storage.load();
                    },
                    "malformed JSON");
        }
    }

    static void testRootMustBeArray() throws Exception {
        try (TempDir temp = TempDir.create()) {
            Path file = temp.path().resolve("data/tasks.json");
            writeFixture(file, "{}");
            TaskStorage storage = new TaskStorage(file);

            Throwable error = assertThrows(
                    IllegalArgumentException.class,
                    () -> {
                        storage.load();
                    },
                    "non-array root");
            assertContains(error.getMessage(), "File must contain a JSON array", "root message");
        }
    }

    static void testElementMustBeObject() throws Exception {
        try (TempDir temp = TempDir.create()) {
            Path file = temp.path().resolve("data/tasks.json");
            writeFixture(file, "[1]");
            TaskStorage storage = new TaskStorage(file);

            Throwable error = assertThrows(
                    IllegalArgumentException.class,
                    () -> {
                        storage.load();
                    },
                    "non-object element");
            assertContains(error.getMessage(), "Each task must be a JSON object", "element message");
        }
    }

    static void testMissingFieldRejected() throws Exception {
        try (TempDir temp = TempDir.create()) {
            Path file = temp.path().resolve("data/tasks.json");
            writeFixture(file,
                    """
                    [
                      {
                        "id": 1,
                        "description": "x",
                        "status": 0,
                        "createdAt": "a"
                      }
                    ]
                    """);
            TaskStorage storage = new TaskStorage(file);

            Throwable error = assertThrows(
                    IllegalArgumentException.class,
                    () -> {
                        storage.load();
                    },
                    "missing field");
            assertContains(error.getMessage(), "Missing field: updatedAt", "missing field message");
        }
    }

    static void testNonPositiveIdRejected() throws Exception {
        try (TempDir temp = TempDir.create()) {
            Path file = temp.path().resolve("data/tasks.json");
            writeFixture(file,
                    """
                    [
                      {
                        "id": 0,
                        "description": "x",
                        "status": 0,
                        "createdAt": "a",
                        "updatedAt": "b"
                      }
                    ]
                    """);
            TaskStorage storage = new TaskStorage(file);

            Throwable error = assertThrows(
                    IllegalArgumentException.class,
                    () -> {
                        storage.load();
                    },
                    "non-positive id");
            assertContains(error.getMessage(), "Task id must be positive: 0", "id message");
        }
    }

    static void testUnknownStatusRejected() throws Exception {
        try (TempDir temp = TempDir.create()) {
            Path file = temp.path().resolve("data/tasks.json");
            writeFixture(file,
                    """
                    [
                      {
                        "id": 1,
                        "description": "x",
                        "status": 9,
                        "createdAt": "a",
                        "updatedAt": "b"
                      }
                    ]
                    """);
            TaskStorage storage = new TaskStorage(file);

            Throwable error = assertThrows(
                    IllegalArgumentException.class,
                    () -> {
                        storage.load();
                    },
                    "unknown status");
            assertContains(error.getMessage(), "Unknown status code: 9", "status message");
        }
    }

    static void testDuplicateJsonKeyRejected() throws Exception {
        try (TempDir temp = TempDir.create()) {
            Path file = temp.path().resolve("data/tasks.json");
            writeFixture(file,
                    """
                    [
                      {
                        "id": 1,
                        "id": 2,
                        "description": "x",
                        "status": 0,
                        "createdAt": "a",
                        "updatedAt": "b"
                      }
                    ]
                    """);
            TaskStorage storage = new TaskStorage(file);

            Throwable error = assertThrows(
                    JsonParserException.class,
                    () -> {
                        storage.load();
                    },
                    "duplicate JSON key");
            assertContains(error.getMessage(), "Duplicate object key: id", "duplicate key message");
        }
    }

    static void testJsonUtilsWriteReadAtomic() throws Exception {
        try (TempDir temp = TempDir.create()) {
            Path file = temp.path().resolve("nested/tasks.json");

            JsonUtils.write(file, "one");
            assertEquals("one", JsonUtils.read(file), "first write");
            JsonUtils.write(file, "two");
            assertEquals("two", JsonUtils.read(file), "overwrite");

            try (var stream = Files.list(file.getParent())) {
                List<Path> files = stream.toList();
                assertEquals(1, files.size(), "no temp files left");
                assertEquals("tasks.json", files.get(0).getFileName().toString(), "target file");
            }

            assertThrows(
                    IOException.class,
                    () -> JsonUtils.read(temp.path().resolve("missing.json")),
                    "missing read");
            assertThrows(
                    IOException.class,
                    () -> JsonUtils.read(temp.path()),
                    "directory read");
        }
    }
}
