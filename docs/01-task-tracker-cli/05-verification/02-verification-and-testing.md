---
title: "Verification and Testing Specification"
description: "Verification/testing strategy, environment, test levels, entry/exit criteria, test catalog, and reporting."
date: "2026-12-29"
published: true
author: "Development Team"
tags: ["verification", "testing", "test-strategy", "quality"]
document_id: "TTC-VER-002"
version: "1.1"
status: "Baseline"
parent: "01-overview/01-master-srs.md"
---

# Verification and Testing Specification

## 1. Purpose

This document defines how the Task Tracker CLI feature is verified and tested: verification methods, test environment, test levels, entry/exit criteria, test case catalog, security/persistence checks, defect classification, and reporting. Requirement-to-implementation traceability is maintained separately in `01-verification-and-traceability.md`; business acceptance scenarios are defined in `../03-functional-requirements/03-use-cases-and-acceptance-criteria.md`; structured formal test cases are in `03-formal-test-cases.md`.

## 2. Verification vs Validation

| Activity | Question answered | Primary evidence |
|---|---|---|
| Verification | Are we building the specification correctly? | Static review, build checks, test cases, traceability matrix |
| Validation | Are we building the right user behavior? | Use case acceptance criteria, manual CLI acceptance scenarios, user workflow checks |

## 3. Verification Methods

| Method | Scope | When used |
|---|---|---|
| Static inspection | Source code, module descriptors, scripts, docs | On every change and baseline review |
| Build verification | `./scripts/build.sh` compilation and jar packaging | On every source/script change |
| Automated test suite | `bash ./scripts/test.sh` dependency-free Java tests under `tests/com/tests/` covering task manager, JSON library, storage, security sanitization, and CLI integration | On every source/test change |
| Functional manual testing | CLI command outputs, exit codes, file effects | On every command/behavior change |
| Negative/error testing | Invalid args, malformed JSON, missing files, invalid IDs | On validation/parser/persistence changes |
| Persistence and integrity testing | Load/save schema, atomic replacement, temp cleanup, read-only behavior | On storage/JSON utility changes |
| Security testing | Terminal sanitization, duplicate keys, depth limit, no network/shell/secrets | On security-sensitive changes and release |
| Regression testing | Re-run affected command and storage scenarios | After fixes/enhancements |
| Portability/release check | Java 25+ and Bash launch flow | At release baseline |

The repository now includes a dependency-free automated test harness invoked with `bash ./scripts/test.sh`. It compiles the application with `scripts/build.sh`, compiles tests under `tests/com/tests/` against the compiled modules, and runs them with `com.tests.TestRunner`. No external test framework or dependency is required; environment-dependent checks remain manual where noted in §11.

## 4. Test Environment

Required environment:

- Java 25+ runtime and `javac`/`jar` for build.
- Bash-compatible shell on Linux, macOS, or Windows Git Bash.
- Writable disposable working directory for mutating tests.
- Built `dist/task-cli.jar`.

Recommended isolation setup:

```bash
bash ./scripts/test.sh
./scripts/build.sh
mkdir -p /tmp/task-tracker-test
cd /tmp/task-tracker-test
java -jar /absolute/path/to/task-tracker-cli/dist/task-cli.jar help
```

Do not run mutating test cases against personal/production task data. Use a temporary directory or copy/backup `data/tasks.json` before testing. Because the jar resolves `data/tasks.json` relative to the current working directory, changing to a temporary directory isolates storage while still using the built jar.

## 5. Test Levels

| Level | Description | Evidence |
|---|---|---|
| Static / unit review | Inspect classes, methods, module boundaries, validation branches, and data structures | Review checklist/notes |
| Integration | Exercise CLI command through `MainApp` → `TaskCli` → `TaskManager` → `TaskStorage` → file | Captured CLI output/exit code and JSON file |
| System / acceptance | Execute use-case scenarios from `03-use-cases-and-acceptance-criteria.md` | Acceptance checklist |
| Security | Exercise malicious/control text, malformed JSON, depth/duplicate keys, file write behavior | Security test results |
| Regression | Re-run affected scenarios after change | Regression subset results |

## 6. Entry and Exit Criteria

### Entry criteria

- Build script compiles and `dist/task-cli.jar` exists.
- Scope/change request is approved for the iteration or baseline.
- Test workspace is isolated from personal data.
- Test data fixtures are prepared for persistence/error cases.

### Exit criteria

- All `Must` functional acceptance criteria pass or have approved exceptions.
- Build succeeds with no compilation errors.
- Critical/high defects are resolved or explicitly waived.
- Security checks for terminal output, parser limits, and atomic write behavior pass.
- Traceability matrix is updated for changed requirements.
- Test report/evidence is recorded, including environment and commit/baseline identification.

## 7. Test Case Catalog

### 7.1 Build and Launch

| Test ID | Scenario | Steps / input | Expected result | Covers |
|---|---|---|---|---|
| VT-AUTO-01 | Automated suite passes | Run `bash ./scripts/test.sh` | Build succeeds, all tests print `PASS`, summary shows `failed: 0`, exit `0` | AC-GEN-01…05, FR/UC coverage |
| VT-BLD-01 | Build succeeds | Run `./scripts/build.sh` | Exit `0`; `out/` populated; `dist/task-cli.jar` exists | AC-GEN-01, NFR-PORT-003 |
| VT-BLD-02 | Run via script | Run `./scripts/run.sh help` after build | Usage printed; exit `0` | AC-GEN-02, NFR-PORT-001 |
| VT-BLD-03 | Missing jar | Remove/rename `dist/task-cli.jar`, run `./scripts/run.sh help` | No usage; exit `1` | `run.sh` failure path |
| VT-BLD-04 | Direct jar | From repo root run `java -jar dist/task-cli.jar stats` | Stats output; exit `0` | Launch interface |
| VT-BLD-05 | Working-directory isolation | From temp directory run direct jar `add "x"` | `data/tasks.json` created under temp dir, not repo root | NFR-PORT-002 |

### 7.2 Command Happy Paths

| Test ID | Scenario | Steps / input | Expected result | Covers |
|---|---|---|---|---|
| VT-CMD-01 | Add task | `add "Buy groceries"` | Success ID message; JSON array contains task with status `0`, timestamps formatted | UC-01, FR-ADD-001, FR-STRG-002 |
| VT-CMD-02 | Update task | Add task then `update 1 "New text"` | Success message; description/updatedAt changed; ID/status/createdAt unchanged | UC-02, FR-UPD-001 |
| VT-CMD-03 | Delete task | Add two tasks then `delete 1` | Success message; remaining task only; order preserved | UC-03, FR-DEL-001 |
| VT-CMD-04 | Mark in progress | Add task, `mark-in-progress <id>` | Success message; JSON status `1`; updatedAt changed | UC-04, FR-MARK-001 |
| VT-CMD-05 | Mark done | Add task, `mark-done <id>` | Success message; JSON status `2`; updatedAt changed | UC-05, FR-MARK-001 |
| VT-CMD-06 | List all | Seed tasks in mixed statuses, `list` | All tasks printed in insertion order with labeled block format | UC-06, FR-LIST-001 |
| VT-CMD-07 | List filtered | `list todo`, `list in-progress`, `list done` | Only matching tasks printed; unknown status errors | UC-06, FR-LIST-001 |
| VT-CMD-08 | Search match | Seed descriptions, `search "GROC"` | Case-insensitive substring matches in insertion order | UC-07, FR-SRCH-001 |
| VT-CMD-09 | Search no match | `search "zzz"` | Prints `No tasks found.`; exit `0`; no save | UC-07, FR-SRCH-001 |
| VT-CMD-10 | Clear done | Seed todo/in-progress/done tasks; `clear-done` | Done tasks removed; pluralized count; file saved with remaining tasks | UC-08, FR-CLR-001 |
| VT-CMD-11 | Clear done zero | No done tasks; `clear-done` | Prints `Removed 0 completed tasks`; save attempted; exit `0` | UC-08 |
| VT-CMD-12 | Clear done singular | Exactly one done task; `clear-done` | Prints `Removed 1 completed task` | UC-08 |
| VT-CMD-13 | Stats | Seed known statuses; `stats` | `Total:` plus `todo`, `in-progress`, `done` counts including zero values | UC-09, FR-STAT-001 |
| VT-CMD-14 | Help and no args | `help`, then no arguments | Identical usage text; includes all commands; exit `0` | UC-10, FR-HELP-001 |

### 7.3 Read-Only Behavior

| Test ID | Scenario | Steps / input | Expected result | Covers |
|---|---|---|---|---|
| VT-REL-03 | Read-only commands preserve file | Record content and mtime of `data/tasks.json`; run `list`, `search`, `stats`, `help`, no args | File contents and mtime unchanged; no temp file left | FR-STRG-002, NFR-SAFE-004, AC-GEN-05 |

### 7.4 Persistence and Task Store

| Test ID | Scenario | Steps / input | Expected result | Covers |
|---|---|---|---|---|
| VT-STOR-01 | Missing store | Temp dir without `data/tasks.json`; `list` | No error; no file required for read | UC-12, FR-STRG-001 |
| VT-STOR-02 | First write creates store | In temp dir `add "first"` | `data/tasks.json` created with pretty JSON array and parent directory | UC-01, NFR-REL-005 |
| VT-STOR-03 | Schema round-trip | Seed valid JSON with all fields; `list` then `update` | Fields load correctly; saved output preserves schema and status integer codes | UC-12, FR-STRG-001/002 |
| VT-STOR-04 | Extra object fields ignored | Add extra field to task object; `list` | Command succeeds; required fields used; save outputs expected required fields | `TaskStorage.fromJson` |
| VT-STOR-05 | Missing JSON file read path | Direct library inspection/call of `JsonUtils.read` on missing path | Throws `IOException` with missing-file message | Library contract |
| VT-REL-01 | Atomic write success | Run write command on normal temp directory | File replaced successfully; no residual temp file | AC-GEN-04, NFR-REL-001/006 |
| VT-REL-02 | Write failure cleanup | Make destination move fail or directory unwritable in temp environment | Error reported; original file not partially written; temp file cleaned when possible | AC-GEN-04, NFR-REL-001/006, NFR-SAFE-001 |

### 7.5 Validation and Error Handling

| Test ID | Scenario | Steps / input | Expected result | Covers |
|---|---|---|---|---|
| VT-ERR-01 | Unknown command | `nope` | Stderr `Error: Unknown command: nope` + usage; exit `1`; no save | UC-11, FR-ERR-001 |
| VT-ERR-02 | Missing argument | `add` | Stderr `Error: Missing argument` + usage; exit `1` | UC-11, FR-ERR-001 |
| VT-ERR-03 | Extra arguments | `list todo extra` | Stderr `Error: Too many arguments` + usage; exit `1` | UC-11, FR-ERR-001 |
| VT-ERR-04 | Non-numeric ID | `delete abc` | Stderr `Error: ID must be a number: abc`; exit `1` | UC-11, FR-ERR-001 |
| VT-ERR-05 | Nonexistent ID | `update 999 "x"` | Stderr `Error: Task not found with ID: 999`; exit `1`; file unchanged | UC-02/03/11 |
| VT-ERR-06 | Blank description | `add "   "` | Stderr `Error: Description cannot be blank`; exit `1`; no save | UC-11 |
| VT-ERR-07 | Blank search | `search "   "` | Stderr `Error: Search keyword cannot be blank`; exit `1` | UC-07/11 |
| VT-ERR-08 | Invalid status filter | `list blocked` | Stderr `Error: Unknown status: blocked (use todo, in-progress, done)`; exit `1` | UC-06/11 |
| VT-ERR-09 | Missing field | Fixture task missing `description` | Stderr `Error: Missing field: description`; exit `1` | UC-12, FR-STRG-003 |
| VT-ERR-10 | Non-array root | Fixture `{}` | Stderr `Error: File must contain a JSON array`; exit `1` | UC-12, FR-STRG-003 |
| VT-ERR-11 | Non-object element | Fixture `[1]` | Stderr `Error: Each task must be a JSON object`; exit `1` | UC-12, FR-STRG-003 |
| VT-ERR-12 | Non-positive ID | Fixture task `id: 0` | Stderr `Error: Task id must be positive: 0`; exit `1` | UC-12, FR-STRG-003 |
| VT-ERR-13 | Duplicate ID | Fixture two tasks with `id: 1` | Stderr `Error: Duplicate task ID: 1`; exit `1` | UC-12, FR-STRG-003 |
| VT-ERR-14 | Invalid status code | Fixture task `status: 9` | Stderr `Error: Unknown status code: 9`; exit `1` | UC-12, FR-STRG-003 |
| VT-ERR-15 | Malformed JSON | Fixture `[` or invalid token | Stderr `Error: ...` parser message; exit `1`; no stack trace | UC-12, FR-STRG-003 |
| VT-ERR-16 | Missing `data` directory | Fresh temp dir with write command | Directory created; command succeeds | NFR-REL-005 |

### 7.6 Security Testing

| Test ID | Scenario | Steps / input | Expected result | Covers |
|---|---|---|---|---|
| VT-SEC-01 | Terminal escape sanitization | Add task description containing `\u001b[31m` via JSON fixture or shell; run `list`/`search` | Printed description shows literal `\u001b` escape, not terminal escape execution | AC-SEC-01, NFR-SEC-001 |
| VT-SEC-02 | Error message sanitization | Run unknown command containing ESC/bidi control character | Error output escapes control/format chars; newline usage preserved | AC-SEC-01, NFR-SEC-001 |
| VT-SEC-03 | No secrets/network/shell in app | Inspect source and modules for credentials, sockets, `Runtime.exec`/`ProcessBuilder` | No such behavior or embedded secret values found | AC-SEC-02, NFR-SEC-002 |
| VT-SEC-04 | Duplicate JSON keys rejected | Fixture object with duplicate key | Parser rejects with duplicate-key syntax error; exit `1` | NFR-SEC-003 |
| VT-SEC-05 | JSON depth limit | Fixture nested beyond `256` containers | Parser throws maximum nesting depth error; no stack overflow | NFR-PERF-005, NFR-SEC-003 |
| VT-SEC-06 | Symlink/target replacement behavior | In temp dir, create symlink task file pointed at another temp file; run write command | Target path replaced via temp/move semantics without corrupting unrelated target (verify expected OS behavior in release environment) | NFR-SEC-005 |
| VT-SEC-07 | Non-finite/circular serializer safety | Review or invoke serializer with `Double.NaN` / cyclic map | `JsonSerializationException`; no infinite recursion | FR-JSON-002, NFR-SEC-004 |

### 7.7 Performance-Oriented Static Checks

| Test ID | Scenario | Steps / input | Expected result | Covers |
|---|---|---|---|---|
| VT-PERF-01 | Map-based lookup | Inspect `TaskManager`; add 100+ tasks in temp fixture and exercise lookup/update/delete | Operations by ID use map lookup; list/save traverse once | NFR-PERF-001/002, AC-GEN-03 |
| VT-PERF-02 | Serializer bypass validation | Inspect save path | `JsonSerializer` calls `JsonFormatter.formatGenerated`; generated JSON not reparsed solely for validation | NFR-PERF-003 |
| VT-PERF-03 | Stats total without copy | Inspect `TaskCli` stats branch | Total computed from count map, not `manager.all().size()` | NFR-PERF-004 |

## 8. Requirement-to-Test Coverage

| Requirement group | Test IDs |
|---|---|
| FR-ADD / FR-UPD / FR-DEL / FR-MARK | VT-CMD-01…05, VT-ERR-04/05/06 |
| FR-LIST / FR-SRCH / FR-STAT / FR-HELP | VT-CMD-06…09, VT-CMD-13/14 |
| FR-CLR | VT-CMD-10…12 |
| FR-STRG | VT-STOR-01…04, VT-REL-03, VT-ERR-09…15 |
| FR-ERR | VT-ERR-01…08 |
| FR-JSON | VT-SEC-04/05/07, static review |
| NFR performance | VT-PERF-01…03, VT-SEC-05 |
| NFR reliability/safety | VT-REL-01…03, VT-STOR-02/03, VT-ERR-16 |
| NFR security | VT-SEC-01…07 |
| NFR maintainability/portability | VT-BLD-01…05, static review |
| Use cases / acceptance criteria | UC-01…12 / AC-UC-XX-XX and AC-GEN/SEC/DOC |
| Automated regression suite | VT-AUTO-01; `tests/com/tests/TaskManagerTest`, `TaskStorageTest`, `JsonLibraryTest`, `CliIntegrationTest` |

## 9. Defect Classification and Reporting

| Severity | Definition | Example | Required action |
|---|---|---|---|
| Critical | Data loss, corruption, security bypass, or application unusable | Write destroys task file; terminal escape executes | Block release; fix and re-verify immediately |
| High | Core command fails or violates major acceptance criterion | `add` does not save; malformed JSON causes uncaught stack trace | Block release for affected scope; fix and regress |
| Medium | Incorrect behavior in edge/error path with workaround | Wrong pluralization; extra field mishandled | Fix before release or record approved waiver |
| Low | Cosmetic/documentation/readability issue | Typo in usage or doc link | Schedule fix; may release with note |
| Trivial | Minor stylistic issue | Naming typo in source | Optional cleanup |

Defect report fields:

- Defect ID, title, severity, status
- Environment (OS, Java version, command, working directory)
- Preconditions and input/fixture
- Steps to reproduce
- Expected vs actual result
- Evidence (stdout/stderr, exit code, task file diff)
- Related requirement/use case/test ID
- Fix commit/reference and verification result

## 10. Test Report Template

```text
Test Report ID:
Baseline / Change Request:
Tester / Date:
Environment (OS, Java, shell):
Build artifact verification:
Test cases executed: PASS / FAIL / BLOCKED / NOT RUN
Acceptance criteria coverage:
Defects opened:
Residual risks / waivers:
Exit criteria decision: PASS / CONDITIONAL / FAIL
```

## 11. Limitations and Future Automation

- Automated tests currently use the repository's dependency-free runner (`scripts/test.sh` → `com.tests.TestRunner`) rather than JUnit or another external framework.
- Adding a third-party test framework would require build-script integration and documentation updates.
- Automated coverage exercises task management, JSON parser/serializer/formatter/path/converter utilities, storage validation/round-trip, terminal sanitization, and CLI happy/error paths through the built jar.
- Some failure simulations (atomic move unsupported, OS permission failure, symlink replacement) are environment-dependent and should be verified on target release platforms.
- Performance checks are structural/static and small-scale checks; no formal benchmark SLA is defined.
