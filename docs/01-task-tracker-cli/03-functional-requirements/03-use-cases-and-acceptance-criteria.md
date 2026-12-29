---
title: "Use Cases and Acceptance Criteria"
description: "Actors, use case flows, and acceptance criteria for Task Tracker CLI behavior."
date: "2026-12-29"
published: true
author: "Development Team"
tags: ["use-cases", "acceptance-criteria", "functional-requirements", "testing"]
document_id: "TTC-FUNC-003"
version: "1.1"
status: "Baseline"
parent: "01-overview/01-master-srs.md"
---

# Use Cases and Acceptance Criteria

## 1. Purpose

This document defines the user-level use cases and verifiable acceptance criteria for the Task Tracker CLI. Detailed command strings and error messages are in `01-cli-command-specification.md`; task schema and persistence rules are in `02-task-model-and-storage.md`.

## 2. Actors and Preconditions

| Actor | Type | Description |
|---|---|---|
| Local User | Primary | Person running the CLI with access to a terminal and working directory |
| CLI Application | System | Java application (`MainApp`, `TaskCli`, `TaskManager`, `TaskStorage`) |
| Task Store | Secondary | Local file `data/tasks.json` relative to the process working directory |

Common preconditions:

- Java 25+ is installed.
- `dist/task-cli.jar` has been built with `./scripts/build.sh`.
- The user has OS permission to read/write the working directory or the configured task store location.
- The command is invoked through `./scripts/run.sh` or `java -jar dist/task-cli.jar`.

## 3. Use Case Catalog

| Use Case | Name | Primary Actor | Requirement coverage |
|---|---|---|---|
| UC-01 | Add Task | Local User | FR-ADD-001 |
| UC-02 | Update Task | Local User | FR-UPD-001 |
| UC-03 | Delete Task | Local User | FR-DEL-001 |
| UC-04 | Mark Task In Progress | Local User | FR-MARK-001 |
| UC-05 | Mark Task Done | Local User | FR-MARK-001 |
| UC-06 | List Tasks | Local User | FR-LIST-001 |
| UC-07 | Search Tasks | Local User | FR-SRCH-001 |
| UC-08 | Clear Done Tasks | Local User | FR-CLR-001 |
| UC-09 | View Stats | Local User | FR-STAT-001 |
| UC-10 | Show Help / Usage | Local User | FR-HELP-001 |
| UC-11 | Handle Invalid CLI Input | Local User / System | FR-ERR-001 |
| UC-12 | Load and Validate Task Store | System | FR-STRG-001, FR-STRG-003 |

## 4. Use Cases

### UC-01 Add Task

- **Actor:** Local User
- **Trigger:** `task-cli add "<description>"`
- **Preconditions:** Task store is absent or contains valid JSON.
- **Main success scenario:**
  1. User supplies a non-blank description.
  2. System trims the description and creates a task with status `todo`, current `createdAt`/`updatedAt`, and next positive ID.
  3. System prints `Task added successfully (ID: <id>)`.
  4. System saves the complete task array to `data/tasks.json`.
- **Alternate / exception flows:**
  - Missing description: `Error: Missing argument` plus usage, exit `1`, no save.
  - Extra arguments: `Error: Too many arguments` plus usage, exit `1`, no save.
  - Blank description: `Error: Description cannot be blank`, exit `1`, no save.
  - Unwritable store: `File error: ...`, exit `1`.
- **Postcondition:** On success, the new task exists in memory and in `data/tasks.json`.
- **Acceptance criteria:**
  - AC-UC-01-01: Success output matches `Task added successfully (ID: <id>)`.
  - AC-UC-01-02: Saved task has positive unique ID, trimmed description, status code `0`, and equal `createdAt`/`updatedAt` matching `yyyy-MM-dd HH:mm:ss`.
  - AC-UC-01-03: No file is saved when argument validation fails.

### UC-02 Update Task

- **Actor:** Local User
- **Trigger:** `task-cli update <id> "<description>"`
- **Preconditions:** Task with supplied ID exists in valid task store.
- **Main success scenario:**
  1. User supplies numeric ID and non-blank description.
  2. System replaces description with trimmed value and updates `updatedAt`.
  3. System preserves ID, status, and `createdAt`.
  4. System prints `Task updated successfully (ID: <id>)` and saves the task array.
- **Alternate / exception flows:**
  - Non-numeric ID: `Error: ID must be a number: <sanitized-input>`, exit `1`.
  - ID not found: `Error: Task not found with ID: <id>`, exit `1`.
  - Blank description: `Error: Description cannot be blank`, exit `1`.
  - Missing/extra arguments: argument error plus usage, exit `1`.
- **Postcondition:** On success, only the target task description and `updatedAt` change on disk.
- **Acceptance criteria:**
  - AC-UC-02-01: ID, status, and `createdAt` are unchanged after update.
  - AC-UC-02-02: Description and `updatedAt` reflect the update.
  - AC-UC-02-03: Failed validation leaves the file unchanged.

### UC-03 Delete Task

- **Actor:** Local User
- **Trigger:** `task-cli delete <id>`
- **Preconditions:** Task with supplied ID exists.
- **Main success scenario:**
  1. System locates the task by ID.
  2. System removes it from memory.
  3. System prints `Task deleted successfully (ID: <id>)` and saves the remaining tasks.
- **Alternate / exception flows:**
  - Invalid ID format: `Error: ID must be a number: <sanitized-input>`.
  - Unknown ID: `Error: Task not found with ID: <id>`.
- **Postcondition:** On success, the task no longer exists in `data/tasks.json`.
- **Acceptance criteria:**
  - AC-UC-03-01: Deleted ID is absent from the saved JSON array.
  - AC-UC-03-02: Other tasks remain unchanged and in original insertion order.
  - AC-UC-03-03: Deleting an unknown ID returns error and does not save.

### UC-04 Mark Task In Progress

- **Actor:** Local User
- **Trigger:** `task-cli mark-in-progress <id>`
- **Preconditions:** Task with supplied ID exists.
- **Main success scenario:**
  1. System sets task status to `in-progress`.
  2. System updates `updatedAt` and preserves description/`createdAt`.
  3. System prints `Task marked as in-progress (ID: <id>)` and saves.
- **Alternate / exception flows:** Invalid or unknown ID returns error, exit `1`, no save.
- **Acceptance criteria:**
  - AC-UC-04-01: JSON `status` is `1` after success.
  - AC-UC-04-02: `updatedAt` is refreshed and `createdAt`/description are unchanged.
  - AC-UC-04-03: Works from any existing status, including `done`.

### UC-05 Mark Task Done

- **Actor:** Local User
- **Trigger:** `task-cli mark-done <id>`
- **Preconditions:** Task with supplied ID exists.
- **Main success scenario:**
  1. System sets task status to `done`.
  2. System updates `updatedAt` and preserves description/`createdAt`.
  3. System prints `Task marked as done (ID: <id>)` and saves.
- **Alternate / exception flows:** Invalid or unknown ID returns error, exit `1`, no save.
- **Acceptance criteria:**
  - AC-UC-05-01: JSON `status` is `2` after success.
  - AC-UC-05-02: `updatedAt` is refreshed and `createdAt`/description are unchanged.
  - AC-UC-05-03: Task then appears under `list done` and is removable by `clear-done`.

### UC-06 List Tasks

- **Actor:** Local User
- **Trigger:** `task-cli list` or `task-cli list <status>`
- **Preconditions:** Task store is absent (treated as empty) or valid.
- **Main success scenario:**
  1. With no status argument, system prints every task in insertion order.
  2. With a valid status, system prints only tasks with that status in insertion order.
  3. Each task block displays separator, ID, Description, Status, Created At, Updated At.
- **Alternate / exception flows:**
  - Unknown status: `Error: Unknown status: <name> (use todo, in-progress, done)`, exit `1`.
  - Extra arguments: `Error: Too many arguments` plus usage, exit `1`.
  - No matching tasks: no task output, exit `0`.
- **Postcondition:** Task file is unchanged.
- **Acceptance criteria:**
  - AC-UC-06-01: `list` output order matches insertion order.
  - AC-UC-06-02: Status filters use exact CLI names and omit non-matching tasks.
  - AC-UC-06-03: `data/tasks.json` is not written or rewritten.

### UC-07 Search Tasks

- **Actor:** Local User
- **Trigger:** `task-cli search "<keyword>"`
- **Preconditions:** Task store is valid.
- **Main success scenario:**
  1. System trims keyword and performs case-insensitive substring search over descriptions.
  2. Matching tasks print in task block format in insertion order.
- **Alternate / exception flows:**
  - Blank keyword: `Error: Search keyword cannot be blank`, exit `1`.
  - No matches: prints `No tasks found.`, exit `0`.
- **Postcondition:** Task file is unchanged.
- **Acceptance criteria:**
  - AC-UC-07-01: Search is case-insensitive and matches substrings, not regex patterns.
  - AC-UC-07-02: No-match output is exactly `No tasks found.`.
  - AC-UC-07-03: Command is read-only.

### UC-08 Clear Done Tasks

- **Actor:** Local User
- **Trigger:** `task-cli clear-done`
- **Preconditions:** Task store is valid.
- **Main success scenario:**
  1. System removes all tasks with status `done`.
  2. System prints `Removed 1 completed task` for one removal or `Removed <n> completed tasks` otherwise.
  3. System saves remaining tasks.
- **Alternate / exception flows:** Extra arguments return argument error, exit `1`, no save.
- **Acceptance criteria:**
  - AC-UC-08-01: All `done` tasks are removed and all non-`done` tasks remain.
  - AC-UC-08-02: Output grammar matches singular/plural rule, including zero.
  - AC-UC-08-03: Command is a write command and attempts to save even when zero tasks are removed.

### UC-09 View Stats

- **Actor:** Local User
- **Trigger:** `task-cli stats`
- **Preconditions:** Task store is valid.
- **Main success scenario:**
  1. System computes total and counts for each status.
  2. Prints `Total: <n>` followed by `todo:`, `in-progress:`, `done:` counts in enum order including zeroes.
- **Alternate / exception flows:** Extra arguments return argument error, exit `1`, no save.
- **Postcondition:** Task file is unchanged.
- **Acceptance criteria:**
  - AC-UC-09-01: Every status row is printed even when count is zero.
  - AC-UC-09-02: Total equals sum of status counts.
  - AC-UC-09-03: Command is read-only.

### UC-10 Show Help / Usage

- **Actor:** Local User
- **Trigger:** `task-cli help` or invocation with no arguments
- **Preconditions:** None beyond runnable jar.
- **Main success scenario:**
  1. System prints the usage block listing all supported commands.
  2. Process exits with code `0`.
- **Alternate / exception flows:** Extra arguments to `help` return `Too many arguments` plus usage, exit `1`.
- **Postcondition:** Task file is unchanged.
- **Acceptance criteria:**
  - AC-UC-10-01: `help` and no-argument invocation print identical usage text.
  - AC-UC-10-02: Usage includes add, update, delete, mark-in-progress, mark-done, list, search, clear-done, stats, and help.
  - AC-UC-10-03: Command is read-only.

### UC-11 Handle Invalid CLI Input

- **Actor:** Local User / System
- **Trigger:** Unknown command, missing/extra argument, invalid ID, invalid status, or blank text input.
- **Main success scenario:**
  1. CLI detects invalid input.
  2. System prints sanitized error message to standard error with usage where applicable.
  3. Process exits with code `1` and does not save the task file.
- **Acceptance criteria:**
  - AC-UC-11-01: Errors go to stderr, not stdout.
  - AC-UC-11-02: Exit code is `1`.
  - AC-UC-11-03: Control/format characters in command arguments are displayed as `\uXXXX` escapes.
  - AC-UC-11-04: No write command validation error triggers a file save.

### UC-12 Load and Validate Task Store

- **Actor:** System
- **Trigger:** Any CLI invocation after startup.
- **Preconditions:** Working directory resolved; `data/tasks.json` may or may not exist.
- **Main success scenario:**
  1. If file is missing, system creates empty task collection in memory.
  2. If file exists, system reads UTF-8 JSON, parses with duplicate-key rejection and depth limit `256`.
  3. System requires top-level JSON array and object elements with required fields, positive IDs, valid status codes, and unique IDs.
- **Alternate / exception flows:**
  - Read failure: `File error: ...`, exit `1`.
  - Malformed JSON/parser error: `Error: ...`, exit `1`.
  - Non-array root, non-object element, missing field, non-positive ID, duplicate ID, unknown status: `Error: ...`, exit `1`.
- **Acceptance criteria:**
  - AC-UC-12-01: Missing store is treated as empty without error and created on first successful write.
  - AC-UC-12-02: Invalid store fails before any command mutation or save.
  - AC-UC-12-03: Loaded timestamp/description text is printed with terminal sanitization.
  - AC-UC-12-04: Duplicate and non-positive IDs are rejected.

## 5. Global Acceptance Criteria

| ID | Criterion | Verification reference |
|---|---|---|
| AC-GEN-01 | `./scripts/build.sh` produces `dist/task-cli.jar` without external dependencies. | VT-BLD-01 |
| AC-GEN-02 | Runs on Java 25+ with Bash shell and supports Linux/macOS/Git Bash flow. | VT-BLD-02 |
| AC-GEN-03 | Task operations use expected O(1) in-memory ID lookup and O(n) list/save traversal. | Static review / VT-PERF-01 |
| AC-GEN-04 | Write commands replace `data/tasks.json` using temp file plus atomic move when supported; temp files are cleaned up. | VT-REL-01, VT-REL-02 |
| AC-GEN-05 | Read-only commands never change task file contents or mtime. | VT-REL-03 |
| AC-SEC-01 | Terminal output and errors escape ISO control and Unicode format characters. | VT-SEC-01, VT-SEC-02 |
| AC-SEC-02 | No embedded secrets, network calls, or shell execution occur in application code. | Static review / VT-SEC-03 |
| AC-DOC-01 | Documentation set follows numbered modular layout and includes SRS, IEEE 830 map, architecture, index, requirements gathering/elicitation, use cases/acceptance criteria, role-permission matrix, verification/testing, and change request process. | Documentation review |
