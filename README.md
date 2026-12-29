# Task Tracker CLI

A command-line task tracker written in Java, following the [Roadmap.sh Task Tracker CLI](https://roadmap.sh/projects/task-tracker) project.

## Requirements

- Java 25+
- Bash (Linux, macOS, or Git Bash on Windows)

## Tech Stack

- Java 25+
- Java modules (`module-info.java`)
- Custom JSON library (`com.jsonutils`), no external dependencies

## Folder Structure

```
task-tracker-cli/
├── data/
│   └── tasks.json              # Sample task data
├── dist/
│   └── task-cli.jar            # Build output (created by build.sh)
├── scripts/
│   ├── build.sh                # Compile source and package into dist/task-cli.jar
│   ├── run.sh                  # Run dist/task-cli.jar
│   └── test.sh                 # Build and run the dependency-free test suite
├── src/
│   ├── com.app/                # Entry point (MainApp)
│   ├── com.cli/                # Command-line interface (TaskCli)
│   ├── com.jsonutils/          # JSON parser, serializer, JsonPath, utilities
│   └── com.tasktracker/        # Task model, services, and storage
└── tests/
    └── com/tests/              # Unit and CLI integration tests (no external framework)
```

## Build

```bash
./scripts/build.sh
```

This compiles all modules into `out/` and packages the application into `dist/task-cli.jar`.

## Test

```bash
bash ./scripts/test.sh
```

This rebuilds the jar, compiles the dependency-free Java test suite under `tests/` against the compiled modules, and runs unit, JSON library, storage, security, and CLI integration checks.

## Run

```bash
./scripts/run.sh <command> [arguments]
```

Or run the jar directly:

```bash
java -jar dist/task-cli.jar <command> [arguments]
```

## Usage

```bash
# Show available commands
task-cli help

# Add a task (starts in "todo" status)
task-cli add "Buy groceries"
# Task added successfully (ID: 1)

# Update and delete
task-cli update 1 "Buy groceries and cook dinner"
task-cli delete 1

# Change status
task-cli mark-in-progress 1
task-cli mark-done 1

# List all tasks
task-cli list

# List by status: todo, in-progress, or done
task-cli list todo
task-cli list in-progress
task-cli list done

# Search tasks by description (case-insensitive)
task-cli search "groceries"
# No tasks found.

# Remove all completed tasks
task-cli clear-done
# Removed 2 completed tasks

# Show totals by status
task-cli stats
# Total: 3
# todo: 1
# in-progress: 1
# done: 1
```

Status names are case-sensitive: `todo`, `in-progress`, and `done`.

Read-only commands (`list`, `search`, `stats`, `help`, and running with no arguments) do not modify the task file. Commands that change tasks (`add`, `update`, `delete`, `mark-in-progress`, `mark-done`, `clear-done`) save their changes automatically.

## Task Storage

Tasks are stored in `data/tasks.json` as a JSON array. The file is created automatically on the first write if it does not exist.

```json
[
  {
    "id": 1,
    "description": "Buy groceries",
    "status": 0,
    "createdAt": "2026-01-15 09:30:00",
    "updatedAt": "2026-01-15 09:30:00"
  }
]
```

Status codes in the file are `0` for `todo`, `1` for `in-progress`, and `2` for `done`. Timestamps use the `yyyy-MM-dd HH:mm:ss` format.

Task IDs are assigned from the highest existing ID plus one. Extra arguments are rejected for all commands.

## Configure an Alias

Add this line to `~/.bashrc` or `~/.zshrc`, replacing the path with your project location:

```bash
alias task-cli='$HOME/projects/task-tracker-cli/scripts/run.sh'
```

Then reload your shell:

```bash
source ~/.bashrc   # or source ~/.zshrc
```

## License

This project is licensed under the MIT License.