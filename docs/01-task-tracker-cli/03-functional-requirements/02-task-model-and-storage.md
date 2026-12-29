---
title: "Task Model and Storage Specification"
description: "Task record model, status encoding, JSON persistence, ID allocation, validation, and failure handling."
date: "2026-12-29"
published: true
author: "Development Team"
tags: ["data-model", "storage", "json", "persistence"]
document_id: "TTC-FUNC-002"
version: "1.1"
status: "Baseline"
parent: "01-overview/01-master-srs.md"
---

# Task Model and Storage Specification

## 1. Purpose

This document specifies the task domain model, status representation, JSON persistence format, ID allocation, load/save behavior, validation rules, and failure handling.

## 2. Task Domain Model

`Task` is an immutable Java record with the following components:

| Field | Type | Constraints | Meaning |
|---|---|---|---|
| `id` | `int` | Positive, unique among loaded tasks | Task identifier |
| `description` | `String` | Non-blank when created/updated through CLI | Human-readable task text |
| `status` | `TaskStatus` | One of `TODO`, `IN_PROGRESS`, `DONE` | Current lifecycle status |
| `createdAt` | `String` | `yyyy-MM-dd HH:mm:ss` in CLI-created tasks | Creation timestamp |
| `updatedAt` | `String` | `yyyy-MM-dd HH:mm:ss` in CLI-created tasks | Last modification timestamp |

Update helpers:

- `withDescription(description, now)` keeps `id`, `status`, and `createdAt`; sets new description and `updatedAt`.
- `withStatus(status, now)` keeps `id`, `description`, and `createdAt`; sets new status and `updatedAt`.

## 3. Status Encoding

| Enum constant | CLI name | JSON code |
|---|---|---:|
| `TODO` | `todo` | `0` |
| `IN_PROGRESS` | `in-progress` | `1` |
| `DONE` | `done` | `2` |

- CLI names are exact and case-sensitive (`TaskStatus.fromCliName`).
- JSON codes are exact integers (`TaskStatus.fromCode`).
- Unknown CLI name error: `Unknown status: <name> (use todo, in-progress, done)`.
- Unknown JSON code error: `Unknown status code: <code>`.

## 4. Timestamp Rules

- Current time uses the system local time zone (`LocalDateTime.now()`), truncated to seconds.
- Displayed/stored format is `yyyy-MM-dd HH:mm:ss`.
- `add` sets both `createdAt` and `updatedAt` to the same timestamp.
- `update`, `mark-in-progress`, and `mark-done` update `updatedAt` while preserving `createdAt`.
- Loaded timestamp strings are not parsed or validated by `TaskStorage` beyond being present and convertible to a string.

## 5. ID Allocation

- On `TaskManager` construction, `nextId` is set to the highest existing task ID plus one, or `1` when no tasks exist.
- If the highest ID is `Integer.MAX_VALUE`, `nextId` becomes unavailable (`0`) so subsequent allocation fails with `Task ID limit reached`.
- Allocation rejects `nextId <= 0`.
- After allocating `Integer.MAX_VALUE`, the next allocation fails.
- Because each CLI invocation is a new process, deleting the highest-ID task and saving means a later invocation computes its next ID from the remaining highest ID; an ID can therefore be reused after the highest task is deleted and the next process starts.
- `TaskManager` rejects duplicate IDs during construction with `Duplicate task ID: <id>`.
- `TaskStorage` rejects loaded task IDs `<= 0` with `Task id must be positive: <id>`.

## 6. Storage Location and Encoding

- Path: `data/tasks.json` relative to process working directory.
- Encoding: UTF-8 for read and write.
- Missing file on load: treated as an empty list.
- Save creates missing parent directories.
- Save writes complete pretty-printed JSON through `JsonUtils.write`.
- `JsonUtils.write` writes to a temporary file in the destination directory, then moves it over the target using `ATOMIC_MOVE` and `REPLACE_EXISTING`; if atomic move is unsupported, it falls back to `REPLACE_EXISTING` without atomic move. The temporary file is deleted if it still exists after failure.

## 7. JSON File Schema

Top-level value must be a JSON array of task objects:

```json
[
  {
    "id": 1,
    "description": "Buy groceries",
    "status": 0,
    "createdAt": "2026-01-15 09:30:00",
    "updatedAt": "2026-01-15 09:30:00"
  }
]
```

Required fields per object:

| Field | Expected JSON type | Validation |
|---|---|---|
| `id` | Integer-convertible value (normally JSON number) | Required; must be positive; must be unique across tasks |
| `description` | String-convertible value | Required; CLI creation/update enforces non-blank |
| `status` | Integer-convertible value (normally JSON number) | Required; must map to `0`, `1`, or `2` |
| `createdAt` | String-convertible value | Required |
| `updatedAt` | String-convertible value | Required |

Additional JSON object fields are ignored by `TaskStorage.fromJson`.

## 8. Load Process

1. `TaskStorage.load()` checks if the file exists; if not, returns an empty list.
2. Reads file text using `JsonUtils.read`, which requires an existing regular file.
3. Parses with `JsonParser` using default duplicate-key rejection and maximum nesting depth `256`.
4. Requires the root value to be `JsonArray`; otherwise throws `File must contain a JSON array`.
5. Requires each element to be `JsonObject`; otherwise throws `Each task must be a JSON object`.
6. Validates required fields, positive ID, status code, and required string values.
7. `MainApp` constructs `TaskManager`, which rejects duplicate IDs.

## 9. Save Process

1. `MainApp` determines whether the command is a write command.
2. Calls `TaskStorage.save(manager.all())`.
3. `TaskStorage` converts each `Task` to a `LinkedHashMap` with fields in order: `id`, `description`, `status` (integer code), `createdAt`, `updatedAt`.
4. Wraps each map in `JsonObject`, collects into `JsonArray`.
5. Serializes with `JsonSerializer.serializer(array)` using default pretty formatting.
6. Writes the resulting UTF-8 JSON via `JsonUtils.write`.

## 10. Read-Only vs Write Commands

| Category | Commands | File effect |
|---|---|---|
| Read-only | `list`, `search`, `stats`, `help`, no arguments | No save; `data/tasks.json` unchanged |
| Write | `add`, `update`, `delete`, `mark-in-progress`, `mark-done`, `clear-done` | Saves complete task array after successful CLI action |

A command that throws due to validation or lookup failure does not reach the save step.

## 11. Failure Handling

- `IOException` during read/write: `File error: <message>` on standard error, exit `1`.
- JSON parser exceptions (`JsonSyntaxException`, `JsonUnexpectedEndException`, `JsonParserException` subclasses): `Error: <message>` on standard error, exit `1`.
- Serialization/format exceptions: `Error: <message>` on standard error, exit `1`.
- `IllegalArgumentException` / `IllegalStateException`: `Error: <message>` on standard error, exit `1`.
- Validation examples:
  - Top-level value not array: `File must contain a JSON array`
  - Element not object: `Each task must be a JSON object`
  - Missing field: `Missing field: <field>`
  - Non-positive ID: `Task id must be positive: <id>`
  - Duplicate ID: `Duplicate task ID: <id>`
  - Unknown status code: `Unknown status code: <code>`

## 12. Data Dictionary, Schema, and Migrations

Formal field definitions, logical/physical JSON schema, derived values, and schema migration policy/log are specified in `04-data-dictionary-and-schema-migrations.md`. This document remains the authoritative task-model and persistence behavior specification; the data dictionary expands the field-level and schema-change details.

## 13. JSON Library Notes

The `com.jsonutils` module provides:

- `JsonParser`: strict JSON parsing, duplicate key policy (`REJECT` by default, `KEEP_FIRST`, `KEEP_LAST`), max depth (default `256`), mapping JSON values to `JsonObject`, `JsonArray`, `String`, `BigDecimal`, `Boolean`, and `null`.
- `JsonSerializer`: supports `JsonObject`, `JsonArray`, `Map`, `Collection`, Java arrays, `String`, `Character`, `Number`, `Boolean`, and `null`; detects circular references; rejects non-finite `Double`/`Float` and non-string `Map` keys.
- `JsonFormatter`: pretty and compact formatting, Unicode escaping policies, configurable empty-container inline behavior; direct validation parses input, while internally generated JSON can use `formatGenerated` to skip redundant parse validation.
- `JsonPath`: path get/set/has/remove support for both parsed `JsonObject`/`JsonArray` and plain `Map`/`List`.
- `JsonUtils`: UTF-8 file read and atomic-style write helpers.
