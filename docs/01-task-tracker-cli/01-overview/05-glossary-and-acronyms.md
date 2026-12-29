---
title: "Glossary and Acronyms"
description: "Acronyms, domain terms, identifier patterns, role IDs, and JSON library references."
date: "2026-12-29"
published: true
author: "Development Team"
tags: ["glossary", "acronyms", "terminology"]
document_id: "TTC-GLOSS-001"
version: "1.1"
status: "Baseline"
parent: "01-overview/01-master-srs.md"
---

# Glossary and Acronyms

## 1. Purpose

This document defines acronyms, domain terms, requirement identifier patterns, and role identifiers used across the Task Tracker CLI specification set.

## 2. Acronyms

| Acronym / abbreviation | Expansion / meaning |
|---|---|
| AC | Acceptance Criterion |
| CLI | Command-Line Interface |
| CR | Change Request |
| CWD | Current Working Directory |
| FR | Functional Requirement |
| FTC | Formal Test Case (identifier prefix in `05-verification/03-formal-test-cases.md`) |
| IEEE | Institute of Electrical and Electronics Engineers |
| JSON | JavaScript Object Notation |
| JPMS | Java Platform Module System |
| NFR | Non-Functional Requirement |
| OS | Operating System |
| SRS | Software Requirements Specification |
| TBD | To Be Determined |
| TTC | Task Tracker CLI (document identifier prefix) |
| UC | Use Case |
| UTF-8 | Unicode Transformation Format, 8-bit |
| VT | Verification Test (identifier prefix in `05-verification/02-verification-and-testing.md`) |

## 3. Domain Terms

| Term | Definition |
|---|---|
| Add command | CLI operation creating a new task with a trimmed non-blank description and initial `todo` status. |
| Atomic move | Filesystem operation that replaces a target path with a fully written temporary file as a single visible step when supported by the platform. |
| Blank | A `null`, empty, or whitespace-only string as determined by `String.isBlank()`. |
| CLI name | External status text accepted/displayed by the CLI: `todo`, `in-progress`, `done`. |
| Description | Human-readable task text; trimmed and required to be non-blank when created or updated through the CLI. |
| JSON code | Integer status value stored in `data/tasks.json`: `0` = `todo`, `1` = `in-progress`, `2` = `done`. |
| Normal flow / happy path | Successful end-to-end execution path without validation errors or environmental failures. |
| Read-only command | Command that does not call `TaskStorage.save`: `list`, `search`, `stats`, `help`, and no-argument invocation. |
| Sanitization | Escaping ISO control and Unicode format characters to visible `\uXXXX` sequences before terminal output/errors. |
| Task | One tracked work item stored in the task file and represented by `Task(id, description, status, createdAt, updatedAt)`. |
| Task ID | Positive unique integer identifier assigned to a task. |
| Task Store | Local persistence file `data/tasks.json` relative to the process working directory. |
| Timestamp | Local date-time string formatted as `yyyy-MM-dd HH:mm:ss`, truncated to seconds. |
| Write command | Command that persists the full task array after success: `add`, `update`, `delete`, `mark-in-progress`, `mark-done`, `clear-done`. |

## 4. Requirement and Verification Identifier Patterns

| Pattern | Meaning | Example |
|---|---|---|
| `TTC-<DOMAIN>-<NNN>` | Document identifier prefix | `TTC-FUNC-001` |
| `FR-<AREA>-<NNN>` | Functional requirement | `FR-ADD-001` |
| `NFR-<AREA>-<NNN>` | Non-functional requirement | `NFR-SEC-001` |
| `UC-NN` | Use case | `UC-01` |
| `AC-UC-NN-NN` | Acceptance criterion for a use case | `AC-UC-01-02` |
| `AC-GEN-NN` / `AC-SEC-NN` / `AC-DOC-NN` | Global/security/documentation acceptance criterion | `AC-GEN-04` |
| `REQ-NN` | Elicited requirement register entry | `REQ-10` |
| `EL-NN` | Elicitation activity/record entry | `EL-05` |
| `VT-<AREA>-<NN>` | Verification test reference | `VT-SEC-01` |
| `FTC-<AREA>-<NN>` | Formal test case identifier | `FTC-CMD-01` |
| `CR-NNN` | Change request identifier | `CR-001` |
| `TBD-NNN` | Open item / to-be-determined register entry | `TBD-002` |

## 5. Role Identifiers

| Role ID | Role |
|---|---|
| R-USER | Local User / End User |
| R-MAINTAINER | Maintainer / Developer |
| R-TESTER | Tester / Verifier |
| R-DOCS | Documentation Owner / Writer |
| R-RELEASE | Release Operator |
| R-ADMIN | Repository Administrator |
| R-APP | Application Process (System) |

Full role definitions and permissions are in `04-non-functional-requirements/02-role-permission-matrix.md`.

## 6. Related Terms in JSON Library Documentation

For JSON library-specific terms such as `JsonObject`, `JsonArray`, `DuplicateKeyPolicy`, `JsonPath`, and `UnicodePolicy`, see `src/com.jsonutils/README.md` and `01-overview/01-master-srs.md` §1.6.
