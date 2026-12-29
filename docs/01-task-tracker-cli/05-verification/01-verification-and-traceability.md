---
title: "Verification, Traceability, and Acceptance Criteria"
description: "Requirement traceability matrix, verification methods, acceptance scenarios, glossary appendix, and TBD register."
date: "2026-12-29"
published: true
author: "Development Team"
tags: ["verification", "traceability", "acceptance-criteria"]
document_id: "TTC-VER-001"
version: "1.1"
status: "Baseline"
parent: "01-overview/01-master-srs.md"
---

# Verification, Traceability, and Acceptance Criteria

## 1. Purpose

This document links requirements to implementation locations, defines verification methods, provides manual acceptance scenarios, includes a glossary appendix, and records open items.

Related specifications:

- Test strategy, test case catalog (`VT-*`), defect handling, and test reporting: `02-verification-and-testing.md`
- Use cases, flows, acceptance criteria (`UC-*`, `AC-*`): `../03-functional-requirements/03-use-cases-and-acceptance-criteria.md`
- Role and verification responsibilities: `../04-non-functional-requirements/02-role-permission-matrix.md`
- Baseline change control: `../06-requirements-engineering/02-change-request-management.md`

## 2. Requirement Traceability Matrix

| Requirement | Primary implementation | Verification method |
|---|---|---|
| FR-ADD-001 | `TaskManager.add`, `TaskManager.allocateId`, `TaskCli` add case | Manual CLI scenario A1; code review |
| FR-UPD-001 | `TaskManager.update`, `TaskCli` update case | Manual CLI scenario A2; code review |
| FR-DEL-001 | `TaskManager.delete`, `TaskCli` delete case | Manual CLI scenario A3; code review |
| FR-MARK-001 | `TaskManager.mark`, `TaskCli` mark cases | Manual CLI scenarios A4/A5; code review |
| FR-LIST-001 | `TaskManager.all`, `TaskManager.listWithStatus`, `TaskCli` list case | Manual CLI scenarios B1/B2; code review |
| FR-SRCH-001 | `TaskManager.search`, `TaskCli` search case | Manual CLI scenario B3; code review |
| FR-STAT-001 | `TaskManager.statusCounts`, `TaskCli` stats case | Manual CLI scenario B4; code review |
| FR-HELP-001 | `TaskCli` USAGE, no-arg flow, help case | Manual CLI scenario C1 |
| FR-CLR-001 | `TaskManager.clearDone`, `TaskCli` clear-done case | Manual CLI scenario A6; code review |
| FR-STRG-001 | `TaskStorage.load`, `MainApp` startup flow | Manual CLI scenario D1; code review |
| FR-STRG-002 | `MainApp.isWriteCommand`, `MainApp` save branch | Manual CLI scenario D2; code review |
| FR-STRG-003 | `TaskStorage.fromJson`, `TaskManager` constructor, `MainApp` catches | Malformed-file scenarios D3–D7; code review |
| FR-ERR-001 | `TaskCli` argument validation, `TaskManager.requireText`, `MainApp` error handling | CLI error scenarios E1–E9; code review |
| FR-JSON-001 | `src/com.jsonutils/` modules and README | Code review; build |
| FR-JSON-002 | `JsonSerializer` circular/number/key checks | Code review; manual library check if needed |
| NFR-PERF-001 | `TaskManager.tasks` (`LinkedHashMap`) | Code review |
| NFR-PERF-002 | Linear task streams and JSON I/O | Code review |
| NFR-PERF-003 | `JsonSerializer.serializer` → `JsonFormatter.formatGenerated` | Code review; save command path |
| NFR-PERF-004 | `TaskCli` stats total calculation | Code review |
| NFR-PERF-005 | `JsonParser.DEFAULT_MAX_DEPTH` | Code review; deep JSON input |
| NFR-REL-001 | `JsonUtils.write` temp file and move | Code review; failure simulation |
| NFR-REL-002 | `TaskStorage.load` missing-file branch | Scenario D1 |
| NFR-REL-003 | Storage/model validation and `MainApp` catches | Scenarios D3–D7 |
| NFR-REL-004 | Pre-mutation validation in `TaskManager`; save after CLI returns | Error scenarios E1–E9 |
| NFR-REL-005 | `JsonUtils.write` createDirectories | Scenario D1 with deleted `data/` |
| NFR-REL-006 | `JsonUtils.write` finally delete temp | Code review; failure simulation |
| NFR-SAFE-001 | `JsonUtils.write` atomic move with fallback | Code review |
| NFR-SAFE-002 | `TaskStorage.fromJson` id check; `TaskManager` duplicate check | Scenarios D5/D6 |
| NFR-SAFE-003 | `TaskManager.allocateId` overflow guard | Code review |
| NFR-SAFE-004 | `MainApp.isWriteCommand` read-only allow-list | Scenario D2 |
| NFR-SEC-001 | `TerminalText.sanitize` / `sanitizeMessage` used by CLI/MainApp | Scenario E10; code review |
| NFR-SEC-002 | Source review; no credentials/network/shell execution | Repository review |
| NFR-SEC-003 | `JsonParser` defaults | Code review; duplicate-key/depth input |
| NFR-SEC-004 | `JsonSerializer` validation | Code review |
| NFR-SEC-005 | `JsonUtils.write` move replacement | Code review |
| NFR-SEC-006 | `MainApp.DATA_FILE` constant | Code review |
| NFR-MAINT-001 | `module-info.java` files | Build; code review; `bash ./scripts/test.sh` |
| Automated verification suite | `tests/com/tests/`, `scripts/test.sh` | `bash ./scripts/test.sh` |
| NFR-MAINT-002 | Module/package dependencies | Code review |
| NFR-MAINT-003 | Numbered docs structure | This document set review |
| NFR-MAINT-004 | `tests/com/tests/`, `scripts/test.sh`, `TestRunner` | `bash ./scripts/test.sh` |
| NFR-PORT-001 | Standard Java APIs; Bash scripts | Build/run on target shell |
| NFR-PORT-002 | Relative `data/tasks.json`; `scripts/run.sh` cd | Scenario D1/D8 |
| NFR-PORT-003 | `scripts/build.sh` uses only `javac`/`jar` | Build |
| NFR-USE-001 | `TaskCli.USAGE` | Scenario C1 |
| NFR-USE-002 | Fixed CLI messages and `MainApp` error formatting | Scenarios A1–E9 |
| NFR-USE-003 | `TaskCli.printTasks` block format | Scenario A1/B1 |

## 3. Verification Methods

1. **Build verification:** Run `./scripts/build.sh`; confirm exit code `0`, `out/` populated, and `dist/task-cli.jar` created.
2. **Static review:** Confirm requirement-to-symbol mapping in §2 and check validation/security paths in source.
3. **Manual CLI verification:** Run scenarios in §4 against a disposable working directory or backup of `data/tasks.json`. Because mutating commands modify `data/tasks.json`, avoid using real task data.
4. **Failure-path verification:** Use temporary copies/working directories to test malformed JSON, invalid arguments, missing jar, and write failures.

The repository includes a dependency-free automated test suite under `tests/com/tests/`, run with `bash ./scripts/test.sh` (builds the application, compiles tests against modules, and runs `com.tests.TestRunner`). No external test framework is required; environment-dependent scenarios remain manual.

## 4. Acceptance Scenarios

### 4.1 Setup

```bash
./scripts/build.sh
mkdir -p /tmp/task-tracker-check
cd /tmp/task-tracker-check
java -jar /path/to/task-tracker-cli/dist/task-cli.jar help
```

### A. Task lifecycle

- **A1 Add:** Run `add "Buy groceries"`. Expect `Task added successfully (ID: 1)`, `data/tasks.json` created with one task, status `0`, timestamps `yyyy-MM-dd HH:mm:ss`.
- **A2 Update:** Run `update 1 "Buy groceries and cook dinner"`. Expect status/createdAt unchanged, description and updatedAt changed, success message.
- **A3 Delete:** Run `delete 1`. Expect success message and task removed from `data/tasks.json`.
- **A4 Mark in progress:** Add task, run `mark-in-progress <id>`. Expect success message and JSON status `1`.
- **A5 Mark done:** Add task, run `mark-done <id>`. Expect success message and JSON status `2`.
- **A6 Clear done:** With multiple tasks including done tasks, run `clear-done`. Expect `Removed <n> completed task(s)`; JSON contains only non-done tasks; `n = 1` singular message.

### B. Queries

- **B1 List all:** With tasks in multiple statuses, run `list`. Expect all tasks in insertion order with labeled blocks.
- **B2 List by status:** Run `list todo`, `list in-progress`, `list done`. Expect filtering by exact status name; unknown status errors.
- **B3 Search:** Run `search "GROC"` against `"Buy groceries"`. Expect match; run `search "missing"` and expect `No tasks found.`.
- **B4 Stats:** Run `stats`. Expect `Total: N`, then `todo:`, `in-progress:`, `done:` including zeros.

### C. Help

- **C1 Help/no args:** Run `help` and no arguments. Expect identical usage text listing all commands; no file modification.

### D. Storage

- **D1 Missing file:** In a clean working directory without `data/tasks.json`, run `list` and `add "test"`. Expect empty list result/no error; add creates `data/` and JSON file.
- **D2 Read-only no save:** Record file hash/mtime, run `list`, `search`, `stats`, `help`, no args. Expect file unchanged.
- **D3 Malformed JSON:** Put invalid JSON in `data/tasks.json`, run any command. Expect stderr `Error: ...`, exit `1`, no stack trace.
- **D4 Non-array root:** Put `{}` in file, run `list`. Expect `Error: File must contain a JSON array`, exit `1`.
- **D5 Non-positive ID:** Put task with `id: 0` or `-1`. Expect `Error: Task id must be positive: ...`, exit `1`.
- **D6 Duplicate ID:** Put two tasks with same ID. Expect `Error: Duplicate task ID: ...`, exit `1`.
- **D7 Missing/invalid status:** Remove `status` or set `status: 9`. Expect validation error, exit `1`.
- **D8 Working directory:** Run `java -jar ...` from another directory and verify `data/tasks.json` resolves under the caller's directory, not repository root.

### E. Errors and security

- **E1 Unknown command:** `task-cli nope` → `Error: Unknown command: nope` + usage, exit `1`.
- **E2 Missing argument:** `task-cli add` → `Error: Missing argument` + usage, exit `1`.
- **E3 Extra argument:** `task-cli list todo extra` → `Error: Too many arguments` + usage, exit `1`.
- **E4 Invalid ID:** `task-cli delete abc` → `Error: ID must be a number: abc`, exit `1`.
- **E5 Missing task:** `task-cli update 999 "x"` → `Error: Task not found with ID: 999`, exit `1`, file unchanged.
- **E6 Blank description:** `task-cli add "   "` → `Error: Description cannot be blank`, exit `1`.
- **E7 Blank search:** `task-cli search "   "` → `Error: Search keyword cannot be blank`, exit `1`.
- **E8 Invalid status:** `task-cli list blocked` → `Error: Unknown status: blocked (use todo, in-progress, done)`, exit `1`.
- **E9 Write failure:** Make `data/` unwritable, run `add`. Expect `File error: ...`, exit `1`, no partial temp file promised beyond cleanup attempt.
- **E10 Terminal sanitization:** Add task containing escape/control sequence (for example via JSON `\u001b[31m` or shell argument); `list`/`search` display escaped `\u001b...` rather than executing terminal escape sequence.

### F. Build/run

- **F1 Build:** `./scripts/build.sh` succeeds and creates `dist/task-cli.jar`.
- **F2 Missing jar:** Remove `dist/task-cli.jar` and run `./scripts/run.sh help`; expect exit `1`.
- **F3 Direct jar:** `java -jar dist/task-cli.jar stats` works from repository root.

## 5. TBD / Open Items

| ID | Item | Status | Owner |
|---|---|---|---|
| TBD-001 | Adopt a third-party Java test framework (e.g., JUnit) if framework-level reporting/features become required; dependency-free automated tests are currently in `tests/com/tests/`. | Open (deferred) | Maintainers |
| TBD-002 | Define cross-process ID persistence semantics if reuse after deleting highest ID is undesired. | Open | Product/maintainers |
| TBD-003 | Define behavior for concurrent CLI writers or file locking if multi-process use becomes important. | Open | Maintainers |
| TBD-004 | Define timestamp validation for externally edited `createdAt`/`updatedAt` values. | Open | Maintainers |

## 6. Appendix: Glossary

| Term | Definition |
|---|---|
| Atomic move | Filesystem operation replacing a target path with a fully written temp file as one visible step where supported |
| Blank | `null`, empty, or whitespace-only string as determined by `String.isBlank()` |
| CLI name | External status string used in commands: `todo`, `in-progress`, `done` |
| JSON code | Stored integer status code: `0`, `1`, `2` |
| Read-only command | Command that never writes `data/tasks.json` |
| Write command | Command that saves the complete task array after success |
| Sanitization | Escaping control and Unicode format characters before terminal output |
| SRS | Software Requirements Specification |
