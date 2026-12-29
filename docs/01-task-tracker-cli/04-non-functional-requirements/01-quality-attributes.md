---
title: "Non-Functional Requirements and Quality Attributes"
description: "Performance, reliability, safety, security, portability, maintainability, data requirements, and constraints."
date: "2026-12-29"
published: true
author: "Development Team"
tags: ["nfr", "quality-attributes", "security", "performance"]
document_id: "TTC-NFR-001"
version: "1.1"
status: "Baseline"
parent: "01-overview/01-master-srs.md"
---

# Non-Functional Requirements and Quality Attributes

## 1. Purpose

This document defines performance, reliability, safety, security, portability, maintainability, usability, and constraint requirements for the Task Tracker CLI feature.

## 2. Performance Requirements

| ID | Requirement | Implementation approach | Verification |
|---|---|---|---|
| NFR-PERF-001 | Task lookup, update, mark, and deletion by ID shall be expected O(1) in memory while preserving display order. | `TaskManager` uses `LinkedHashMap<Integer, Task>`. | Review data structure and exercise operations on sample data. |
| NFR-PERF-002 | Full task list, status filter, search, stats counting, load, and save are O(n) in task count. | Single pass over task values; linear JSON parse/serialize. | Inspect algorithm and observe operation on sample data. |
| NFR-PERF-003 | JSON serialization shall avoid redundant JSON parse validation for JSON it generated. | `JsonSerializer` calls `JsonFormatter.formatGenerated`; direct formatter consumers still validate. | Review call path and run save command. |
| NFR-PERF-004 | Stats shall avoid copying the task list solely to compute total. | Sum status count values. | Code review. |
| NFR-PERF-005 | JSON parser nesting depth shall default to `256` to bound recursion. | `JsonParser.DEFAULT_MAX_DEPTH`. | Parse deeply nested input and observe depth error. |

## 3. Reliability and Data Integrity Requirements

| ID | Requirement | Implementation approach | Verification |
|---|---|---|---|
| NFR-REL-001 | Writes shall not leave a truncated target file if the write fails before replacement. | Temp file in destination directory, then atomic move where supported, fallback move, temp cleanup. | Inspect `JsonUtils.write`; simulate unwritable target/temp failure. |
| NFR-REL-002 | Missing task file shall be treated as an empty task store without error. | `TaskStorage.load` returns new empty list when `!Files.exists(file)`. | Run `list`/`add` with no `data/tasks.json`. |
| NFR-REL-003 | Invalid task data shall fail fast with a clear error and no save. | `TaskStorage` validation, `TaskManager` duplicate ID check, `MainApp` catches exceptions before write flow completes. | Load malformed/duplicate-ID data and verify exit `1` plus `Error:` message. |
| NFR-REL-004 | Failed lookup/validation shall not partially mutate or save state. | Validate arguments and lookup before map mutation; save occurs only after `TaskCli.run` returns. | Exercise invalid `update`, `delete`, `mark-*`, blank add. |
| NFR-REL-005 | Write commands shall create missing parent directories for `data/tasks.json`. | `JsonUtils.write` calls `Files.createDirectories(parent)`. | Delete `data/` and run `add`. |
| NFR-REL-006 | Temp files shall be cleaned up on write failure. | `finally { Files.deleteIfExists(tempFile); }`. | Simulate move/write failure and inspect directory. |

## 4. Safety Requirements

For this application, safety means protection from local data loss or corruption.

| ID | Requirement | Implementation approach |
|---|---|---|
| NFR-SAFE-001 | The system shall prefer atomic replacement for task file writes. | `Files.move(..., ATOMIC_MOVE, REPLACE_EXISTING)` with fallback. |
| NFR-SAFE-002 | The system shall reject duplicate and non-positive task IDs at load. | `TaskStorage` positive check; `TaskManager` `putIfAbsent` duplicate check. |
| NFR-SAFE-003 | The system shall prevent ID overflow into negative IDs. | `allocateId` guard and `Task ID limit reached` error. |
| NFR-SAFE-004 | The system shall not modify the task file for read-only commands. | `MainApp.isWriteCommand` allow-list of read-only commands. |

## 5. Security Requirements

### 5.1 Trust Boundaries

| Boundary | Input | Risk | Control |
|---|---|---|---|
| User terminal | CLI arguments | Control/format sequence injection into output/errors; invalid IDs; extra/missing arguments | Strict argument count, integer parsing, status allow-list, `TerminalText.sanitize` on output and error messages |
| Local filesystem | `data/tasks.json` | Malformed or malicious JSON; terminal injection through stored strings; duplicate/negative IDs | Strict JSON parser with duplicate-key rejection and depth limit; field validation; terminal sanitization of printed task fields/errors; atomic replacement |
| Build/runtime | Java 25+, Bash scripts | Missing artifact; command forwarding | `run.sh` checks jar existence and forwards `"$@"` quoted; no shell invocation of user text in application |

### 5.2 Security Requirements Table

| ID | Requirement | Implementation approach |
|---|---|---|
| NFR-SEC-001 | Terminal-facing output containing external/task text shall escape ISO control and Unicode format characters. | `TerminalText.sanitize` for task descriptions/timestamps; `sanitizeMessage` for stderr messages while preserving `\n`. |
| NFR-SEC-002 | The application shall not require embedded credentials, network access, or shell execution. | No network code, no hardcoded secrets, no shell command construction in Java source. |
| NFR-SEC-003 | JSON parsing shall reject duplicate object keys by default and enforce a maximum depth. | `JsonParser` default `DuplicateKeyPolicy.REJECT`, default max depth `256`. |
| NFR-SEC-004 | JSON serialization shall reject circular references and non-finite numbers. | `JsonSerializer` identity-based `visited` set; finite checks for `Double`/`Float`. |
| NFR-SEC-005 | File writes shall avoid writing directly to a symlink target path when replacing content. | Temp file + move replacement semantics; target path is replaced as a directory entry. |
| NFR-SEC-006 | Task file path shall be fixed by the application rather than accepted from CLI arguments. | `MainApp` constant `Path.of("data", "tasks.json")`; CLI has no file-path option. |

The feature performs no authentication or authorization and is intended for a single local user. It has no secrets management, session handling, or remote attack surface.

## 6. Software Quality Attributes

### 6.1 Maintainability

| ID | Requirement | Implementation approach |
|---|---|---|
| NFR-MAINT-001 | The codebase shall use explicit Java module boundaries. | `com.app`, `com.cli`, `com.tasktracker`, `com.jsonutils` with module-info. |
| NFR-MAINT-002 | Domain rules shall remain independent of JSON and file I/O. | `TaskManager` depends only on `models`. |
| NFR-MAINT-003 | Documentation shall be modular and follow the numbered-folder convention. | Files under `docs/01-task-tracker-cli/<nn-domain>/<nn-document>.md`. |
| NFR-MAINT-004 | Verification shall include an automated dependency-free regression suite. | `tests/com/tests/` compiled and executed by `bash ./scripts/test.sh` via built-in `com.tests.TestRunner`. |

### 6.2 Portability and Compatibility

| ID | Requirement | Implementation approach |
|---|---|---|
| NFR-PORT-001 | The application shall run on Java 25+ on Linux, macOS, and Windows with Bash. | Standard Java APIs, no platform-specific code; Bash scripts target Linux/macOS/Git Bash. |
| NFR-PORT-002 | The task file location shall be relative to the process working directory. | `Path.of("data", "tasks.json")`; `scripts/run.sh` changes to repository root. |
| NFR-PORT-003 | The project shall build without external artifact repositories. | `javac`/`jar` only through `scripts/build.sh`. |

### 6.3 Usability

| ID | Requirement | Implementation approach |
|---|---|---|
| NFR-USE-001 | Users shall be able to discover commands from `help` and no-argument invocation. | Shared `USAGE` text in `TaskCli`. |
| NFR-USE-002 | Command success and error output shall be deterministic and consistent. | Fixed message strings; stderr prefix `Error:` or `File error:`; exit `1` on failure. |
| NFR-USE-003 | Task output shall be readable in labeled blocks. | Separator plus ID, Description, Status, Created At, Updated At lines. |

## 7. Data Requirements

| ID | Requirement | Implementation / specification reference |
|---|---|---|
| NFR-DATA-001 | Task records shall contain required fields `id`, `description`, `status`, `createdAt`, and `updatedAt` with documented types and constraints. | `../03-functional-requirements/04-data-dictionary-and-schema-migrations.md` §2; `Task` model |
| NFR-DATA-002 | Task store shall be UTF-8 JSON array in `data/tasks.json` relative to process working directory. | `../03-functional-requirements/02-task-model-and-storage.md`; data dictionary §3 |
| NFR-DATA-003 | Loaded IDs shall be positive and unique; status codes limited to `0`, `1`, `2`; required fields must exist. | `TaskStorage.fromJson`, `TaskManager` constructor |
| NFR-DATA-004 | Unknown JSON fields are ignored on load and not preserved on subsequent save; schema-affecting changes require CR/migration plan. | Data dictionary §3.4; `../06-requirements-engineering/02-change-request-management.md` |
| NFR-DATA-005 | Whole-file load/save stores tasks in insertion order; no database server/index/version marker is used at baseline. | `TaskManager` map; data dictionary §3.1 |
| NFR-DATA-006 | Task text and error content printed to terminal shall be sanitized; write replacement shall use temp file and atomic move where supported. | NFR-SEC-001, NFR-REL-001, NFR-SAFE-001 |
| NFR-DATA-007 | Data retention is user-controlled via `delete` and `clear-done`; no automatic expiry or encryption-at-rest requirement at baseline. | Data dictionary §3.5; CLI spec |

## 8. Constraints and Trade-offs

- Whole-file load/save per CLI invocation is simple and reliable for small personal task lists but not optimized for very large files or concurrent processes.
- The in-memory map does not provide inter-process locking; concurrent CLI processes can overwrite each other's saved state.
- `search` and `list` scan tasks linearly; acceptable for local CLI scale.
- No automated tests are configured; verification is manual unless a test framework is introduced.
- Terminal sanitization intentionally changes display of control/format characters into `\uXXXX` escapes rather than emitting raw control sequences.
- Timestamps use the local time zone and seconds precision; no timezone metadata is stored.
