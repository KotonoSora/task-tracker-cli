---
title: "Formal Test Cases"
description: "Structured formal test cases, fixtures, expected results, evidence requirements, and execution record."
date: "2026-12-29"
published: true
author: "Development Team"
tags: ["testing", "formal-test-cases", "verification", "fixtures"]
document_id: "TTC-TEST-001"
version: "1.1"
status: "Baseline"
parent: "05-verification/02-verification-and-testing.md"
---

# Formal Test Cases

## 1. Purpose

This document provides the formal test case specification for the Task Tracker CLI. It expands the verification test catalog in `02-verification-and-testing.md` into structured test cases with IDs, preconditions, test data, steps, expected results, and evidence requirements. Requirement/use-case definitions are in `../03-functional-requirements/01-cli-command-specification.md` and `../03-functional-requirements/03-use-cases-and-acceptance-criteria.md`.

## 2. Conventions

- **Test ID:** `FTC-<AREA>-<NN>` (Formal Test Case).
- **Maps to:** corresponding `VT-*` reference in `02-verification-and-testing.md` where applicable.
- **Priority:** `P1` = release-blocking/baseline acceptance, `P2` = important quality/edge behavior, `P3` = static/static-environment check.
- **Execution mode:** Manual CLI unless marked Static. The dependency-free suite under `tests/com/tests/` (run via `bash ./scripts/test.sh`) automates representative functional, JSON library, storage, security, and CLI integration checks corresponding to these formal cases; formal cases remain the acceptance reference for manual verification.
- **Isolation rule:** All mutating test cases run in a disposable working directory with a copy/built jar; no personal task data is used.
- **Evidence:** Automated run output (`PASS`/`FAIL` summary) or captured command line, stdout, stderr, exit code, and relevant `data/tasks.json` content/diff for manual pass/fail.

## 3. Test Data Fixtures

| Fixture | Purpose | Content summary |
|---|---|---|
| TD-EMPTY | Missing/empty store | Directory with no `data/tasks.json` |
| TD-MULTI | Mixed status list | 3 valid tasks: `todo`, `in-progress`, `done`, IDs `1`, `2`, `3`, ordered |
| TD-ONE-DONE | Singular clear-done | 1 `todo` task ID `1`, 1 `done` task ID `2` |
| TD-NO-DONE | Zero clear-done | 2 non-done tasks |
| TD-MISSING-FIELD | Load validation | Task object without `description` |
| TD-NONARRAY | Root validation | JSON object `{}` |
| TD-NONOBJECT | Element validation | JSON array `[1]` |
| TD-NONPOSITIVE | ID validation | Task with `id: 0` |
| TD-DUP-ID | Duplicate validation | Two task objects both `id: 1` |
| TD-BAD-STATUS | Status validation | Task with `status: 9` |
| TD-MALFORMED | Parser failure | Truncated JSON array `[` |
| TD-CONTROL | Terminal sanitization | Description containing ESC/control/format characters, e.g. JSON escape `\u001b[31m` |
| TD-DEEP | Depth limit | Nested JSON containers deeper than `256` (if passed directly to parser/format validation) |
| TD-DUP-KEY | Duplicate JSON key | Object containing duplicate key within task JSON |
| TD-SYMLINK | Write replacement behavior | Temp task path symlinked to another temp file |

Fixture creation is done only inside the temporary test directory and is removed after the test run.

## 4. Formal Test Case Specification

| Test ID | Maps to | Priority | Title | Preconditions | Steps / test data | Expected result | Evidence / cleanup |
|---|---|---|---|---|---|---|---|
| FTC-BLD-01 | VT-BLD-01 | P1 | Build produces jar | Repository checkout; Java 25+ | Run `./scripts/build.sh` | Exit `0`; `out/` populated; `dist/task-cli.jar` exists | Build output/exit; retain artifact |
| FTC-BLD-02 | VT-BLD-02 | P1 | Run through script | Jar built | Run `./scripts/run.sh help` | Usage text on stdout; exit `0` | Terminal transcript |
| FTC-BLD-03 | VT-BLD-03 | P2 | Missing jar failure | `dist/task-cli.jar` absent/renamed | Run `./scripts/run.sh help` | No usage; exit `1` | Terminal transcript; restore jar afterward |
| FTC-BLD-04 | VT-BLD-05 | P2 | Working-directory isolation | Jar built; clean temp dir | From temp dir run `java -jar /abs/path/dist/task-cli.jar add "x"` | `temp/data/tasks.json` created; repo root file unaffected | Temp file listing/content; cleanup temp |
| FTC-ADD-01 | VT-CMD-01 | P1 | Add task happy path | TD-EMPTY | Run `add "Buy groceries"` | Stdout `Task added successfully (ID: 1)`; exit `0`; file has task status `0`, description trimmed, timestamps equal/valid | Stdout/exit/JSON |
| FTC-ADD-02 | VT-ERR-06 | P1 | Add rejects blank description | TD-EMPTY | Run `add "   "` | Stderr `Error: Description cannot be blank`; exit `1`; no `data/tasks.json` created/modified | Stderr/exit/file check |
| FTC-ADD-03 | VT-ERR-01/02/03 | P2 | Add argument validation | TD-EMPTY | Run `add`; run `add "a" extra` | Missing/excess argument errors + usage on stderr; exit `1`; no save | Stderr/exit |
| FTC-UPD-01 | VT-CMD-02 | P1 | Update description happy path | TD-MULTI | Run `update 1 "Updated text"` | Stdout success ID `1`; ID/status/createdAt unchanged; description `Updated text`; updatedAt changed/valid | Stdout/exit/JSON diff |
| FTC-UPD-02 | VT-ERR-05 | P1 | Update unknown ID | TD-MULTI | Run `update 999 "x"` | Stderr `Error: Task not found with ID: 999`; exit `1`; file unchanged | Stderr/exit/hash diff |
| FTC-UPD-03 | VT-ERR-04 | P2 | Update non-numeric ID | TD-MULTI | Run `update abc "x"` | Stderr `Error: ID must be a number: abc`; exit `1`; no save | Stderr/exit |
| FTC-DEL-01 | VT-CMD-03 | P1 | Delete task happy path | TD-MULTI | Run `delete 2` | Stdout `Task deleted successfully (ID: 2)`; exit `0`; ID `2` absent; IDs `1,3` preserve order | Stdout/exit/JSON |
| FTC-DEL-02 | VT-ERR-05 | P2 | Delete unknown ID | TD-MULTI | Run `delete 999` | Stderr `Error: Task not found with ID: 999`; exit `1`; file unchanged | Stderr/exit/file |
| FTC-MARK-01 | VT-CMD-04 | P1 | Mark in-progress | TD-MULTI | Run `mark-in-progress 1` | Success text; JSON status `1`; updatedAt changed; description/createdAt unchanged | Stdout/exit/JSON |
| FTC-MARK-02 | VT-CMD-05 | P1 | Mark done | TD-MULTI | Run `mark-done 1` | Success text; JSON status `2`; updatedAt changed; description/createdAt unchanged | Stdout/exit/JSON |
| FTC-LIST-01 | VT-CMD-06 | P1 | List all tasks | TD-MULTI | Run `list` | Three task blocks in insertion order with separator/labels and sanitized fields; exit `0` | Stdout/exit |
| FTC-LIST-02 | VT-CMD-07/ERR-08 | P1 | List filtered / invalid status | TD-MULTI | Run `list todo`, `list in-progress`, `list done`; then `list blocked` | Each valid filter shows only matching tasks; blocked returns `Unknown status: blocked (use todo, in-progress, done)`, exit `1` | Stdout/stderr/exit |
| FTC-SRCH-01 | VT-CMD-08 | P1 | Search match and case-insensitivity | Tasks with descriptions `Buy groceries` and `Read book` | Run `search "GROC"` | Prints only `Buy groceries` task block in insertion order; exit `0` | Stdout/exit |
| FTC-SRCH-02 | VT-CMD-09/ERR-07 | P2 | Search no match and blank | TD-MULTI | Run `search "zzz"`; run `search "   "` | No match prints `No tasks found.`, exit `0`; blank prints `Error: Search keyword cannot be blank`, exit `1`; no save | Stdout/stderr/exit |
| FTC-CLR-01 | VT-CMD-10/12 | P1 | Clear done plural/singular | TD-MULTI then TD-ONE-DONE | Run `clear-done` on each fixture | Removes only done tasks; messages `Removed 1 completed task` / `Removed 2 completed tasks`; saved tasks contain non-done only | Stdout/exit/JSON |
| FTC-CLR-02 | VT-CMD-11 | P2 | Clear done zero tasks | TD-NO-DONE | Run `clear-done` | Prints `Removed 0 completed tasks`; exit `0`; write command still saves/reserializes file | Stdout/exit/JSON |
| FTC-STAT-01 | VT-CMD-13 | P1 | Stats counts | TD-MULTI | Run `stats` | Output `Total: 3`, `todo: 1`, `in-progress: 1`, `done: 1`; exit `0` | Stdout/exit |
| FTC-HELP-01 | VT-CMD-14 | P1 | Help and no args | Jar built | Run `help`; run with no args | Identical usage text listing all commands; exit `0`; no file write | Stdout/exit |
| FTC-ERR-01 | VT-ERR-01 | P2 | Unknown command | Temp dir | Run `nope` | Stderr `Error: Unknown command: nope` + usage; exit `1`; no save | Stderr/exit |
| FTC-STOR-01 | VT-STOR-01/02 | P1 | Missing store and first write | TD-EMPTY | Run `list`; then `add "first"` | Empty list no error/no file required; add creates `data/tasks.json` and parent directory; valid JSON array | Stdout/exit/file |
| FTC-STOR-02 | VT-REL-03 | P1 | Read-only commands do not save | Valid store; record content and mtime | Run `list`, `search "a"`, `stats`, `help`, no args | Content and mtime unchanged; no temp file remains | Hash/mtime/directory listing |
| FTC-STOR-03 | VT-ERR-09…15 | P1 | Invalid task store fixtures | One fixture per TD-MISSING-FIELD, TD-NONARRAY, TD-NONOBJECT, TD-NONPOSITIVE, TD-DUP-ID, TD-BAD-STATUS, TD-MALFORMED | Run `list` for each fixture | Each fails before mutation with clear `Error: ...`, exit `1`, no stack trace; expected message per fixture; file unchanged | Stderr/exit/file |
| FTC-STOR-04 | VT-STOR-04 | P2 | Extra object field ignored | Task object with extra `"extra": "value"` | Run `list`; then `update 1 "new"` | Load succeeds; save output contains only required fields (extra field not preserved) | Stdout/exit/JSON |
| FTC-REL-01 | VT-REL-01/02 | P1 | Atomic write / temp cleanup | Temp dir with task file; normal and simulated move/write failure | Run write command; inspect directory; simulate failure per environment | Successful write replaces file with no residual temp; failure reports `File error: ...`, leaves original uncorrupted where possible, cleans temp file when possible | Directory listing/file diff/error output |
| FTC-SEC-01 | VT-SEC-01/02 | P1 | Terminal sanitization | TD-CONTROL and CLI argument containing ESC/bidi character | Run `list`, `search`, unknown command/error | Control/format chars display as `\uXXXX`; terminal does not execute escape sequences; error newlines preserved for usage | Terminal transcript/captured bytes |
| FTC-SEC-02 | VT-SEC-04/05 | P2 | JSON duplicate key and depth limit | TD-DUP-KEY and TD-DEEP | Run `list` / parser validation | Duplicate key rejected; deep nesting rejected with maximum depth error; no stack overflow/crash | Stderr/exit |
| FTC-SEC-03 | VT-SEC-03 | P2 | No secrets/network/shell in application | Source checkout | Static inspect source/module descriptors for credentials, network calls, process spawning | None found; no embedded secret values | Static review note |
| FTC-SEC-04 | VT-SEC-07 | P2 | Serializer safety (static/library check) | Source/library access | Review serializer checks for circular refs, non-finite numbers, non-string map keys | `JsonSerializationException` paths exist; no infinite recursion in reviewed logic | Static review note |
| FTC-PERF-01 | VT-PERF-01…03 | P3 | Performance design checks | Source checkout | Inspect `TaskManager` map, serializer `formatGenerated`, stats total computation | ID operations use map while preserving order; serializer bypasses parse validation for generated JSON; stats sums count map | Static review note |

## 5. Execution Record Template

```text
Test execution ID:
Baseline / CR:
Build artifact version/checksum:
Environment (OS, Java version, shell):
Working directory / fixture:
Case results:
  FTC-XXX-NN: PASS | FAIL | BLOCKED — evidence reference:
Defects opened:
Exit decision:
```

## 6. Traceability and Maintenance

- Update this document when `02-verification-and-testing.md` adds/removes/changes `VT-*` cases.
- Update affected formal cases when behavior, validation messages, schema, or security controls change under an approved CR.
- Keep `05-verification/01-verification-and-traceability.md` and `01-overview/02-ieee-830-compliance-map.md` reconciled with formal test coverage.
