---
title: "System Overview Diagrams, Navigation, Wireframes, and Event Flow"
description: "System context and component diagrams, CLI navigation hierarchy, terminal wireframes, event flow, and happy path."
date: "2026-12-29"
published: true
author: "Development Team"
tags: ["architecture", "diagrams", "navigation", "wireframes", "event-flow"]
document_id: "TTC-ARCH-002"
version: "1.1"
status: "Baseline"
parent: "01-overview/01-master-srs.md"
---

# System Overview Diagrams, Navigation, Wireframes, and Event Flow

## 1. Purpose

This document provides the system overview diagrams, CLI sitemap/navigation hierarchy, terminal wireframes/mockups, event flow, and normal happy-path flow for the Task Tracker CLI. It complements `01-architecture-stack.md` (module details) and `../03-functional-requirements/03-use-cases-and-acceptance-criteria.md` (use-case behavior).

## 2. System Overview & Scope

### 2.1 Scope Snapshot

The Task Tracker CLI is a single-process, local, single-user Java command-line application. It loads `data/tasks.json` relative to the current working directory, executes one CLI command per invocation, and saves the task array only for write commands.

In scope: task add/update/delete/status marking, list/filter, search, clear done, stats, help, JSON persistence, validation, terminal output sanitization, safe file replacement.

Out of scope: authentication, multi-user collaboration, network/remote services, GUI, task priorities/due dates/attachments, automated test framework.

Full scope and exclusions are in `01-overview/01-master-srs.md` §1.4 and §3.

### 2.2 System Context Diagram

```text
                       ┌──────────────────────────────┐
                       │          Local User          │
                       │  (terminal / shell command)  │
                       └──────────────┬───────────────┘
                                      │ CLI args / stdin none
                                      ▼
┌──────────────────────────────────────────────────────────────────────┐
│ Task Tracker CLI process (Java 25+)                                  │
│                                                                      │
│  com.app.MainApp                                                     │
│    ├── loads/stores via TaskStorage                                  │
│    ├── dispatches via TaskCli                                        │
│    └── manages tasks via TaskManager                                 │
│                                                                      │
│  stdout: command output/usage       stderr: sanitized errors         │
└──────────────────────────────┬───────────────────────────────────────┘
                               │ read / atomic replace UTF-8 JSON
                               ▼
                 ┌─────────────────────────────────┐
                 │ data/tasks.json (local file)    │
                 │ relative to process CWD         │
                 └─────────────────────────────────┘
```

No network, database server, external command execution, or secret store is used.

### 2.3 Component Interaction Diagram

```text
TaskCli ──uses──► TaskManager ──stores──► LinkedHashMap<Integer, Task>
   │                  │
   │                  └──uses──► Task (record), TaskStatus (enum)
   │
   └──prints via──► TerminalText (sanitize output/errors)

MainApp ──uses──► TaskStorage ──uses──► JsonParser/JsonSerializer/JsonUtils
   │                                      │
   │                                      └── reads/writes data/tasks.json
   └──creates/coordinates──► TaskManager
```

## 3. Sitemap & Navigation Hierarchy

The CLI is invoked one command per process. Navigation is argument-driven rather than screen-driven.

```text
task-cli / java -jar dist/task-cli.jar
├── (no args) ──────────────────────────────► Usage text
├── help ──────────────────────────────────► Usage text
├── add <description> ─────────────────────► Create todo task; save
├── update <id> <description> ─────────────► Update description/updatedAt; save
├── delete <id> ────────────────────────────► Delete task; save
├── mark-in-progress <id> ──────────────────► Set status=in-progress; save
├── mark-done <id> ─────────────────────────► Set status=done; save
├── list
│   ├── (no status) ───────────────────────► All tasks (insertion order)
│   ├── todo ──────────────────────────────► Filtered tasks
│   ├── in-progress ───────────────────────► Filtered tasks
│   └── done ──────────────────────────────► Filtered tasks
├── search <keyword> ──────────────────────► Case-insensitive description matches
├── clear-done ────────────────────────────► Remove all done tasks; save
└── stats ─────────────────────────────────► Total + per-status counts
```

Navigation outcomes:

| Path | Result state | Persistence |
|---|---|---|
| No args / `help` | Prints usage; exits `0` | Read-only |
| `list` / `search` / `stats` | Prints query result; exits `0` | Read-only |
| `add` / `update` / `delete` / mark commands / `clear-done` | Prints success; exits `0` | Loads then saves full array |
| Invalid command or arguments | Prints sanitized error to stderr; exits `1` | No save |
| Valid command with invalid store | Prints sanitized error to stderr; exits `1` | No save |

## 4. Mockup / Wireframes

The following are terminal-output wireframes, not graphical UI screens. Normal task text is sanitized before printing; control/format characters render as `\uXXXX`.

### 4.1 Usage / Help Wireframe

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

### 4.2 Task List Wireframe

```text
----------------------
ID: 1
Description: Buy groceries
Status: todo
Created At: 2026-01-15 09:30:00
Updated At: 2026-01-15 09:30:00
----------------------
ID: 2
Description: Cook dinner
Status: done
Created At: 2026-01-15 09:31:00
Updated At: 2026-01-15 09:32:00
```

### 4.3 Search No-Result Wireframe

```text
No tasks found.
```

### 4.4 Stats Wireframe

```text
Total: 3
todo: 1
in-progress: 1
done: 1
```

### 4.5 Error Wireframe

```text
Error: Task not found with ID: 999
```

or for missing extra arguments:

```text
Error: Too many arguments
Usage:
    task-cli add "<description>"
    ...
```

## 5. Event Flow

### 5.1 Startup / Load Event Flow

```text
Process start
  │
  ├─ MainApp constructs TaskStorage(data/tasks.json)
  ├─ TaskStorage.load()
  │    ├─ file missing? ──yes──► return empty List<Task>
  │    └─ read UTF-8 ─► JsonParser.parse() ─► validate top-level JsonArray
  │                                   └─ validate each Task object/fields
  ├─ TaskManager(tasks)
  │    ├─ reject duplicate IDs
  │    ├─ preserve insertion order in LinkedHashMap
  │    └─ compute nextId = max ID + 1 (overflow guarded)
  ├─ TaskCli(manager).run(args)
  │    ├─ no args ─► print usage ─► exit 0 (no save)
  │    └─ switch command ─► validate args ─► query/mutate manager
  │
  ├─ isWriteCommand(args)?
  │    ├─ no ─► exit 0
  │    └─ yes ─► TaskStorage.save(manager.all())
  │                 └─ JsonSerializer pretty JSON ─► JsonUtils.write temp + move
  │
  └─ catch IOException / Json* / IllegalArgumentException / IllegalStateException
       └─ print sanitized "Error: ..." or "File error: ..." to stderr ─► exit 1
```

### 5.2 Write Command Event Flow (Example: `add`)

```text
User ──add "text"──► TaskCli
                       ├─ rejectExtraArgs(max=2)
                       ├─ argText(1) ─► non-null
                       └─ TaskManager.add(description)
                            ├─ requireText: trim + non-blank check
                            ├─ now(): local timestamp yyyy-MM-dd HH:mm:ss
                            ├─ allocateId(): nextId++ guarded
                            └─ tasks.put(newId, new Task(..., TODO, now, now))
TaskCli prints "Task added successfully (ID: N)"
MainApp isWriteCommand("add") == true ──► TaskStorage.save(manager.all())
  └─ JsonArray of task maps ─► JsonSerializer ─► JsonUtils.write(atomic replace)
```

### 5.3 Error Event Flow

```text
Validation / lookup / I/O / parse error
  ├─ thrown in TaskCli / TaskManager / TaskStorage / JsonUtils
  ├─ library-specific exception mapped by MainApp catch
  ├─ TerminalText.sanitizeMessage(e.getMessage())
  ├─ write "Error: <message>" or "File error: <message>" to stderr
  └─ System.exit(1); no subsequent save occurs
```

## 6. Normal Flow (Happy Path)

End-to-end happy path in a clean working directory with a built jar:

1. Start command `task-cli add "Buy groceries"`.
2. `MainApp` loads missing `data/tasks.json` as an empty list.
3. `TaskCli` validates two arguments and calls `TaskManager.add`.
4. Task ID `1` is created with status `todo`, trimmed description, and equal created/updated timestamps.
5. CLI prints `Task added successfully (ID: 1)`.
6. `MainApp` recognizes `add` as a write command and saves pretty JSON array to `data/tasks.json` using temp-file atomic replacement.
7. Start `task-cli list`; `MainApp` loads the saved task, `TaskCli` prints the task block with ID 1 / status `todo`, and no save occurs.
8. Start `task-cli mark-in-progress 1`; status becomes `in-progress`, `updatedAt` changes, success message prints, and file saves.
9. Start `task-cli mark-done 1`; status becomes `done`, `updatedAt` changes, success message prints, and file saves.
10. Start `task-cli stats`; output shows total `1`, `todo: 0`, `in-progress: 0`, `done: 1`, with no save.
11. Start `task-cli clear-done`; done task is removed, `Removed 1 completed task` prints, and file saves an empty JSON array.

Normal flow error-free outputs use standard output; exit code is `0` for each successful invocation.
