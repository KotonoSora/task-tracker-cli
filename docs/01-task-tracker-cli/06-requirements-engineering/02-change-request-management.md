---
title: "Change Request (CR) Governance"
description: "CR lifecycle, template, approval rules, impact analysis, emergency path, register, and baseline versioning."
date: "2026-12-29"
published: true
author: "Development Team"
tags: ["change-request", "governance", "waterfall", "baseline"]
document_id: "TTC-REQ-002"
version: "1.1"
status: "Baseline"
parent: "01-overview/01-master-srs.md"
---

# Change Request (CR) Governance

## 1. Purpose

This document defines the lightweight Waterfall change-control process for the Task Tracker CLI documentation baseline and implementation. It ensures changes to requirements, architecture, behavior, data format, security controls, or documentation are requested, impact-analyzed, approved, implemented, verified, and recorded.

## 2. Scope and Baseline

- Current baseline: `v1.1` of the Task Tracker CLI modular SRS set.
- Baseline documents: all files listed in `01-overview/03-modular-document-index.md`.
- Baseline implementation scope: Java 25+ modular CLI with commands `add`, `update`, `delete`, `mark-in-progress`, `mark-done`, `list`, `search`, `clear-done`, `stats`, `help`, JSON storage in `data/tasks.json`, and documented verification/security behaviors.
- Any post-baseline change to specified behavior, data schema, module boundaries, security controls, or acceptance criteria requires a change request (CR).

## 3. Change Request Lifecycle

```text
DRAFT → SUBMITTED → IMPACT ANALYSIS → REVIEW/DECISION
                                      ├── REJECTED → CLOSED
                                      ├── DEFERRED → BACKLOG
                                      └── APPROVED → IMPLEMENTATION → VERIFICATION → CLOSED
```

| State | Entry condition | Exit condition |
|---|---|---|
| Draft | Requester describes proposed change | CR ID assigned and submitted |
| Submitted | CR record complete enough for triage | Triage/impact analysis assigned |
| Impact Analysis | Affected requirements/docs/code/tests/risks identified | Analysis recorded and reviewed |
| Review/Decision | Approvers evaluate impact and priority | Approved, rejected, or deferred with rationale |
| Implementation | Approved CR assigned for docs/code changes | Changes completed and linked |
| Verification | Implementation and documentation updates complete | Verification criteria pass or waiver approved |
| Closed | Verification complete and baseline/register updated | Archive CR with final disposition |
| Deferred / Rejected | Decision to postpone or decline | Recorded with reason; may be reopened by new CR |

## 4. Roles and Responsibilities

Role definitions align with `04-non-functional-requirements/02-role-permission-matrix.md`.

| Role | Change-control responsibility |
|---|---|
| Requester (any role) | Submit CR with problem/opportunity, desired outcome, and rationale |
| Maintainer / Developer | Perform technical impact analysis, implement approved source/script changes |
| Tester / Verifier | Review test impact, execute verification/test cases, report results |
| Documentation Owner | Update SRS, architecture, index, use cases, role matrix, and references |
| Repository Administrator / Baseline Owner | Approve or reject baseline changes; maintain protected repo settings |
| Release Operator | Rebuild and publish artifact after approval and verification |

When the repository is maintained by one person, multiple roles may be held by the same person, but the CR record must still document the decision and verification evidence.

## 5. Change Request Template

```text
CR ID: CR-XXX
Title:
Requester / Role:
Date (YYYY-MM-DD):
Baseline version affected:
Change type: Requirement | Design/Architecture | Behavior | Data Schema | Security | Documentation | Build/Release
Priority: Critical | High | Medium | Low
Description of change:
Problem / rationale:
Affected requirements (FR/NFR/UC/AC):
Affected documents:
Affected source modules/files:
Affected data compatibility:
Affected tests / verification cases:
Security/privacy impact:
Performance/reliability impact:
Backward compatibility / migration:
Rollback plan:
Decision: Approved | Rejected | Deferred
Decision rationale:
Approver(s):
Implementation references (commits/PRs):
Verification evidence / report:
Status:
```

## 6. Change Types and Approval Rules

| Change type | Approval required | Additional requirements |
|---|---|---|
| Documentation clarification with no behavior change | Documentation Owner + Maintainer | Link affected docs; no code verification required unless examples changed |
| New/changed CLI command, option, output, or error message | Maintainer + Documentation Owner (+ Tester for acceptance criteria) | Update command spec, use cases/acceptance criteria, verification tests, README usage, index; verify manually |
| Task model or JSON schema change | Maintainer + Repository Admin + Tester | Compatibility/migration analysis, update storage spec, fixtures, verification, examples |
| Security-sensitive change (sanitization, file write, parser limits, validation) | Maintainer + Repository Admin + Tester | Security impact assessment and security test cases updated/executed |
| Architecture/module dependency change | Maintainer + Repository Admin | Update architecture stack, module descriptors, build verification, affected traceability |
| Build/release process change | Maintainer + Release Operator | Verify build/run scripts and release artifact behavior |
| Urgent defect/security fix | Maintainer (+ Repository Admin notification) | Emergency path allowed; retrospective CR completion and verification record required |

## 7. Impact Analysis Checklist

Every approved CR must evaluate and record:

- **Requirements:** Which `FR-*`, `NFR-*`, `UC-*`, and `AC-*` change, are added, or are removed?
- **Documentation:** Which files in `docs/01-task-tracker-cli/` and root `README.md` must be updated?
- **Module impact:** Which Java modules/packages (`com.app`, `com.cli`, `com.tasktracker`, `com.jsonutils`) and `module-info.java` files are affected?
- **Data compatibility:** Does `data/tasks.json` schema or status code meaning change? Is migration/backward compatibility needed?
- **Behavior/output:** Do CLI commands, arguments, exit codes, or messages change?
- **Security:** Does the change alter terminal output, file handling, JSON parsing, external access, secrets, or validation trust boundaries?
- **Performance/reliability:** Does it affect in-memory data structures, I/O behavior, atomic write, or scale characteristics?
- **Verification:** Which use cases, acceptance criteria, and `VT-*` test cases must be updated and re-run?
- **Release/rollback:** What artifact must be rebuilt and how can the change be reverted?

## 8. Implementation and Verification Requirements

For an approved change:

1. Update the owning domain specification before or with implementation.
2. Update Master SRS, compliance map, index, and traceability if scope/requirements/structure change.
3. Update use cases/acceptance criteria and verification/test catalog where applicable.
4. Implement source changes within module boundaries and update build scripts if needed.
5. Run `./scripts/build.sh`; execute affected `VT-*` cases and acceptance criteria.
6. Record test evidence or link to test report.
7. Update root `README.md` if user-facing commands/build/run/storage changed.
8. Close CR only after verification passes or a documented waiver is approved.

## 9. Emergency Change Procedure

For critical production/data-loss/security issues:

1. Notify Maintainer/Repository Admin and record a Draft CR immediately.
2. Apply the smallest safe fix with a rollback point (backup/version control commit).
3. Run focused verification including the failing scenario and regression checks for affected commands/storage.
4. Document the emergency CR, root cause, test evidence, and any follow-up items within the same working cycle.
5. If behavior/spec changes, update affected SRS documents and baseline version notes before closing.

## 10. CR Register

| CR ID | Title / summary | Type | Status | Baseline | Decision | Implementation / verification |
|---|---|---|---|---|---|---|
| CR-000 | Initial Task Tracker CLI SRS baseline and implementation documentation set | Documentation / Baseline | Closed | v1.0 | Approved as baseline | Initial modular SRS set and current repository implementation |
| CR-001 | Update SRS with IEEE 830 Waterfall compliance cross-reference artifacts (document control/sign-off, glossary, diagrams/navigation/wireframes/event flow/happy path, data dictionary/schema migrations, formal test cases, dependency-free automated verification suite) | Documentation / Governance | Closed | v1.1 | Approved | Updated document set, cross-reference, `tests/com/tests/`, and `scripts/test.sh`; baseline v1.1 |

Register rules:

- New requests use sequential IDs `CR-001`, `CR-002`, etc.
- Deferred/rejected CRs remain in the register with reason and decision date.
- Closed CRs remain traceable to updated docs, implementation references, and verification evidence.

## 11. Baselines and Versioning

- Baseline version increases when approved CRs change scope, requirements, data schema, security controls, or release artifact behavior (for example `v1.0` → `v1.1` or `v2.0`).
- Minor editorial corrections that do not change meaning may be recorded in the change log without changing baseline version, at Documentation Owner discretion.
- The baseline record should identify the approved document set and build/verification status.

## 12. Audit and Review Checklist

- Every post-baseline behavior/doc change has a CR record.
- CR includes impact analysis and approval.
- Affected docs and acceptance/test cases are updated consistently.
- Verification evidence is attached or referenced.
- CR register and baseline version are current.
