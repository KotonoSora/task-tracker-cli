---
title: "Requirement Gathering and Elicitation"
description: "Requirement sources, elicitation record, requirement register, conflict analysis, assumptions, and validation."
date: "2026-12-29"
published: true
author: "Development Team"
tags: ["requirements", "elicitation", "analysis", "traceability"]
document_id: "TTC-REQ-001"
version: "1.1"
status: "Baseline"
parent: "01-overview/01-master-srs.md"
---

# Requirement Gathering and Elicitation

## 1. Purpose

This document records how requirements for the Task Tracker CLI were gathered, elicited, analyzed, prioritized, and validated from repository evidence and the referenced project brief. It provides traceability from requirement sources to the Master SRS and detailed specifications.

## 2. Scope and Approach

The repository contains a small standalone CLI feature with no external stakeholder interview transcript. Requirement gathering was therefore evidence-based:

- Analyze the repository `README.md`, scripts, source modules, module descriptors, and `src/com.jsonutils/README.md`.
- Analyze the referenced Roadmap.sh Task Tracker CLI project brief.
- Inspect current CLI behavior and persistence format directly from source code.
- Elicit implicit quality and security requirements through code/security review and gap analysis.
- Validate derived requirements against implementation and documented user workflows.

## 3. Stakeholders and Sources

| Stakeholder / Source | Role in elicitation | Primary inputs |
|---|---|---|
| Local CLI User | End user of task management features | `README.md` usage examples, Roadmap.sh task-tracker workflow |
| Maintainer / Developer | Implements and maintains feature | `src/`, `scripts/`, module descriptors, build behavior |
| Tester / Reviewer | Verifies behavior and quality | Use cases, acceptance criteria, verification documents |
| Documentation Owner | Maintains SRS and change records | Repository docs rules, modular document structure |
| Repository Administrator | Owns baseline and change approval | Repository governance and release expectations |
| External reference | Functional inspiration and command scope | Roadmap.sh Task Tracker CLI project |
| Source code and scripts | Ground truth for implemented behavior | `MainApp`, `TaskCli`, `TaskManager`, `TaskStorage`, `com.jsonutils`, `build.sh`, `run.sh` |

## 4. Elicitation Record

| Elicitation ID | Source / artifact | Technique | Findings / captured requirements |
|---|---|---|---|
| EL-01 | Root `README.md` | Document analysis | Identified core commands: add, update, delete, mark-in-progress, mark-done, list with optional status; storage in `data/tasks.json`; Java 25+, modules, custom JSON library; build/run scripts; alias setup. |
| EL-02 | Roadmap.sh Task Tracker CLI reference | Project brief interpretation | Confirmed basic task lifecycle and status workflow (`todo`, `in-progress`, `done`) and CLI-first interaction model. |
| EL-03 | `src/com.app/MainApp.java` | Code inspection | Confirmed entry menu: load store, run single CLI command, save only for write commands, map `IOException`/JSON/validation exceptions to stderr and exit `1`, relative `data/tasks.json` path. |
| EL-04 | `src/com.cli/cli/TaskCli.java` | Code inspection / command walkthrough | Elicited exact command set and outputs including enhanced commands `search`, `clear-done`, `stats`, `help`; exact argument counts; error strings; read-only behavior. |
| EL-05 | `src/com.tasktracker/services/TaskManager.java` | Code inspection | Elicited task rules: trimmed non-blank descriptions, `todo` initial status, timestamp format `yyyy-MM-dd HH:mm:ss`, monotonic next-ID calculation, duplicate ID rejection, insertion-order preservation, status counts, case-insensitive search, clear done. |
| EL-06 | `src/com.cli/storage/TaskStorage.java` | Code inspection / fixture analysis | Elicited JSON array schema, required fields, positive ID validation, integer status codes, conversion behavior, whole-file save, error messages. |
| EL-07 | `src/com.jsonutils/` and its README | Document/code analysis | Elicited JSON library capabilities: strict parser, duplicate key policy, depth limit, serializer safe types/circular detection, formatter options, JsonPath support, file I/O. |
| EL-08 | `scripts/` | Script analysis | Elicited build/run contract: build deletes `out/`/`dist/`, compiles module-source-path, packages `dist/task-cli.jar` with main class `com.app.MainApp`; `run.sh` requires existing jar and runs from repo root. |
| EL-09 | Security review / code analysis | Threat-oriented elicitation | Elicited terminal output sanitization, atomic temp-file replacement, duplicate/non-positive ID validation, parser depth/duplicate key rejection, absence of secrets/network/shell calls. |
| EL-10 | Current documentation gap analysis | Gap review | Identified need for formal modular SRS, IEEE 830 compliance map, architecture stack, index, use cases/acceptance criteria, role-permission matrix, verification/testing specification, requirement gathering/elicitation record, and change-request process. |

## 5. Elicited Requirement Register

Priority values: **Must** = baseline scope, **Should** = quality/robustness requirement.

| ID | Requirement summary | Priority | Source evidence | Specified in |
|---|---|---|---|---|
| REQ-01 | Create task with description and initial `todo` status | Must | EL-01, EL-02, EL-04, EL-05 | FR-ADD-001, UC-01 |
| REQ-02 | Update task description by ID | Must | EL-01, EL-04, EL-05 | FR-UPD-001, UC-02 |
| REQ-03 | Delete task by ID | Must | EL-01, EL-04, EL-05 | FR-DEL-001, UC-03 |
| REQ-04 | Mark task `in-progress` or `done` | Must | EL-01, EL-04, EL-05 | FR-MARK-001, UC-04/05 |
| REQ-05 | List all tasks or filter by status | Must | EL-01, EL-04, EL-05 | FR-LIST-001, UC-06 |
| REQ-06 | Search descriptions case-insensitively | Should | EL-04, EL-05 | FR-SRCH-001, UC-07 |
| REQ-07 | Remove completed tasks in bulk | Should | EL-04, EL-05 | FR-CLR-001, UC-08 |
| REQ-08 | Report status statistics | Should | EL-04, EL-05 | FR-STAT-001, UC-09 |
| REQ-09 | Show help/usage when requested or no args | Must | EL-01, EL-04 | FR-HELP-001, UC-10 |
| REQ-10 | Persist tasks in `data/tasks.json` relative to CWD | Must | EL-01, EL-03, EL-06 | FR-STRG-001/002, UC-12 |
| REQ-11 | Load missing store as empty; create on first write | Must | EL-03, EL-06 | FR-STRG-001, UC-12 |
| REQ-12 | Validate JSON schema, required fields, positive unique IDs, status codes | Must | EL-06, EL-09 | FR-STRG-003, UC-12 |
| REQ-13 | Reject invalid arguments and unknown commands consistently | Must | EL-04, EL-09 | FR-ERR-001, UC-11 |
| REQ-14 | Provide local JSON library with parser/serializer/formatter/converter/path/file I/O | Must | EL-01, EL-07 | FR-JSON-001/002 |
| REQ-15 | Safe JSON handling: duplicate keys, depth limit, circular refs, non-finite numbers, non-string map keys | Should | EL-07, EL-09 | FR-JSON-002, NFR-SEC-003/004 |
| REQ-16 | Constant-time ID lookup/update/delete with insertion order | Should | EL-05, EL-09 | NFR-PERF-001 |
| REQ-17 | Minimal redundant processing for stats and serializer validation | Should | EL-05, EL-07 | NFR-PERF-003/004 |
| REQ-18 | Atomic/loss-reducing task file write with temp cleanup | Should | EL-06, EL-09 | NFR-REL-001/006, NFR-SAFE-001 |
| REQ-19 | Read-only commands do not rewrite task file | Must | EL-03, EL-04 | FR-STRG-002, NFR-SAFE-004 |
| REQ-20 | Sanitize terminal output/errors against control/format injection | Should | EL-04, EL-09 | NFR-SEC-001, UC-11 |
| REQ-21 | No secrets, network, or shell execution in app | Must | EL-03, EL-09, module graph | NFR-SEC-002 |
| REQ-22 | Build/run via Bash scripts with Java 25+ and no external dependencies | Must | EL-01, EL-07, EL-08 | NFR-PORT-001/003, AC-GEN-01 |
| REQ-23 | Modular maintainable architecture and complete documentation | Must | EL-03, EL-07, EL-10 | NFR-MAINT-001/003/004, AC-DOC-01 |
| REQ-24 | Define role permissions and change-control process | Should | EL-09, EL-10 | Role-Permission Matrix, Change Request (CR) Governance |

## 6. Elicitation Questions and Resolved Answers

| Question | Resolution | Evidence / decision |
|---|---|---|
| What status values exist and how are they stored? | CLI uses `todo`, `in-progress`, `done`; JSON stores `0`, `1`, `2`. | `TaskStatus` enum; documented in model spec. |
| Which commands modify the task file? | Only `add`, `update`, `delete`, `mark-in-progress`, `mark-done`, `clear-done`; read-only commands list/search/stats/help/no-args. | `MainApp.isWriteCommand`; CLI spec. |
| What happens when the task file is missing? | Loaded as empty; file created on first successful write. | `TaskStorage.load` and `JsonUtils.write`. |
| How are task IDs assigned? | Highest existing ID + 1 at process start; overflow guard; duplicate IDs rejected. | `TaskManager` constructor/allocateId. |
| Is search case-sensitive or regex-based? | Case-insensitive plain substring with trimmed keyword; blank rejected. | `TaskManager.search`. |
| Should task text be printed raw? | No; control and Unicode format characters are escaped as `\uXXXX`. | `TerminalText`; security review. |
| Should writes overwrite directly? | No; temp file in destination directory then atomic move where supported, fallback replace, temp cleanup. | `JsonUtils.write`. |
| Should malformed task JSON be partially loaded? | No; fail fast before mutation/save with `Error:` on stderr and exit `1`. | `TaskStorage`, `MainApp`. |
| Does the CLI need authentication/authorization? | No in-app auth; it is local single-user. Role matrix is operational governance; OS/repository permissions enforce. | Architecture scope; Role-Permission Matrix. |
| Is there an automated test framework? | No; manual/static verification documented with future TBD to add automation. | Repository scripts/build; Verification & Testing. |

## 7. Requirement Analysis and Conflict Resolution

| Topic | Conflict / ambiguity | Decision | Traceability |
|---|---|---|---|
| Scope | Basic Roadmap task tracker vs. additional useful commands | Include search, clear-done, stats, help while preserving core command outputs. | FR-SRCH/CLR/STAT/HELP |
| Persistence performance | Whole-file load/save vs. byte-level updates | Accept whole-file persistence for simplicity; optimize in-memory ID operations and avoid redundant serializer validation. | NFR-PERF-001/003 |
| ID uniqueness | Reuse after delete vs. monotonic IDs across runs | Document exact behavior: next ID derived from highest existing ID in file at process start; duplicate IDs rejected. Reuse across separate invocations remains an open decision (TBD-002). | Task model spec, UC-01, TBD-002 |
| Terminal safety | Preserve raw Unicode/control vs. terminal safety | Preserve normal printable Unicode; escape ISO control and Unicode format chars when printing. | NFR-SEC-001 |
| File integrity | Direct write vs. atomic replace | Use temp file + atomic move where supported with safe fallback and cleanup. | NFR-REL-001, NFR-SAFE-001 |
| Authentication | Roadmap scope vs. enterprise governance | No in-app users/auth; document logical roles and permission matrix as operational controls, clearly state not code-enforced. | Role-Permission Matrix §2 |
| Testing | No test framework in repo vs. verification need | Document manual/static verification and test cases; record automated testing as TBD. | Verification & Testing §3/11, TBD-001 |

## 8. Assumptions and Constraints

- Local single-user CLI; no concurrent writer synchronization is implemented (TBD-003).
- Working directory determines task file location; OS permissions govern actual access.
- Java 25+ and Bash are assumed available for build/run; Git Bash is accepted on Windows.
- Repository uses custom zero-dependency JSON module; no external artifact management.
- Timestamps use system local time zone with seconds precision.
- No priority, due date, tags, or task attachments are in scope unless introduced through change control.

## 9. Open Items and Validation

Open items are tracked in `05-verification/01-verification-and-traceability.md` §5:

- TBD-001: Automated test framework adoption.
- TBD-002: ID reuse semantics across invocations after deleting highest ID.
- TBD-003: Concurrent writer/file-locking behavior.
- TBD-004: Validation rules for externally edited timestamps.

Validation of gathered requirements is performed by:

1. Checking every `REQ-*` entry maps to at least one `FR-*`/`NFR-*` identifier or specification section.
2. Confirming use cases and acceptance criteria cover all functional gathered requirements.
3. Reviewing implementation and documentation together for contradictions.
4. Routing changes through `06-requirements-engineering/02-change-request-management.md`.
