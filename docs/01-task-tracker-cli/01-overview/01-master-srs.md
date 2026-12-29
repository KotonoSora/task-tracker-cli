---
title: "Master Software Requirements Specification (SRS)"
description: "Baseline SRS for the Task Tracker CLI feature covering scope, interfaces, features, and quality requirements."
date: "2026-12-29"
published: true
author: "Development Team"
tags: ["srs", "ieee-830", "requirements", "overview", "task-tracker-cli"]
document_id: "TTC-SRS-001"
version: "1.1"
status: "Baseline"
standard: "IEEE Std 830-1998"
methodology: "Enterprise Waterfall"
feature: "Task Tracker CLI"
---

# Master Software Requirements Specification (SRS)

## 1. Introduction

### 1.1 Purpose

This document defines the baseline software requirements for the Task Tracker CLI feature. It is the top-level SRS for the feature and delegates detailed command, storage, architecture, quality, and verification specifications to the modular documents listed in `01-overview/03-modular-document-index.md`.

The document is intended for developers, reviewers, testers, and maintainers of the repository.

### 1.2 Document Conventions

- Requirement identifiers use the form `FR-<AREA>-<NNN>` for functional requirements and `NFR-<AREA>-<NNN>` for non-functional requirements.
- The words **shall** and **must** indicate mandatory requirements; **should** indicates a recommended requirement.
- Commands and paths are shown in backticks. Command transcripts use fenced `bash` blocks.
- JSON examples use fenced `json` blocks.
- **Task** means one tracked item stored in `data/tasks.json`.
- **Read-only command** means a command that does not call `TaskStorage.save`.
- **Write command** means a command that persists changes through `TaskStorage.save` after a successful action.

### 1.3 Intended Audience and Reading Suggestions

- New contributors should read this document, then `02-architecture/01-architecture-stack.md`, then `03-functional-requirements/01-cli-command-specification.md`.
- Testers should read `03-functional-requirements/01-cli-command-specification.md`, `03-functional-requirements/02-task-model-and-storage.md`, and `05-verification/01-verification-and-traceability.md`.
- Reviewers and maintainers should also read `04-non-functional-requirements/01-quality-attributes.md` and `01-overview/02-ieee-830-compliance-map.md`.

### 1.4 Product Scope

The Task Tracker CLI is a standalone Java command-line application that lets a local user create, update, delete, mark, list, search, summarize, and clear tasks. Tasks are persisted in a JSON file named `data/tasks.json` relative to the process working directory.

The feature includes:

- A modular Java 25+ application packaged into `dist/task-cli.jar`.
- A zero-dependency JSON library module (`com.jsonutils`) for parsing, serializing, formatting, converting, and path access.
- A command-line interface for task lifecycle operations, listing, searching, status statistics, clearing completed tasks, and help.
- Local JSON persistence with validation and atomic file replacement.

The feature does not include multi-user access control, remote storage, networking, a graphical interface, task priorities, due dates, or external database support.

### 1.5 References

- Repository overview: `README.md`
- Feature documentation rules and index: `docs/01-task-tracker-cli/README.md`
- Modular document index: `docs/01-task-tracker-cli/01-overview/03-modular-document-index.md`
- Document control and sign-off: `docs/01-task-tracker-cli/01-overview/04-document-control-and-signoff.md`
- Glossary and acronyms: `docs/01-task-tracker-cli/01-overview/05-glossary-and-acronyms.md`
- System overview diagrams and event flow: `docs/01-task-tracker-cli/02-architecture/02-system-overview-diagrams-and-flow.md`
- Requirement gathering and elicitation: `docs/01-task-tracker-cli/06-requirements-engineering/01-requirement-gathering-and-elicitation.md`
- Use cases and acceptance criteria: `docs/01-task-tracker-cli/03-functional-requirements/03-use-cases-and-acceptance-criteria.md`
- Data dictionary and schema/migrations: `docs/01-task-tracker-cli/03-functional-requirements/04-data-dictionary-and-schema-migrations.md`
- Role-permission matrix: `docs/01-task-tracker-cli/04-non-functional-requirements/02-role-permission-matrix.md`
- Verification and testing: `docs/01-task-tracker-cli/05-verification/02-verification-and-testing.md`
- Formal test cases: `docs/01-task-tracker-cli/05-verification/03-formal-test-cases.md`
- Change request (CR) governance: `docs/01-task-tracker-cli/06-requirements-engineering/02-change-request-management.md`
- JSON library reference: `src/com.jsonutils/README.md`
- IEEE Std 830-1998, Recommended Practice for Software Requirements Specifications

### 1.6 Definitions, Acronyms, and Abbreviations

| Term | Definition |
|---|---|
| CLI | Command-line interface |
| JSON | JavaScript Object Notation |
| JPMS | Java Platform Module System |
| SRS | Software Requirements Specification |
| Task ID | Positive integer identifier assigned to a task |
| TODO / todo | Initial task status, stored as code `0` |
| IN_PROGRESS / in-progress | Active task status, stored as code `1` |
| DONE / done | Completed task status, stored as code `2` |
| Read-only command | Command that does not save the task file |
| Write command | Command that saves the task file after success |

## 2. Overall Description

### 2.1 Product Perspective

The application is a greenfield, self-contained CLI tool following the Roadmap.sh Task Tracker CLI project. It is built as four Java modules (`com.app`, `com.cli`, `com.tasktracker`, and `com.jsonutils`) and uses no third-party libraries or build tool. The repository includes Bash scripts for building and running the jar.

### 2.2 Product Functions

The system shall provide the following high-level functions:

- Add a new task with a non-blank description and initial status `todo`.
- Update an existing task description by ID.
- Delete an existing task by ID.
- Mark an existing task as `in-progress` or `done`.
- List all tasks or tasks filtered by status.
- Search tasks by case-insensitive description substring.
- Remove all completed tasks.
- Report total task count and counts by status.
- Display command usage through `help` or when invoked without arguments.
- Persist tasks in `data/tasks.json` for write commands and leave the file unchanged for read-only commands.
- Report errors to standard error with a non-zero exit code.

### 2.3 User Classes and Characteristics

| User class | Description | Expected knowledge |
|---|---|---|
| Local CLI user | Creates and manages personal tasks from a shell | Basic command-line usage |
| Developer / maintainer | Builds, changes, and verifies the Java application | Java, JPMS, Bash, JSON |
| Reviewer / tester | Reviews requirements and validates behavior | CLI testing, JSON, specification reading |

Operational roles, permission boundaries, and segregation rules are defined in `04-non-functional-requirements/02-role-permission-matrix.md`. The CLI itself has no authentication or role enforcement.

### 2.4 Operating Environment

- Java 25 or later.
- Bash on Linux, macOS, or Git Bash on Windows for the provided scripts.
- Local filesystem access to the working directory and `data/tasks.json`.
- No network access is required.

### 2.5 Design and Implementation Constraints

- The application shall use Java modules declared with `module-info.java`.
- The JSON implementation shall be the repository-local `com.jsonutils` module with no external dependencies.
- The build shall use `scripts/build.sh` and `javac --module-source-path src`, producing `dist/task-cli.jar`.
- The entry point shall be `com.app.MainApp`.
- Task data shall be stored in `data/tasks.json` relative to the current working directory.
- Timestamps shall use the format `yyyy-MM-dd HH:mm:ss` truncated to seconds.
- The source tree has no Maven/Gradle build and no external test framework; automated tests use the dependency-free harness under `tests/com/tests/` invoked by `bash ./scripts/test.sh`.

### 2.6 User Documentation

User-facing usage, build, run, storage, and alias instructions are maintained in the repository root `README.md`. This SRS set is the formal specification for the feature.

### 2.7 Assumptions and Dependencies

- The user has a Java 25+ runtime and `javac`/`jar` available when building.
- The working directory is writable when a write command runs.
- `scripts/run.sh` is executed from the repository root or locates the repository root through its own script path so that `data/tasks.json` resolves consistently.
- If `data/tasks.json` does not exist at startup, the application treats the task list as empty.
- The local filesystem preserves file contents sufficiently for JSON persistence; the implementation uses atomic replacement where supported.

## 3. External Interface Requirements

### 3.1 User Interfaces

The user interface is a text command line. The supported command forms are:

```text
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

Invoking with no arguments prints the same usage text as `help`. Task output uses a separator line followed by labeled fields for ID, Description, Status, Created At, and Updated At.

### 3.2 Hardware Interfaces

No specialized hardware interfaces are required. The application uses standard terminal input/output and local filesystem storage.

### 3.3 Software Interfaces

- Java runtime standard library, including `java.nio.file`, `java.time`, and collections APIs.
- `com.jsonutils` for JSON reading, parsing, serialization, formatting, path access, and conversion.
- Local file `data/tasks.json` as the persistence boundary.
- Bash scripts `scripts/build.sh` and `scripts/run.sh` as the build and launch helpers.

### 3.4 Communications Interfaces

The feature performs no network communication and exposes no network services.

## 4. System Features

Detailed behavior is specified in `03-functional-requirements/01-cli-command-specification.md` and `03-functional-requirements/02-task-model-and-storage.md`.

### 4.1 Task Creation and Maintenance

- **FR-ADD-001:** The CLI shall add a task with a trimmed non-blank description, status `todo`, current `createdAt`, current `updatedAt`, and a positive ID.
- **FR-UPD-001:** The CLI shall update an existing task description by ID while preserving ID, status, and `createdAt`, updating `updatedAt`.
- **FR-DEL-001:** The CLI shall delete an existing task by ID and report success.
- **FR-MARK-001:** The CLI shall mark an existing task as `in-progress` or `done` and update `updatedAt`.

### 4.2 Task Query and Reporting

- **FR-LIST-001:** The CLI shall list all tasks or only tasks matching an exact CLI status name.
- **FR-SRCH-001:** The CLI shall search tasks by case-insensitive description substring and report when no matches exist.
- **FR-STAT-001:** The CLI shall report total task count and counts for each status.
- **FR-HELP-001:** The CLI shall print usage for `help` and for invocation without arguments.

### 4.3 Task Cleanup

- **FR-CLR-001:** The CLI shall remove all tasks with status `done`, report the removed count with correct singular/plural wording, and persist the result.

### 4.4 Persistence and Validation

- **FR-STRG-001:** The system shall load tasks from `data/tasks.json` when present and treat a missing file as an empty task list.
- **FR-STRG-002:** The system shall persist only write commands; read-only commands shall not rewrite the file.
- **FR-STRG-003:** The system shall reject malformed task files, missing required fields, invalid status codes, non-positive IDs, and duplicate IDs with an error on standard error and exit code `1`.
- **FR-ERR-001:** The system shall reject missing arguments, extra arguments, unknown commands, non-numeric IDs, unknown statuses, blank descriptions, blank search keywords, and nonexistent task IDs with an error on standard error and exit code `1`.

### 4.5 JSON Support

- **FR-JSON-001:** The system shall provide a local JSON parser, serializer, formatter, converter, and JSON path utility without external dependencies.
- **FR-JSON-002:** JSON serialization shall detect circular references and reject non-finite numeric values and non-string object keys.

## 5. Other Nonfunctional Requirements

Detailed quality requirements are specified in `04-non-functional-requirements/01-quality-attributes.md`.

### 5.1 Performance Requirements

- **NFR-PERF-001:** Task lookup, update, mark, and delete by ID shall run in expected constant time through the in-memory ID map while preserving insertion order.
- **NFR-PERF-002:** The serializer shall skip redundant parse validation when formatting JSON it generated itself.

### 5.2 Safety Requirements

- **NFR-SAFE-001:** File writes shall use a temporary file in the destination directory followed by atomic replacement when supported, with cleanup on failure.
- **NFR-SAFE-002:** Loaded task IDs shall be validated as positive and unique before mutation.

### 5.3 Security Requirements

- **NFR-SEC-001:** Task text and error messages printed to the terminal shall escape ISO control and Unicode format characters to prevent terminal escape/format injection.
- **NFR-SEC-002:** The application shall not execute shell commands, perform network access, or require embedded credentials.
- **NFR-SEC-003:** JSON parsing shall enforce a maximum nesting depth to reduce stack-exhaustion risk from malicious input.

### 5.4 Software Quality Attributes

- **NFR-MAINT-001:** The code shall be organized into explicit Java modules with package-level boundaries for app, CLI, task tracking, and JSON handling.
- **NFR-MAINT-002:** Domain rules shall remain independent of JSON and file I/O.
- **NFR-MAINT-003:** Documentation shall be modular and follow the numbered-folder convention.
- **NFR-MAINT-004:** Verification shall include an automated, dependency-free regression suite executable via `bash ./scripts/test.sh`.
- **NFR-PORT-001:** The application shall run on Java 25+ environments on Linux, macOS, and Windows with Bash-compatible launch scripts.
- **NFR-USE-001:** Error messages and command output shall be deterministic and readable.

### 5.5 Business Rules

- Status names exposed on the CLI are case-sensitive: `todo`, `in-progress`, and `done`.
- Status codes in JSON are `0`, `1`, and `2` for `todo`, `in-progress`, and `done` respectively.
- Task IDs are positive integers assigned from the highest existing ID plus one at process start, with an overflow guard.
- A successful write command saves the full current task collection.
- Extra command arguments are rejected.

## 6. Other Requirements

- The build output shall be `dist/task-cli.jar` with main class `com.app.MainApp`.
- The repository shall retain the modular document set described by `01-overview/03-modular-document-index.md`.
- Ambiguous or unresolved requirements are tracked through the TBD section of the verification and traceability document.
