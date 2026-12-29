---
title: "Architecture and Technology Stack"
description: "Java 25+ module architecture, component responsibilities, execution flow, persistence, and build/run design."
date: "2026-12-29"
published: true
author: "Development Team"
tags: ["architecture", "java-modules", "jpms", "task-tracker-cli"]
document_id: "TTC-ARCH-001"
version: "1.1"
status: "Baseline"
parent: "01-overview/01-master-srs.md"
---

# Architecture and Technology Stack

## 1. Purpose

This document describes the technology stack, Java module architecture, package responsibilities, runtime execution flow, build/run process, and persistence design for the Task Tracker CLI.

## 2. Technology Stack

| Layer | Technology | Purpose |
|---|---|---|
| Language / runtime | Java 25+ | Application implementation and execution |
| Module system | Java modules (`module-info.java`) | Explicit module boundaries and dependencies |
| CLI | Java standard streams | Command parsing and text output |
| Persistence | Local JSON file `data/tasks.json` | Task storage |
| JSON library | Repository module `com.jsonutils` | Parsing, serialization, formatting, conversion, JSON path, file I/O |
| Build scripts | Bash + `javac` + `jar` | Compile modules and package executable jar |
| Test/build automation | None configured | Manual build and CLI verification |

The application has no external runtime dependencies, network calls, database, Maven, or Gradle build.

## 3. Java Module Graph

```text
com.app
 ├── requires com.cli
 ├── requires com.jsonutils
 └── requires com.tasktracker

com.cli
 ├── requires com.tasktracker
 └── requires com.jsonutils

com.tasktracker
 └── requires (none)

com.jsonutils
 └── requires (none)
```

| Module | Source root | Exported packages | Responsibilities |
|---|---|---|---|
| `com.app` | `src/com.app/` | None | Application entry point, startup, write-command decision, top-level error handling |
| `com.cli` | `src/com.cli/` | `cli`, `storage` | Command parsing/output, terminal sanitization, JSON task persistence |
| `com.tasktracker` | `src/com.tasktracker/` | `models`, `services` | Task model, statuses, task management rules |
| `com.jsonutils` | `src/com.jsonutils/` | `exception`, `parser`, `converter`, `serializer`, `formatter`, `path`, `lexer`, `token`, `object`, `array`, `utils` | Zero-dependency JSON functionality |

Packages are top-level names without a module prefix. For example, `src/com.cli/cli/TaskCli.java` declares `package cli;`, not `package com.cli.cli;`.

The `src/<module-name>/` directory name must match the module name in `module-info.java` because builds use `javac --module-source-path src`.

## 4. Component Responsibilities

| Component | Location | Responsibility |
|---|---|---|
| `MainApp` | `src/com.app/com/app/MainApp.java` | Resolves `data/tasks.json` relative to the working directory, loads tasks, runs CLI, saves for write commands, handles errors and exit code |
| `TaskCli` | `src/com.cli/cli/TaskCli.java` | Dispatches commands, validates argument shape, prints usage/tasks/stats, sanitizes output |
| `TerminalText` | `src/com.cli/cli/TerminalText.java` | Escapes ISO control and Unicode format characters in terminal output and error messages |
| `TaskStorage` | `src/com.cli/storage/TaskStorage.java` | Loads/saves JSON task arrays, maps between JSON objects and `Task` records, validates required fields |
| `TaskManager` | `src/com.tasktracker/services/TaskManager.java` | In-memory task collection, insertion-ordered ID map, add/update/delete/mark/search/clear/stats, timestamps, ID allocation |
| `Task` | `src/com.tasktracker/models/Task.java` | Immutable task record with update helpers |
| `TaskStatus` | `src/com.tasktracker/models/TaskStatus.java` | Enum mapping JSON codes and CLI names |
| `JsonParser` / `JsonLexer` | `src/com.jsonutils/parser/`, `src/com.jsonutils/lexer/` | Strict JSON tokenization and parsing with depth and duplicate-key policies |
| `JsonSerializer` / `JsonFormatter` | `src/com.jsonutils/serializer/`, `src/com.jsonutils/formatter/` | JSON serialization, escaping, pretty/compact formatting, circular-reference detection |
| `JsonUtils` | `src/com.jsonutils/utils/JsonUtils.java` | UTF-8 JSON file read/write, temp-file atomic replacement, parent directory creation |
| `JsonConverter` / `JsonObject` / `JsonArray` / `JsonPath*` | `src/com.jsonutils/*/` | Typed conversion, object/array wrappers, path get/set/remove/has support |

## 5. Layering

```text
+--------------------------------------------------+
| com.app: MainApp                                 |
|  startup, command write decision, error handling |
+--------------------------------------------------+
| com.cli: TaskCli, TerminalText, TaskStorage      |
|  presentation and persistence adapters           |
+--------------------------------------------------+
| com.tasktracker: TaskManager, Task, TaskStatus   |
|  domain rules and in-memory state                |
+--------------------------------------------------+
| com.jsonutils: parser/formatter/file/path APIs   |
|  zero-dependency infrastructure                  |
+--------------------------------------------------+
```

`TaskManager` does not depend on JSON or file I/O. `TaskStorage` depends on `TaskManager` models (`Task`, `TaskStatus`) and `com.jsonutils`. `MainApp` orchestrates the load → CLI run → optional save sequence.

## 6. Runtime Execution Flow

```text
main(args)
  │
  ├─ TaskStorage(Path.of("data", "tasks.json"))
  ├─ manager = TaskManager(storage.load())
  │     └─ missing file => empty list
  │     └─ existing file => parse/validate JSON array, build tasks
  ├─ TaskCli(manager).run(args)
  │     └─ parse command, validate arguments, mutate or query tasks, print result
  ├─ if isWriteCommand(args)
  │     └─ storage.save(manager.all())
  │           └─ serialize JSON array, write via temp file + atomic move
  └─ on error: print sanitized message to stderr, exit code 1
```

Read-only commands are `list`, `search`, `stats`, `help`, and no-argument invocation. Unknown commands fail before saving. All other recognized commands are treated as write commands.

## 7. Data Flow and Storage Boundary

- Input boundary: process arguments (`String[] args`), local file `data/tasks.json`, and environment working directory.
- Output boundary: standard output for normal command results and usage; standard error for failures.
- Persistence is whole-file: each write command reloads the task array at startup, applies one command, and writes the complete JSON array on success.
- File writes use UTF-8 and create missing parent directories. Writes go to a temporary file in the destination directory and replace the target using `ATOMIC_MOVE` where supported, with a `REPLACE_EXISTING` fallback.
- Reads require an existing regular file; a missing task file at startup is treated as an empty list.

## 8. Build and Run Process

```bash
./scripts/build.sh
./scripts/run.sh <command> [arguments]
java -jar dist/task-cli.jar <command> [arguments]
```

- `scripts/build.sh` changes to the repository root, removes `out/` and `dist/`, creates `dist/`, compiles all source files with `javac -d out --module-source-path src`, and packages `dist/task-cli.jar` with `com.app.MainApp` as the main class.
- `scripts/run.sh` changes to the repository root, exits with status `1` if `dist/task-cli.jar` is missing, and runs the jar with forwarded arguments.
- Running the jar directly uses the caller's working directory, so `data/tasks.json` resolves relative to that directory.

## 9. Architecture Decisions and Constraints

| Decision | Rationale | Consequence |
|---|---|---|
| Modular Java layout | Explicit domain boundaries and dependency direction | Directory names and module names must remain aligned |
| Custom JSON module | No external dependency/artifact management | JSON behavior is maintained in-repo |
| Insertion-ordered `LinkedHashMap<Integer, Task>` | Constant-time ID operations while preserving display order | Duplicate IDs must be rejected at load |
| Immutable `Task` record | Safe update semantics for description/status/timestamp changes | Updates replace map entries |
| Whole-file JSON persistence | Matches Roadmap.sh task-tracker scope | Not designed for concurrent writers or large-scale storage |
| Sanitized terminal output | Prevents control/format injection from stored tasks or arguments | Some non-printable characters display as `\uXXXX` |
| Atomic write replacement | Reduces partial-write corruption risk | Requires writable destination directory and temp-file support |
| No automated test framework | Repository currently provides build/run scripts only | Verification remains manual or requires adding a test setup |

## 10. Traceability

Architecture enforces `NFR-MAINT-001` (module boundaries), `NFR-SAFE-001` (atomic persistence), `NFR-SEC-001` (terminal sanitization), `NFR-SEC-003` (JSON depth limit), and `NFR-PORT-001` (Java/Bash runtime).
