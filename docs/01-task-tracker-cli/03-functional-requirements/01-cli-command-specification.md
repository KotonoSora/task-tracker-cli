---
title: "CLI Command Specification"
description: "Command syntax, inputs, outputs, errors, persistence behavior, ordering, and status transition rules."
date: "2026-12-29"
published: true
author: "Development Team"
tags: ["cli", "functional-requirements", "commands", "task-tracker-cli"]
document_id: "TTC-FUNC-001"
version: "1.1"
status: "Baseline"
parent: "01-overview/01-master-srs.md"
---

# CLI Command Specification

## 1. Purpose

This document specifies the command-line interface behavior for the Task Tracker CLI: command syntax, argument validation, outputs, errors, persistence behavior, status transitions, and examples.

## 2. Invocation

```bash
./scripts/run.sh <command> [arguments]
java -jar dist/task-cli.jar <command> [arguments]
```

The jar must exist before using `scripts/run.sh`. `scripts/run.sh` executes from the repository root so `data/tasks.json` resolves there.

## 3. Usage Text

No arguments and `help` print:

```text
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
    task-cli help
```

## 4. Common Conventions

- Commands are case-sensitive and must be the first argument.
- Status names are case-sensitive: `todo`, `in-progress`, and `done`.
- IDs must parse as Java `int` values via `Integer.parseInt`.
- Description and search keyword inputs are trimmed of leading/trailing whitespace.
- Blank description or blank search keyword is rejected.
- Extra arguments beyond the command's maximum are rejected with `Too many arguments` followed by the usage text.
- Missing required arguments are rejected with `Missing argument` followed by the usage text.
- Non-numeric IDs are rejected with `ID must be a number: <sanitized-input>`.
- Unknown commands are rejected with `Unknown command: <sanitized-command>` followed by the usage text.
- Error messages go to standard error as `Error: <message>` or `File error: <message>` and the process exits with code `1`.
- Successful commands exit with code `0`.
- Task descriptions, IDs, statuses, and timestamps printed to the terminal are formatted by `printTasks`; task text fields pass through terminal sanitization (`TerminalText.sanitize`) so ISO control and Unicode format characters appear as `\uXXXX`.
- Error messages pass through `TerminalText.sanitizeMessage`, which escapes control/format characters except line feed characters used to preserve multi-line usage text.
- Read-only commands: `list`, `search`, `stats`, `help`, and no-argument invocation. They never call `TaskStorage.save`.
- Write commands: `add`, `update`, `delete`, `mark-in-progress`, `mark-done`, and `clear-done`. They save the complete task list after the command succeeds.
- An invalid command or failed validation throws before a save occurs.

## 5. Command Summary

| Command | Arguments | Status effect | Persists | Success output |
|---|---|---|---|---|
| `add` | `<description>` | Creates task as `todo` | Yes | `Task added successfully (ID: <id>)` |
| `update` | `<id> <description>` | Unchanged | Yes | `Task updated successfully (ID: <id>)` |
| `delete` | `<id>` | Removes task | Yes | `Task deleted successfully (ID: <id>)` |
| `mark-in-progress` | `<id>` | Sets `in-progress` | Yes | `Task marked as in-progress (ID: <id>)` |
| `mark-done` | `<id>` | Sets `done` | Yes | `Task marked as done (ID: <id>)` |
| `list` | `[todo \| in-progress \| done]` | None | No | Zero or more task blocks |
| `search` | `<keyword>` | None | No | Matching task blocks or `No tasks found.` |
| `clear-done` | none | Removes all `done` tasks | Yes | `Removed <n> completed task(s)` |
| `stats` | none | None | No | Total and per-status counts |
| `help` | none | None | No | Usage text |

## 6. Command Details

### 6.1 `add`

```bash
task-cli add "Buy groceries"
```

- Requires exactly 2 arguments including the command.
- Validates description is not null/blank and trims it.
- Assigns next positive ID, status `TODO`, and current timestamp for both `createdAt` and `updatedAt`.
- Prints `Task added successfully (ID: <id>)`.
- Saves the task list.

Example output:

```text
Task added successfully (ID: 1)
```

### 6.2 `update`

```bash
task-cli update 1 "Buy groceries and cook dinner"
```

- Requires exactly 3 arguments including the command.
- Tasks: ID must be numeric; description must be non-blank and is trimmed.
- If the ID does not exist, error: `Task not found with ID: <id>`.
- Preserves `id`, `status`, and `createdAt`; replaces `description` and sets `updatedAt` to the current timestamp.
- Prints `Task updated successfully (ID: <id>)`.
- Saves the task list.

### 6.3 `delete`

```bash
task-cli delete 1
```

- Requires exactly 2 arguments including the command.
- If the ID does not exist, error: `Task not found with ID: <id>`.
- Removes the task and prints `Task deleted successfully (ID: <id>)`.
- Saves the task list.

### 6.4 `mark-in-progress`

```bash
task-cli mark-in-progress 1
```

- Requires exactly 2 arguments including the command.
- If the ID does not exist, error: `Task not found with ID: <id>`.
- Sets status to `IN_PROGRESS` (JSON code `1`), preserves description and `createdAt`, updates `updatedAt`.
- Prints `Task marked as in-progress (ID: <id>)`.
- Saves the task list.

### 6.5 `mark-done`

```bash
task-cli mark-done 1
```

- Requires exactly 2 arguments including the command.
- If the ID does not exist, error: `Task not found with ID: <id>`.
- Sets status to `DONE` (JSON code `2`), preserves description and `createdAt`, updates `updatedAt`.
- Prints `Task marked as done (ID: <id>)`.
- Saves the task list.

### 6.6 `list`

```bash
task-cli list
task-cli list todo
task-cli list in-progress
task-cli list done
```

- Accepts 1 or 2 arguments including the command.
- With no status argument, prints all tasks in insertion order.
- With a status argument, parses `todo`, `in-progress`, or `done` and prints only matching tasks in insertion order.
- Unknown status error: `Unknown status: <name> (use todo, in-progress, done)`.
- If no tasks match, prints nothing.
- Does not save.

Task block format:

```text
----------------------
ID: 1
Description: Buy groceries
Status: todo
Created At: 2026-01-15 09:30:00
Updated At: 2026-01-15 09:30:00
```

### 6.7 `search`

```bash
task-cli search "groceries"
```

- Requires exactly 2 arguments including the command.
- Rejects null/blank keyword with `Search keyword cannot be blank`.
- Trims keyword and performs case-insensitive substring matching against task descriptions using `Locale.ROOT`.
- Returns matches in insertion order using task block format.
- If there are no matches, prints `No tasks found.`.
- Does not save.

### 6.8 `clear-done`

```bash
task-cli clear-done
```

- Requires exactly 1 argument.
- Removes every task whose status is `DONE`.
- Prints `Removed <count> completed task` when count is `1`, otherwise `Removed <count> completed tasks`.
- Saves the task list even when zero tasks are removed, because the command is a write command and succeeds.

### 6.9 `stats`

```bash
task-cli stats
```

- Requires exactly 1 argument.
- Prints total tasks and counts in enum order: `todo`, `in-progress`, `done`.
- Counts include zero-valued statuses.
- Does not save.

Example output:

```text
Total: 3
todo: 1
in-progress: 1
done: 1
```

### 6.10 `help`

```bash
task-cli help
```

- Requires exactly 1 argument.
- Prints the usage text and does not save.

## 7. Status Transition Rules

```text
add ──► todo ──► in-progress ──► done
          │            │            │
          └────────────┴────────────┘
        mark-in-progress / mark-done may set any existing task
        directly; no command sets a task back to todo.
        update changes description only; delete/clear-done remove tasks.
```

- New tasks start in `todo`.
- `mark-in-progress` sets status to `in-progress` from any prior status.
- `mark-done` sets status to `done` from any prior status.
- Repeating a mark command with the same status still updates `updatedAt`.
- `update` does not change status.
- No command transitions a task back to `todo`.
- `delete` removes one task by ID; `clear-done` removes all `done` tasks.

## 8. Ordering Rules

- `TaskManager` stores tasks in an insertion-ordered `LinkedHashMap<Integer, Task>`.
- Listing, search results, and save output preserve insertion order; stats output is always ordered by status enum order.
- Updating an existing task replaces its value without changing insertion order.
- Deleting a task removes it; later added tasks append to the end.

## 9. Error Catalog

| Condition | Message (standard error prefix) | Exit code |
|---|---|---|
| Missing argument | `Error: Missing argument` + usage | 1 |
| Extra argument | `Error: Too many arguments` + usage | 1 |
| Unknown command | `Error: Unknown command: <sanitized>` + usage | 1 |
| Non-numeric ID | `Error: ID must be a number: <sanitized>` | 1 |
| Missing task ID | `Error: Task not found with ID: <id>` | 1 |
| Blank description | `Error: Description cannot be blank` | 1 |
| Blank search keyword | `Error: Search keyword cannot be blank` | 1 |
| Unknown list status | `Error: Unknown status: <name> (use todo, in-progress, done)` | 1 |
| Missing/unreadable file error | `File error: <message>` | 1 |
| Malformed JSON or invalid task data | `Error: <message>` | 1 |
| Task ID limit reached | `Error: Task ID limit reached` | 1 |

All error text is passed through `TerminalText.sanitizeMessage` before printing to standard error.
