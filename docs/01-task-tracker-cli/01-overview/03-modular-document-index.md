---
title: "Modular Document Index"
description: "Document map, numbering conventions, reading order, folder ownership, and change control."
date: "2026-12-29"
published: true
author: "Development Team"
tags: ["index", "navigation", "documentation", "governance"]
document_id: "TTC-SRS-003"
version: "1.1"
status: "Baseline"
parent: "01-overview/01-master-srs.md"
---

# Modular Document Index

## 1. Purpose

This index lists the modular documents for the Task Tracker CLI SRS and defines the reading order. All specification files follow the repository rule:

```text
{number_of_index_folder}-{folder_name}/{number_of_index_file}-{file-name}.md
```

The feature root folder is `docs/01-task-tracker-cli/`, and its governing rules are in `docs/01-task-tracker-cli/README.md`.

## 2. Document Map

| Order | Document | Domain | Purpose |
|---:|---|---|---|
| 1 | `01-overview/01-master-srs.md` | Overview | Master Software Requirements Specification with scope, overall description, external interfaces, feature summary, and quality summary. |
| 2 | `01-overview/02-ieee-830-compliance-map.md` | Overview | Maps IEEE Std 830-1998 SRS sections to the modular documents and records adaptations. |
| 3 | `01-overview/03-modular-document-index.md` | Overview | This index: document map, numbering convention, reading order, and ownership boundaries. |
| 4 | `01-overview/04-document-control-and-signoff.md` | Overview | Document control, controlled document inventory, revision history, review and sign-off record. |
| 5 | `01-overview/05-glossary-and-acronyms.md` | Overview | Acronyms, domain terms, requirement/test identifier patterns, role IDs. |
| 6 | `02-architecture/01-architecture-stack.md` | Architecture | Technology stack, Java module graph, runtime flow, package boundaries, build/run workflow, and persistence design. |
| 7 | `02-architecture/02-system-overview-diagrams-and-flow.md` | Architecture | System overview/context/component diagrams, CLI sitemap/navigation hierarchy, terminal wireframes, event flow, and happy path. |
| 8 | `03-functional-requirements/01-cli-command-specification.md` | Functional requirements | Complete command syntax, inputs, outputs, errors, read/write behavior, examples, and status transition rules. |
| 9 | `03-functional-requirements/02-task-model-and-storage.md` | Functional requirements | Task record, status encoding, JSON schema, ID allocation, load/save rules, validation, and failure behavior. |
| 10 | `03-functional-requirements/03-use-cases-and-acceptance-criteria.md` | Functional requirements | Actors, use case catalog, main/alternate flows, acceptance criteria, and global acceptance criteria. |
| 11 | `03-functional-requirements/04-data-dictionary-and-schema-migrations.md` | Functional requirements | Data dictionary, field specifications, logical/physical schema, constraints, migration/compatibility policy. |
| 12 | `04-non-functional-requirements/01-quality-attributes.md` | Non-functional requirements | Performance, reliability, safety, security, portability, maintainability, usability, data requirements, and constraints. |
| 13 | `04-non-functional-requirements/02-role-permission-matrix.md` | Non-functional requirements | Operational roles, CLI/filesystem/repository/release permissions, runtime process permissions, and segregation rules. |
| 14 | `05-verification/01-verification-and-traceability.md` | Verification | Requirement-to-implementation traceability, acceptance scenarios, verification methods, glossary appendix, and TBD register. |
| 15 | `05-verification/02-verification-and-testing.md` | Verification | Verification/testing methods, environment, test levels, entry/exit criteria, test case catalog, defect handling, and reporting. |
| 16 | `05-verification/03-formal-test-cases.md` | Verification | Formal test cases, fixtures, preconditions, steps, expected results, evidence and execution record template. |
| 17 | `06-requirements-engineering/01-requirement-gathering-and-elicitation.md` | Requirements engineering | Sources, elicitation record, requirement register, conflict resolution, assumptions, and validation. |
| 18 | `06-requirements-engineering/02-change-request-management.md` | Requirements engineering | Change request (CR) governance, workflow, template, approval rules, impact analysis, emergency path, CR register, and baselines. |

## 3. Folder Structure

```text
docs/01-task-tracker-cli/
├── README.md
├── 01-overview/
│   ├── 01-master-srs.md
│   ├── 02-ieee-830-compliance-map.md
│   ├── 03-modular-document-index.md
│   ├── 04-document-control-and-signoff.md
│   └── 05-glossary-and-acronyms.md
├── 02-architecture/
│   ├── 01-architecture-stack.md
│   └── 02-system-overview-diagrams-and-flow.md
├── 03-functional-requirements/
│   ├── 01-cli-command-specification.md
│   ├── 02-task-model-and-storage.md
│   ├── 03-use-cases-and-acceptance-criteria.md
│   └── 04-data-dictionary-and-schema-migrations.md
├── 04-non-functional-requirements/
│   ├── 01-quality-attributes.md
│   └── 02-role-permission-matrix.md
├── 05-verification/
│   ├── 01-verification-and-traceability.md
│   ├── 02-verification-and-testing.md
│   └── 03-formal-test-cases.md
└── 06-requirements-engineering/
    ├── 01-requirement-gathering-and-elicitation.md
    └── 02-change-request-management.md
```

## 4. Reading Order

1. **Start here:** `01-overview/01-master-srs.md` for scope and high-level requirements.
2. **Trace requirement origins:** `06-requirements-engineering/01-requirement-gathering-and-elicitation.md` for sources, elicitation, and analysis.
3. **Document control and terminology:** `01-overview/04-document-control-and-signoff.md` and `01-overview/05-glossary-and-acronyms.md`.
4. **Understand the system:** `02-architecture/01-architecture-stack.md` and `02-architecture/02-system-overview-diagrams-and-flow.md` for module boundaries, diagrams, navigation, wireframes, event flow, and happy path.
5. **Implement or test behavior:** `03-functional-requirements/01-cli-command-specification.md`, `03-functional-requirements/02-task-model-and-storage.md`, `03-functional-requirements/03-use-cases-and-acceptance-criteria.md`, and `03-functional-requirements/04-data-dictionary-and-schema-migrations.md`.
6. **Evaluate quality, security, and permissions:** `04-non-functional-requirements/01-quality-attributes.md` and `04-non-functional-requirements/02-role-permission-matrix.md`.
7. **Verify and trace:** `05-verification/02-verification-and-testing.md`, `05-verification/03-formal-test-cases.md`, and `05-verification/01-verification-and-traceability.md`.
8. **Manage baseline changes:** `06-requirements-engineering/02-change-request-management.md`.
9. **Check standard coverage:** `01-overview/02-ieee-830-compliance-map.md`.

## 5. Domain Ownership

| Domain folder | Owns | Does not own |
|---|---|---|
| `01-overview` | Scope, IEEE 830 mapping, document navigation, document control/sign-off, glossary | Detailed command algorithms, source-level implementation |
| `02-architecture` | Stack, JPMS modules, runtime/build flow, overview diagrams, CLI navigation/wireframes, event/happy-path flow | Detailed per-command output error catalog |
| `03-functional-requirements` | Command behavior, task/storage rules, data dictionary/schema/migrations, use cases, acceptance criteria | Performance metrics, security rationale, role governance |
| `04-non-functional-requirements` | Performance, reliability, security, portability, maintainability, role-permission matrix | Functional command definitions |
| `05-verification` | Traceability, test strategy, test cases, acceptance checks, glossary, TBDs | New behavior not specified elsewhere |
| `06-requirements-engineering` | Requirement sources, elicitation, analysis, change-request process, baseline control | Implementation details and test execution evidence |

## 6. Change Control

When a command, JSON field, module dependency, persistence rule, or quality requirement changes:

1. Submit/record a change request per `06-requirements-engineering/02-change-request-management.md`.
2. Update the owning domain document first.
3. Update the master SRS summary if scope or high-level requirements change.
4. Update the IEEE 830 compliance map only if section coverage or adaptations change.
5. Update use cases/acceptance criteria and traceability/test cases if behavior or verification changes.
6. Update role-permission matrix if roles/actions/security boundaries change.
7. Keep this index and `README.md` current if a file or folder is added, renamed, or removed.
