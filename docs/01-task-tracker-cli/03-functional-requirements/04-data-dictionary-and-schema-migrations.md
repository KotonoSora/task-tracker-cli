---
title: "Data Dictionary, Field Specification, Schema, and Migrations"
description: "Field dictionary, logical and physical JSON schema, constraints, migration policy, and compatibility rules."
date: "2026-12-29"
published: true
author: "Development Team"
tags: ["data-dictionary", "schema", "migrations", "json"]
document_id: "TTC-DATA-001"
version: "1.1"
status: "Baseline"
parent: "01-overview/01-master-srs.md"
---

# Data Dictionary, Field Specification, Schema, and Migrations

## 1. Purpose

This document provides the formal data dictionary and field specifications for task records, CLI inputs/outputs, persistence schema, and schema migration policy. The storage is a local JSON file, not a relational database; the database-schema section documents the logical/physical file schema and migration approach.

## 2. Data Dictionary & Field Specification

### 2.1 Task Entity (`Task` record)

| Field | Type | Required | Constraints / rules | Source / derivation | Example |
|---|---|---|---|---|---|
| `id` | `int` | Yes | Positive (`> 0`), unique within task store; assigned by `TaskManager` | Highest existing ID + 1 at process start; overflow guarded | `1` |
| `description` | `String` | Yes | Non-null; CLI create/update trims and rejects blank (`isBlank()`); loaded values converted via `JsonConverter.toString` | User CLI input or loaded JSON | `"Buy groceries"` |
| `status` | `TaskStatus` enum | Yes | One of `TODO`, `IN_PROGRESS`, `DONE`; loaded from JSON code | New tasks start `TODO`; changed by mark commands | `TODO` |
| `createdAt` | `String` | Yes | Timestamp `yyyy-MM-dd HH:mm:ss` for CLI-created tasks; preserved on updates | `LocalDateTime.now()` truncated to seconds at creation | `"2026-01-15 09:30:00"` |
| `updatedAt` | `String` | Yes | Timestamp `yyyy-MM-dd HH:mm:ss` for CLI-created tasks | Set at creation; refreshed by update/mark | `"2026-01-15 09:30:00"` |

Derived/in-memory values:

| Derived value | Type | Computation | Notes |
|---|---|---|---|
| `nextId` | `int` | max loaded task ID + 1, or `1` when empty | Becomes unavailable after `Integer.MAX_VALUE` to prevent overflow |
| task order | insertion order | `LinkedHashMap<Integer, Task>` iteration | Update does not reorder; delete removes; add appends |
| status counts | `Map<TaskStatus, Long>` | Count tasks per enum value; include zero entries | Used by `stats` |
| total count | `long` | Sum of status counts | Printed by `stats` |

### 2.2 TaskStatus Field Specification

| Enum constant | JSON `status` code | CLI name | Allowed transitions |
|---|---:|---|---|
| `TODO` | `0` | `todo` | Initial value for `add`; can be changed to `in-progress` or `done` |
| `IN_PROGRESS` | `1` | `in-progress` | Set by `mark-in-progress` from any status; can be changed to `done` or back via `mark-in-progress` |
| `DONE` | `2` | `done` | Set by `mark-done`; removed by `clear-done` or `delete` |

### 2.3 Persistence JSON Object Field Specification

| JSON field | JSON type | Required on load? | Validation / conversion | Serialized from | Notes |
|---|---|---|---|---|---|
| `id` | Number (integer-convertible via `JsonConverter.toInteger`) | Yes | Required; exact integer; `> 0`; unique across tasks | `Task.id` | Error if missing/non-convertible/non-positive/duplicate |
| `description` | String | Yes | Required; converted via `JsonConverter.toString` | `Task.description` | CLI-created descriptions non-blank; loaded values converted |
| `status` | Number (integer-convertible via `JsonConverter.toInteger`) | Yes | Required; must map to `0`, `1`, `2` | `Task.status.code()` | Unknown code error |
| `createdAt` | String | Yes | Required; converted via `JsonConverter.toString` | `Task.createdAt` | Not parsed/validated as date on load |
| `updatedAt` | String | Yes | Required; converted via `JsonConverter.toString` | `Task.updatedAt` | Not parsed/validated as date on load |

Additional/unknown JSON fields are ignored by the loader and are not preserved on subsequent save.

### 2.4 CLI Input Data Dictionary

| Input | Type / format | Required for | Validation | Error on failure |
|---|---|---|---|---|
| command | Case-sensitive string token | Every invocation | Must be one of `add`, `update`, `delete`, `mark-in-progress`, `mark-done`, `list`, `search`, `clear-done`, `stats`, `help` | `Unknown command: <sanitized>` + usage |
| description | String argument | `add`, `update` | Non-null, non-blank; trimmed before store | `Description cannot be blank`; missing arg error |
| id | Java `int` text | `update`, `delete`, `mark-in-progress`, `mark-done` | Parse with `Integer.parseInt`; must exist in store | `ID must be a number: <sanitized>`; `Task not found with ID: <id>` |
| status filter | Exact CLI name | `list` (optional) | `todo`, `in-progress`, or `done` | `Unknown status: <name> (use todo, in-progress, done)` |
| keyword | String argument | `search` | Non-null, non-blank after trim; case-insensitive substring | `Search keyword cannot be blank`; missing arg error |
| extra args | Any tokens beyond command max | All commands | Rejected when `args.length > maxArgs` | `Too many arguments` + usage |

### 2.5 CLI Output Data Dictionary

| Output field | Example | Formatting / rule |
|---|---|---|
| add success | `Task added successfully (ID: 1)` | Exact fixed text |
| update success | `Task updated successfully (ID: 1)` | Exact fixed text |
| delete success | `Task deleted successfully (ID: 1)` | Exact fixed text |
| mark in-progress success | `Task marked as in-progress (ID: 1)` | Exact fixed text |
| mark done success | `Task marked as done (ID: 1)` | Exact fixed text |
| clear-done success | `Removed 2 completed tasks` / `Removed 1 completed task` | Singular when count is `1`; plural otherwise (including `0`) |
| no search matches | `No tasks found.` | Exact fixed text |
| task block | Separator + labeled lines | `----------------------`, `ID:`, `Description:`, `Status:`, `Created At:`, `Updated At:`; text fields sanitized |
| stats | `Total: N`, `todo: a`, `in-progress: b`, `done: c` | Status rows always printed in enum order with zero values included |
| errors | `Error: ...` / `File error: ...` | Printed to stderr; sanitized; exit `1` |
| usage | `Usage:` + command lines | Printed for no args/help and appended to usage-related errors |

## 3. Database Schema & Migrations

### 3.1 Physical Storage Model

| Attribute | Value |
|---|---|
| Storage engine | Local filesystem JSON file (`data/tasks.json`) |
| Path resolution | Relative to process working directory |
| Character encoding | UTF-8 |
| Top-level structure | JSON array of task objects |
| Formatting | Pretty-printed JSON generated by `JsonSerializer` default options (4-space indent) |
| Write strategy | Entire array rewritten; temp file in destination directory; atomic move with fallback; temp cleanup |
| Read strategy | Entire file read into memory; missing file on startup returns empty list; strict JSON parser (`DuplicateKeyPolicy.REJECT`, max depth `256`) |
| Schema version marker | None in current `data/tasks.json` schema |
| Indexes / keys | No persisted index; in-memory `LinkedHashMap` keyed by `id`; unique `id` validated on load |
| Ordering | JSON array order is task insertion order; saved from map iteration order |
| Concurrency | No file locking; whole-file replacement; concurrent writers not coordinated (TBD-003) |

### 3.2 Logical Schema (Pseudo-JSON Schema)

```json
{
  "type": "array",
  "items": {
    "type": "object",
    "required": ["id", "description", "status", "createdAt", "updatedAt"],
    "properties": {
      "id": { "type": "integer", "minimum": 1 },
      "description": { "type": "string" },
      "status": { "type": "integer", "enum": [0, 1, 2] },
      "createdAt": { "type": "string" },
      "updatedAt": { "type": "string" }
    },
    "additionalProperties": true
  }
}
```

Notes:

- `additionalProperties` are accepted on read but ignored on write (not preserved).
- `id` uniqueness is an application-level constraint, not enforced inside JSON syntax.
- `createdAt`/`updatedAt` format validation is not enforced on external load; CLI-created values follow `yyyy-MM-dd HH:mm:ss`.

### 3.3 Database Example

```json
[
  {
    "id": 1,
    "description": "Buy groceries",
    "status": 0,
    "createdAt": "2026-01-15 09:30:00",
    "updatedAt": "2026-01-15 09:30:00"
  },
  {
    "id": 2,
    "description": "Cook dinner",
    "status": 1,
    "createdAt": "2026-01-15 09:31:00",
    "updatedAt": "2026-01-15 09:32:00"
  }
]
```

### 3.4 Schema Change and Migration Policy

The current baseline has no schema-version field and no migration scripts. All existing data is expected to match version `1.1` schema.

Future schema changes (adding/removing/renaming fields, changing status codes, or changing structural shape) require:

1. **Change request:** Approved CR under `06-requirements-engineering/02-change-request-management.md` covering data/schema impact.
2. **Compatibility analysis:** Determine whether existing `data/tasks.json` files load unchanged, require transformation, or must be rejected with a clear error.
3. **Migration specification:** Document mapping old fields/codes to new fields/codes, defaults, validation rules, and idempotency.
4. **Backup and rollback:** Back up the original task file before transformation and retain a documented restore path.
5. **Migration execution:** Apply transformation as a one-time controlled tool/script or versioned loader path; validate output before replacing task file atomically.
6. **Validation:** Reject malformed or partially migrated data; test with fixtures covering old schema, current schema, and invalid data.
7. **Documentation update:** Update data dictionary, storage spec, architecture, use cases/acceptance criteria, formal tests, and compatibility notes.
8. **Rollback plan:** Restore backup or previous version if post-migration validation fails.

Migration log (current baseline):

| Migration ID | From version | To version | Description | Applied |
|---|---|---|---|---|
| MIG-000 | — | 1.1 | Initial baseline schema; no transformation required | N/A (baseline) |

### 3.5 Data Requirements and Controls

- Data is local user data; no encryption-at-rest requirement is specified at baseline.
- File permissions are governed by OS/user context.
- Write integrity: atomic temp-file replacement where supported; cleanup on failure.
- Integrity validation: positive unique IDs, required fields, valid status codes, strict JSON parser with duplicate-key rejection and depth limit `256`.
- Output safety: task text and error messages sanitized against terminal control/format injection.
- Retention: tasks remain until deleted or all done tasks cleared; no automatic expiration.
- Volume: whole-file load/save designed for small personal task lists; no scale target beyond CLI-friendly datasets.
