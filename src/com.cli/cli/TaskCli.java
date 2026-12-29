package cli;

import java.util.List;
import java.util.Map;

import models.Task;
import models.TaskStatus;
import services.TaskManager;

public final class TaskCli {
    private static final String USAGE = """
            Usage:
                task-cli add "<description>"
                task-cli update <id> "<description>"
                task-cli delete <id>
                task-cli mark-in-progress <id>
                task-cli mark-done <id>
                task-cli list [todo | in-progress | done]
                task-cli search "<keyword>"
                task-cli clear-done
                task-cli stats
                task-cli help""";

    private final TaskManager manager;

    public TaskCli(TaskManager manager) {
        this.manager = manager;
    }

    public void run(String[] args) {
        if (args.length == 0) {
            System.out.println(USAGE);
            return;
        }

        switch (args[0]) {
            case "add" -> {
                rejectExtraArgs(args, 2);
                Task task = manager.add(argText(args, 1));
                System.out.println(
                        "Task added successfully (ID: " + task.id() + ")");
            }

            case "update" -> {
                rejectExtraArgs(args, 3);
                Task task = manager.update(argId(args, 1), argText(args, 2));
                System.out.println(
                        "Task updated successfully (ID: " + task.id() + ")");
            }

            case "delete" -> {
                rejectExtraArgs(args, 2);
                Task task = manager.delete(argId(args, 1));
                System.out.println(
                        "Task deleted successfully (ID: " + task.id() + ")");
            }

            case "mark-in-progress" -> {
                rejectExtraArgs(args, 2);
                Task task = manager.mark(argId(args, 1), TaskStatus.IN_PROGRESS);
                System.out.println(
                        "Task marked as in-progress (ID: " + task.id() + ")");
            }

            case "mark-done" -> {
                rejectExtraArgs(args, 2);
                Task task = manager.mark(argId(args, 1), TaskStatus.DONE);
                System.out.println(
                        "Task marked as done (ID: " + task.id() + ")");
            }

            case "list" -> {
                rejectExtraArgs(args, 2);
                boolean isAll = args.length == 1;

                if (isAll) {
                    printTasks(manager.all());
                } else {
                    printTasks(manager.listWithStatus(
                            TaskStatus.fromCliName(
                                    argText(args, 1))));
                }
            }

            case "search" -> {
                rejectExtraArgs(args, 2);
                List<Task> matches = manager.search(argText(args, 1));

                if (matches.isEmpty()) {
                    System.out.println("No tasks found.");
                } else {
                    printTasks(matches);
                }
            }

            case "clear-done" -> {
                rejectExtraArgs(args, 1);
                int removed = manager.clearDone();
                System.out.println(
                        "Removed " + removed + " completed task"
                                + (removed == 1 ? "" : "s"));
            }

            case "stats" -> {
                rejectExtraArgs(args, 1);
                Map<TaskStatus, Long> counts = manager.statusCounts();
                long total = counts.values().stream()
                        .mapToLong(Long::longValue)
                        .sum();
                printStats(counts, total);
            }

            case "help" -> {
                rejectExtraArgs(args, 1);
                System.out.println(USAGE);
            }

            default -> {
                throw new IllegalArgumentException(
                        "Unknown command: "
                                + TerminalText.sanitize(args[0])
                                + "\n"
                                + USAGE);
            }
        }
    }

    private static void rejectExtraArgs(String[] args, int maxArgs) {
        if (args.length > maxArgs) {
            throw new IllegalArgumentException(
                    "Too many arguments\n" + USAGE);
        }
    }

    private static String argText(String[] args, int index) {
        if (index >= args.length) {
            throw new IllegalArgumentException("Missing argument\n" + USAGE);
        }
        return args[index];
    }

    private static int argId(String[] args, int index) {
        try {
            return Integer.parseInt(argText(args, index));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "ID must be a number: "
                            + TerminalText.sanitize(args[index]));
        }
    }

    private static void printTasks(List<Task> tasks) {
        tasks.forEach(task -> {
            System.out.println("----------------------");
            System.out.println("ID: " + task.id());
            System.out.println(
                    "Description: "
                            + TerminalText.sanitize(task.description()));
            System.out.println("Status: " + task.status().cliName());
            System.out.println(
                    "Created At: "
                            + TerminalText.sanitize(task.createdAt()));
            System.out.println(
                    "Updated At: "
                            + TerminalText.sanitize(task.updatedAt()));
        });
    }

    private static void printStats(
            Map<TaskStatus, Long> counts,
            long total) {
        System.out.println("Total: " + total);

        for (TaskStatus status : TaskStatus.values()) {
            System.out.println(
                    status.cliName() + ": " + counts.getOrDefault(status, 0L));
        }
    }
}
