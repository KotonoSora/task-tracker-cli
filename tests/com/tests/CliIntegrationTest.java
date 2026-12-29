package com.tests;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import array.JsonArray;
import converter.JsonConverter;
import object.JsonObject;
import parser.JsonParser;
import utils.JsonUtils;

import static com.tests.TestAssert.*;

final class CliIntegrationTest {

    private static final Path JAR = Path.of(
            System.getProperty("task.cli.jar", "dist/task-cli.jar"))
            .toAbsolutePath()
            .normalize();

    private CliIntegrationTest() {
    }

    private record Result(int exitCode, String stdout, String stderr) {
    }

    private static Result run(Path cwd, String... args) throws Exception {
        assertTrue(Files.exists(JAR), "jar exists: " + JAR);

        List<String> command = new ArrayList<>();
        command.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
        command.add("-jar");
        command.add(JAR.toString());
        command.addAll(List.of(args));

        ProcessBuilder builder = new ProcessBuilder(command);
        builder.directory(cwd.toFile());
        Process process = builder.start();

        byte[] out = process.getInputStream().readAllBytes();
        byte[] err = process.getErrorStream().readAllBytes();
        boolean finished = process.waitFor(10, TimeUnit.SECONDS);

        if (!finished) {
            process.destroyForcibly();
            throw new AssertionError("CLI process timed out");
        }

        return new Result(
                process.exitValue(),
                new String(out, StandardCharsets.UTF_8),
                new String(err, StandardCharsets.UTF_8));
    }

    private static void writeStore(Path cwd, String content) throws IOException {
        Path file = cwd.resolve("data/tasks.json");
        Files.createDirectories(file.getParent());
        Files.writeString(file, content, StandardCharsets.UTF_8);
    }

    private static Path store(Path cwd) {
        return cwd.resolve("data/tasks.json");
    }

    private static JsonArray readArray(Path file) throws Exception {
        Object root = new JsonParser(JsonUtils.read(file)).parse();
        assertTrue(root instanceof JsonArray, "store root is array");
        return (JsonArray) root;
    }

    private static void assertError(Path cwd, String expected, String... args) throws Exception {
        Result result = run(cwd, args);
        assertEquals(1, result.exitCode(), "error exit code for " + List.of(args));
        assertEquals("", result.stdout(), "stdout empty on error");
        assertContains(result.stderr(), expected, "stderr message for " + List.of(args));
        assertNotContains(result.stderr(), "Exception", "no stack trace");
    }

    static void testHelpAndNoArgsShowUsageWithoutSaving() throws Exception {
        try (TempDir temp = TempDir.create()) {
            Result help = run(temp.path(), "help");
            assertEquals(0, help.exitCode(), "help exit");
            assertEquals("", help.stderr(), "help stderr");
            assertContains(help.stdout(), "Usage:", "help usage");
            for (String command : List.of(
                    "add", "update", "delete", "mark-in-progress", "mark-done",
                    "list", "search", "clear-done", "stats", "help")) {
                assertContains(help.stdout(), command, "help lists " + command);
            }

            Result noArgs = run(temp.path());
            assertEquals(0, noArgs.exitCode(), "no-args exit");
            assertEquals(help.stdout(), noArgs.stdout(), "no-args matches help");
            assertFalse(Files.exists(store(temp.path())), "help/no-args do not create file");
        }
    }

    static void testFullTaskLifecycleAndPersistence() throws Exception {
        try (TempDir temp = TempDir.create()) {
            Path cwd = temp.path();

            Result add = run(cwd, "add", "  Buy groceries  ");
            assertEquals(0, add.exitCode(), "add exit");
            assertEquals("Task added successfully (ID: 1)", add.stdout().strip(), "add output");
            assertEquals("", add.stderr(), "add stderr");

            JsonConverter converter = new JsonConverter();
            JsonArray tasks = readArray(store(cwd));
            assertEquals(1, tasks.size(), "task count after add");
            JsonObject first = (JsonObject) tasks.get(0);
            assertEquals(1, converter.toInteger(first.get("id")), "id");
            assertEquals("Buy groceries", converter.toString(first.get("description")), "trimmed desc");
            assertEquals(0, converter.toInteger(first.get("status")), "todo status");
            String createdAt = converter.toString(first.get("createdAt"));
            String updatedAt = converter.toString(first.get("updatedAt"));
            assertEquals(createdAt, updatedAt, "created equals updated");
            assertTrue(
                    createdAt.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"),
                    "timestamp format");

            Result addSecond = run(cwd, "add", "Read book");
            assertEquals(0, addSecond.exitCode(), "second add exit");
            assertEquals("Task added successfully (ID: 2)", addSecond.stdout().strip(), "second id");

            Result update = run(cwd, "update", "1", "Buy groceries and cook dinner");
            assertEquals(0, update.exitCode(), "update exit");
            assertEquals("Task updated successfully (ID: 1)", update.stdout().strip(), "update output");

            tasks = readArray(store(cwd));
            first = (JsonObject) tasks.get(0);
            assertEquals(
                    "Buy groceries and cook dinner",
                    converter.toString(first.get("description")),
                    "updated description");
            assertEquals(0, converter.toInteger(first.get("status")), "status preserved on update");
            assertEquals(createdAt, converter.toString(first.get("createdAt")), "createdAt preserved");
            assertTrue(
                    converter.toString(first.get("updatedAt"))
                            .matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}"),
                    "updatedAt format");

            Result list = run(cwd, "list");
            assertEquals(0, list.exitCode(), "list exit");
            assertContains(list.stdout(), "Description: Buy groceries and cook dinner", "list desc");
            assertContains(list.stdout(), "Description: Read book", "list second");
            assertEquals(2, list.stdout().split("----------------------", -1).length - 1, "two blocks");

            Result search = run(cwd, "search", "GROC");
            assertEquals(0, search.exitCode(), "search exit");
            assertContains(search.stdout(), "Buy groceries and cook dinner", "search match");
            assertNotContains(search.stdout(), "Read book", "search excludes miss");

            Result noSearch = run(cwd, "search", "missing");
            assertEquals(0, noSearch.exitCode(), "no search exit");
            assertEquals("No tasks found.", noSearch.stdout().strip(), "no search output");

            assertEquals(0, run(cwd, "mark-in-progress", "1").exitCode(), "mark in-progress exit");
            tasks = readArray(store(cwd));
            assertEquals(1, converter.toInteger(((JsonObject) tasks.get(0)).get("status")), "status 1");

            assertEquals(0, run(cwd, "mark-done", "1").exitCode(), "mark done exit");
            tasks = readArray(store(cwd));
            assertEquals(2, converter.toInteger(((JsonObject) tasks.get(0)).get("status")), "status 2");

            Result stats = run(cwd, "stats");
            assertEquals(0, stats.exitCode(), "stats exit");
            assertEquals(
                    List.of("Total: 2", "todo: 1", "in-progress: 0", "done: 1"),
                    stats.stdout().lines().toList(),
                    "stats lines");

            Result clear = run(cwd, "clear-done");
            assertEquals(0, clear.exitCode(), "clear exit");
            assertEquals("Removed 1 completed task", clear.stdout().strip(), "clear output");

            tasks = readArray(store(cwd));
            assertEquals(1, tasks.size(), "one task after clear");
            assertEquals(2, converter.toInteger(((JsonObject) tasks.get(0)).get("id")), "remaining id");
            assertEquals(0, converter.toInteger(((JsonObject) tasks.get(0)).get("status")), "remaining status");

            Result delete = run(cwd, "delete", "2");
            assertEquals(0, delete.exitCode(), "delete exit");
            assertEquals("Task deleted successfully (ID: 2)", delete.stdout().strip(), "delete output");
            assertEquals(0, readArray(store(cwd)).size(), "empty array after delete");
        }
    }

    static void testClearDoneZeroAndPlural() throws Exception {
        try (TempDir temp = TempDir.create()) {
            Path cwd = temp.path();
            assertEquals(0, run(cwd, "add", "one").exitCode(), "add one");

            Result zero = run(cwd, "clear-done");
            assertEquals(0, zero.exitCode(), "zero clear exit");
            assertEquals("Removed 0 completed tasks", zero.stdout().strip(), "zero plural");
            assertEquals(1, readArray(store(cwd)).size(), "task kept after zero clear");

            assertEquals(0, run(cwd, "add", "two").exitCode(), "add two");
            assertEquals(0, run(cwd, "add", "three").exitCode(), "add three");
            assertEquals(0, run(cwd, "mark-done", "2").exitCode(), "mark two done");
            assertEquals(0, run(cwd, "mark-done", "3").exitCode(), "mark three done");

            Result plural = run(cwd, "clear-done");
            assertEquals(0, plural.exitCode(), "plural clear exit");
            assertEquals("Removed 2 completed tasks", plural.stdout().strip(), "plural output");
            JsonArray tasks = readArray(store(cwd));
            assertEquals(1, tasks.size(), "only todo remains");
            assertEquals(1, new JsonConverter().toInteger(((JsonObject) tasks.get(0)).get("id")), "todo id");
        }
    }

    static void testReadOnlyCommandsDoNotRewriteStore() throws Exception {
        try (TempDir temp = TempDir.create()) {
            Path cwd = temp.path();
            assertEquals(0, run(cwd, "add", "Buy groceries").exitCode(), "seed add");
            byte[] before = Files.readAllBytes(store(cwd));

            assertEquals(0, run(cwd, "list").exitCode(), "list exit");
            assertEquals(0, run(cwd, "search", "Buy").exitCode(), "search exit");
            assertEquals(0, run(cwd, "stats").exitCode(), "stats exit");
            assertEquals(0, run(cwd, "help").exitCode(), "help exit");
            assertEquals(0, run(cwd).exitCode(), "no args exit");

            assertTrue(
                    java.util.Arrays.equals(before, Files.readAllBytes(store(cwd))),
                    "read-only commands preserve bytes");

            long files;
            try (var stream = Files.list(store(cwd).getParent())) {
                files = stream.count();
            }
            assertEquals(1L, files, "no temp files in data dir");
        }
    }

    static void testArgumentAndLookupErrors() throws Exception {
        try (TempDir temp = TempDir.create()) {
            Path cwd = temp.path();

            Result unknown = run(cwd, "nope");
            assertEquals(1, unknown.exitCode(), "unknown command exit");
            assertContains(unknown.stderr(), "Error: Unknown command: nope", "unknown message");
            assertContains(unknown.stderr(), "Usage:", "unknown usage");
            assertEquals("", unknown.stdout(), "unknown stdout empty");

            assertError(cwd, "Error: Missing argument", "add");
            assertError(cwd, "Error: Too many arguments", "add", "a", "extra");
            assertError(cwd, "Error: Description cannot be blank", "add", "   ");
            assertError(cwd, "Error: ID must be a number: abc", "delete", "abc");
            assertError(cwd, "Error: Task not found with ID: 999", "delete", "999");
            assertError(cwd, "Error: Search keyword cannot be blank", "search", "   ");
            assertError(cwd, "Error: Unknown status: blocked", "list", "blocked");
            assertError(cwd, "Error: Too many arguments", "help", "extra");
            assertError(cwd, "Error: Too many arguments", "list", "todo", "extra");

            assertFalse(Files.exists(store(cwd)), "failed validation does not create store");
        }
    }

    static void testInvalidStoreFixturesRejected() throws Exception {
        try (TempDir temp = TempDir.create()) {
            Path cwd = temp.path();

            String[] fixtures = {
                "{}",
                "[1]",
                """
                [{"id":1,"description":"x","status":0,"createdAt":"a"}]
                """,
                """
                [{"id":0,"description":"x","status":0,"createdAt":"a","updatedAt":"b"}]
                """,
                """
                [
                  {"id":1,"description":"a","status":0,"createdAt":"a","updatedAt":"b"},
                  {"id":1,"description":"b","status":0,"createdAt":"a","updatedAt":"b"}
                ]
                """,
                """
                [{"id":1,"description":"x","status":9,"createdAt":"a","updatedAt":"b"}]
                """,
                """
                [{"id":1,"id":2,"description":"x","status":0,"createdAt":"a","updatedAt":"b"}]
                """,
                "["
            };
            String[] expected = {
                "File must contain a JSON array",
                "Each task must be a JSON object",
                "Missing field: updatedAt",
                "Task id must be positive: 0",
                "Duplicate task ID: 1",
                "Unknown status code: 9",
                "Duplicate object key: id",
                "Error:"
            };

            for (int i = 0; i < fixtures.length; i++) {
                writeStore(cwd, fixtures[i]);
                Result result = run(cwd, "list");
                assertEquals(1, result.exitCode(), "fixture exit " + i);
                assertEquals("", result.stdout(), "fixture stdout " + i);
                assertContains(result.stderr(), expected[i], "fixture stderr " + i);
                assertNotContains(result.stderr(), "Exception", "fixture no stack trace " + i);
            }
        }
    }

    static void testTerminalSanitization() throws Exception {
        try (TempDir temp = TempDir.create()) {
            Path cwd = temp.path();
            writeStore(cwd,
                    """
                    [
                      {
                        "id": 1,
                        "description": "\\u001b[31mred\\u202e",
                        "status": 0,
                        "createdAt": "2026-01-15 09:30:00",
                        "updatedAt": "2026-01-15 09:30:00"
                      }
                    ]
                    """);

            Result list = run(cwd, "list");
            assertEquals(0, list.exitCode(), "list exit");
            assertContains(
                    list.stdout(),
                    "Description: \\u001b[31mred\\u202e",
                    "task text sanitized");
            assertFalse(list.stdout().contains("\u001b"), "no ESC in stdout");
            assertFalse(list.stdout().contains("\u202e"), "no bidi control in stdout");

            Result badCommand = run(cwd, "bad\u001bname");
            assertEquals(1, badCommand.exitCode(), "bad command exit");
            assertContains(badCommand.stderr(), "\\u001b", "error sanitized");
            assertFalse(badCommand.stderr().contains("\u001b"), "no ESC in stderr");
        }
    }

    static void testWorkingDirectoryIsolation() throws Exception {
        try (TempDir temp = TempDir.create()) {
            Path cwd = temp.path();

            Result add = run(cwd, "add", "isolated");
            assertEquals(0, add.exitCode(), "add exit");
            assertTrue(Files.exists(store(cwd)), "store created in cwd");
            assertEquals(1, readArray(store(cwd)).size(), "one task in cwd store");
        }
    }
}
