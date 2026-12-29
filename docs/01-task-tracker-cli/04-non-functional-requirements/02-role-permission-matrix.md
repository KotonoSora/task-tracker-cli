---
title: "Role-Permission Matrix"
description: "Operational roles, CLI/filesystem/repository/release permissions, runtime boundaries, and segregation rules."
date: "2026-12-29"
published: true
author: "Development Team"
tags: ["roles", "permissions", "security", "governance"]
document_id: "TTC-NFR-002"
version: "1.1"
status: "Baseline"
parent: "01-overview/01-master-srs.md"
---

# Role-Permission Matrix

## 1. Purpose

This document defines the documentation, repository, and runtime roles relevant to the Task Tracker CLI feature and maps their permitted actions. It supports least-privilege operation, change control, and verification responsibilities.

## 2. Enforcement Boundary

The Task Tracker CLI is a local single-user application. It does **not** implement user accounts, login, sessions, or authorization checks. Therefore:

- Runtime role separation in this document is an operational/governance model, not an application-enforced access control mechanism.
- Actual enforcement relies on OS filesystem permissions, repository access controls, code review, and release process controls.
- All local users who can invoke the CLI or edit `data/tasks.json` effectively have full task-store access under their OS account.
- Where a row says Conditional, the condition is stated in the table notes.

## 3. Role Definitions

| Role ID | Role | Responsibilities |
|---|---|---|
| R-USER | Local User / End User | Run CLI commands to manage personal tasks in a working directory |
| R-MAINTAINER | Maintainer / Developer | Modify source, build scripts, and tests; review code; maintain architecture |
| R-TESTER | Tester / Verifier | Execute verification/testing scenarios against disposable workspaces and record evidence |
| R-DOCS | Documentation Owner / Writer | Maintain SRS, architecture, use cases, permissions, verification, and change records |
| R-RELEASE | Release Operator | Build and publish approved jar artifacts after verification |
| R-ADMIN | Repository Administrator | Manage access, branches, protected settings, and baseline approvals |
| R-APP | Application Process (System) | Load/save task storage and print sanitized CLI output at runtime |

## 4. Permission Legend

| Code | Meaning |
|---|---|
| Allow | Permitted within role scope |
| Conditional | Permitted only under stated condition/control |
| Deny | Not permitted |
| N/A | Action not applicable to role |

## 5. CLI Command Permission Matrix

| Command / Action | R-USER | R-MAINTAINER | R-TESTER | R-DOCS | R-RELEASE | R-ADMIN |
|---|---|---|---|---|---|---|
| `help` / no arguments | Allow | Allow | Allow | Allow | Allow | Allow |
| `list` | Allow | Allow | Allow | Allow | Allow | Allow |
| `search` | Allow | Allow | Allow | Allow | Allow | Allow |
| `stats` | Allow | Allow | Allow | Allow | Allow | Allow |
| `add` | Allow | Allow | Conditional: disposable/test workspace only | Deny | Deny | Deny |
| `update` | Allow | Allow | Conditional: disposable/test workspace only | Deny | Deny | Deny |
| `delete` | Allow | Allow | Conditional: disposable/test workspace only | Deny | Deny | Deny |
| `mark-in-progress` | Allow | Allow | Conditional: disposable/test workspace only | Deny | Deny | Deny |
| `mark-done` | Allow | Allow | Conditional: disposable/test workspace only | Deny | Deny | Deny |
| `clear-done` | Allow | Allow | Conditional: disposable/test workspace only | Deny | Deny | Deny |

Notes:

- R-USER permissions are bounded by the OS account's rights to the working directory and task file.
- R-TESTER must isolate test runs from production/personal task data by using a temporary working directory or copied task file.
- R-DOCS may read CLI output in examples but must not mutate task data to produce documentation.

## 6. Task Store and Filesystem Permission Matrix

| Resource / Action | R-USER | R-MAINTAINER | R-TESTER | R-DOCS | R-RELEASE | R-APP |
|---|---|---|---|---|---|---|
| Read `data/tasks.json` via CLI | Allow | Allow | Conditional: test copy | Deny | Deny | Allow |
| Read `data/tasks.json` directly | Conditional: own workspace | Conditional: debugging with owner approval | Conditional: test copy | Deny | Deny | Allow |
| Create/update `data/tasks.json` via CLI write command | Allow | Allow | Conditional: test copy | Deny | Deny | Allow |
| Directly edit `data/tasks.json` bypassing CLI | Conditional: emergency repair with backup | Conditional: debugging with owner approval | Conditional: crafted test fixture | Deny | Deny | Deny |
| Delete `data/tasks.json` | Conditional: explicit user intent/backup | Conditional: test workspace only | Conditional: test workspace only | Deny | Deny | Deny |
| Backup/restore task file | Conditional: own workspace | Allow: test/reproduction | Allow: test fixture | Deny | Deny | Deny |
| Create temp files in task directory during save | N/A | N/A | N/A | N/A | N/A | Allow |
| Print task/error text to terminal | Allow: normal terminal access | Allow | Allow | Allow: read docs output | Allow | Allow: sanitized only |

## 7. Repository, Build, and Release Permission Matrix

| Action | R-USER | R-MAINTAINER | R-TESTER | R-DOCS | R-RELEASE | R-ADMIN |
|---|---|---|---|---|---|---|
| Read repository source and docs | Allow | Allow | Allow | Allow | Allow | Allow |
| Modify `src/` | Deny | Allow | Deny | Deny | Deny | Conditional: emergency approved fix |
| Modify `scripts/` | Deny | Allow | Deny | Deny | Deny | Conditional: approved release tooling |
| Modify documentation (`docs/` and `README.md`) | Deny | Allow | Deny | Allow | Deny | Allow |
| Run `./scripts/build.sh` | Conditional: own workspace | Allow | Allow: disposable workspace | Deny | Allow | Allow |
| Run `./scripts/run.sh` / jar for manual verification | Allow | Allow | Allow | Conditional: read-only commands | Allow | Allow |
| Delete `out/` or `dist/` build output | Deny | Allow | Condition: disposable workspace | Deny | Allow | Allow |
| Approve requirement/scope change | Deny | Conditional: maintainer review | Deny | Conditional: documentation impact review | Deny | Allow: baseline approval |
| Approve source change | Deny | Allow: peer review | Deny | Deny | Deny | Allow: override/emergency |
| Approve security/data-integrity change | Deny | Conditional: security review required | Deny | Deny | Deny | Allow |
| Publish release artifact `dist/task-cli.jar` | Deny | Conditional: local build only | Deny | Deny | Allow | Allow |

## 8. Runtime System Permissions

The `R-APP` process reads and writes only the configured task store path `data/tasks.json` relative to the working directory and writes to standard output/error streams provided by the caller. It does not:

- Access network sockets or remote services.
- Spawn shells or external processes.
- Read environment credentials or secret files.
- Accept an alternate task file path from CLI arguments.
- Perform authentication or authorization checks.

## 9. Segregation and Review Rules

1. A maintainer who authors source changes should have the change reviewed by another maintainer or reviewer before release when multiple maintainers are available.
2. Testers must not modify production task files; use temporary workspaces and disposable fixtures.
3. Documentation changes that alter requirements require change-request review per `06-requirements-engineering/02-change-request-management.md`.
4. Release artifacts must be built from reviewed source and verified per `05-verification/02-verification-and-testing.md`.
5. Security-sensitive changes (terminal sanitization, file writing, JSON parsing, validation rules) require explicit security verification before release.
6. Role assignments are administrative responsibilities; no role separation is enforced by the CLI binary itself.

## 10. Verification Checklist

- Confirm every CLI command has a permission entry and the matrix matches `TaskCli` command set.
- Confirm no application code adds authentication/network/shell behavior outside `R-APP` scope.
- Confirm testers use isolated task data for mutating commands.
- Confirm change approvals and baseline updates reference the change request process.
