---
title: "IEEE 830 Compliance Map"
description: "IEEE 830-1998 section compliance matrix, Waterfall cross-reference, and documented adaptations."
date: "2026-12-29"
published: true
author: "Development Team"
tags: ["ieee-830", "compliance", "waterfall", "cross-reference"]
document_id: "TTC-SRS-002"
version: "1.1"
status: "Baseline"
parent: "01-overview/01-master-srs.md"
---

# IEEE 830 Compliance Map

## 1. Purpose

This map records how the modular Task Tracker CLI SRS set addresses each recommended section of IEEE Std 830-1998. It also records intentional adaptations for this small CLI feature.

## 2. Compliance Matrix

| IEEE 830-1998 section | Requirement | Covered in | Status | Notes |
|---|---|---|---|---|
| 1.1 Purpose | State purpose and intended use of SRS | `01-overview/01-master-srs.md` §1.1 | Compliant | Defines SRS purpose and audience. |
| 1.2 Document Conventions | Define notation, identifiers, and conventions | `01-overview/01-master-srs.md` §1.2 | Compliant | Defines FR/NFR IDs and terminology. |
| 1.3 Intended Audience and Reading Suggestions | Explain audience and reading paths | `01-overview/01-master-srs.md` §1.3; `01-overview/03-modular-document-index.md` | Compliant | Includes reading order. |
| 1.4 Product Scope | Identify product, benefits, and objectives | `01-overview/01-master-srs.md` §1.4 | Compliant | Scope and exclusions are explicit. |
| 1.5 References | List related documents | `01-overview/01-master-srs.md` §1.5 | Compliant | Includes repository and JSON docs. |
| 1.6 Definitions, Acronyms, Abbreviations | Define domain terms | `01-overview/01-master-srs.md` §1.6; `05-verification/01-verification-and-traceability.md` appendix | Compliant | Shared glossary included. |
| 2.1 Product Perspective | Describe product context and interfaces | `01-overview/01-master-srs.md` §2.1; `02-architecture/01-architecture-stack.md` | Compliant | Describes modular Java CLI context. |
| 2.2 Product Functions | Summarize major functions | `01-overview/01-master-srs.md` §2.2; `03-functional-requirements/01-cli-command-specification.md` | Compliant | Function list maps to detailed command specs. |
| 2.3 User Classes and Characteristics | Identify expected users | `01-overview/01-master-srs.md` §2.3 | Compliant | Defines CLI users, developers, reviewers. |
| 2.4 Operating Environment | Describe execution environment | `01-overview/01-master-srs.md` §2.4; `02-architecture/01-architecture-stack.md` | Compliant | Java 25+, Bash, local filesystem. |
| 2.5 Design and Implementation Constraints | List constraints and standards | `01-overview/01-master-srs.md` §2.5; `02-architecture/01-architecture-stack.md` | Compliant | Module system, custom JSON, no external build framework. |
| 2.6 User Documentation | Identify user documentation | `01-overview/01-master-srs.md` §2.6 | Compliant | References root `README.md`. |
| 2.7 Assumptions and Dependencies | List assumptions and external dependencies | `01-overview/01-master-srs.md` §2.7 | Compliant | Documents runtime and filesystem assumptions. |
| 3.1 User Interfaces | Describe user interaction | `01-overview/01-master-srs.md` §3.1; `03-functional-requirements/01-cli-command-specification.md` | Compliant | Full CLI syntax and output formats. |
| 3.2 Hardware Interfaces | Describe hardware dependencies | `01-overview/01-master-srs.md` §3.2 | Compliant | No specialized hardware. |
| 3.3 Software Interfaces | Describe software interfaces | `01-overview/01-master-srs.md` §3.3; `02-architecture/01-architecture-stack.md` | Compliant | Java stdlib, `com.jsonutils`, local JSON file. |
| 3.4 Communications Interfaces | Describe network/protocol interfaces | `01-overview/01-master-srs.md` §3.4 | Compliant | None; explicitly stated. |
| 4.1–4.x Specific Requirements | Provide verifiable system features | `03-functional-requirements/01-cli-command-specification.md`; `03-functional-requirements/02-task-model-and-storage.md`; `03-functional-requirements/03-use-cases-and-acceptance-criteria.md` | Compliant | Features split into focused documents with FR/UC/AC IDs. |
| 5.1 Performance Requirements | Specify performance characteristics | `04-non-functional-requirements/01-quality-attributes.md` | Compliant | Complexity and redundant-work constraints. |
| 5.2 Safety Requirements | Specify loss prevention and safety | `04-non-functional-requirements/01-quality-attributes.md` | Adapted | Applies to data integrity and atomic file replacement; no physical safety concerns. |
| 5.3 Security Requirements | Specify access and abuse protections | `04-non-functional-requirements/01-quality-attributes.md` | Adapted | Local CLI trust boundary; covers terminal injection, file handling, JSON depth limits. |
| 5.4 Software Quality Attributes | Specify maintainability, portability, usability | `04-non-functional-requirements/01-quality-attributes.md` | Compliant | Quality attributes have IDs and verification. |
| 5.5 Business Rules | Specify domain rules | `01-overview/01-master-srs.md` §5.5; `03-functional-requirements/02-task-model-and-storage.md` | Compliant | Status names/codes, IDs, read/write rules. |
| 6 Other Requirements | Capture remaining constraints | `01-overview/01-master-srs.md` §6; `02-architecture/01-architecture-stack.md` | Compliant | Build artifact and documentation constraints. |
| Appendix A: Glossary | Provide terminology | `01-overview/01-master-srs.md` §1.6; `05-verification/01-verification-and-traceability.md` | Compliant | Shared glossary. |
| Appendix B: Analysis Models | Provide models where useful | `02-architecture/01-architecture-stack.md` | Adapted | Text architecture and data-flow models appropriate to CLI size. |
| Appendix C: To Be Determined | Record unresolved items | `05-verification/01-verification-and-traceability.md` §5 | Compliant | Tracks open items and follow-ups. |

## 3. Adaptation Summary

1. IEEE 830 emphasizes large systems; this specification applies the same structure at feature scale and keeps each domain in a focused file under the numbered folder convention.
2. Safety is interpreted as local data-integrity protection rather than physical system safety.
3. Security is interpreted for a local, unauthenticated CLI with filesystem and terminal trust boundaries; network and authentication requirements are not applicable.
4. Analysis models use component, module-dependency, and data-flow views instead of formal modeling artifacts such as state and object models where the CLI behavior is fully described in command tables.

## 4. Compliance Verification

Compliance is reviewed by confirming:

- Every IEEE 830 section in §2 maps to an existing file and section.
- Every `FR-*` and `NFR-*` identifier used in the master SRS appears in the verification and traceability matrix.
- No statement in the specification contradicts the implemented source behavior in `src/` and scripts.
- Use cases and acceptance criteria cover functional requirements.
- Role/permission and change-control governance documents are consistent with scope.

## 5. Supplementary Engineering and Governance Artifacts

| Artifact | Document | Relation to IEEE 830 / Waterfall |
|---|---|---|
| Requirement Gathering and Elicitation | `06-requirements-engineering/01-requirement-gathering-and-elicitation.md` | Documents how requirements were discovered, analyzed, prioritized, and validated; supports §1 and §2 traceability. |
| Use Cases and Acceptance Criteria | `03-functional-requirements/03-use-cases-and-acceptance-criteria.md` | Expands system features/use scenarios and provides verifiable acceptance criteria for §4. |
| Data Dictionary and Schema/Migrations | `03-functional-requirements/04-data-dictionary-and-schema-migrations.md` | Formal field specifications, logical/physical schema, migration/compatibility policy. |
| Role-Permission Matrix | `04-non-functional-requirements/02-role-permission-matrix.md` | Defines operational roles/permissions and enforcement boundary; supports user classes, security, and governance. |
| Verification and Testing | `05-verification/02-verification-and-testing.md` | Defines verification methods, test cases, entry/exit criteria, and defect/reporting process; supports verifiability of §4 and §5. |
| Formal Test Cases | `05-verification/03-formal-test-cases.md` | Structured test cases with IDs, fixtures, steps, expected results, and evidence. |
| Change Request (CR) Governance | `06-requirements-engineering/02-change-request-management.md` | Defines Waterfall baseline change control, approval, impact analysis, and CR register. |
| Document Control and Sign-Off | `01-overview/04-document-control-and-signoff.md` | Controlled document inventory, revision history, review and sign-off governance. |
| Glossary and Acronyms | `01-overview/05-glossary-and-acronyms.md` | Shared terms, identifiers, and role references. |
| System Overview Diagrams and Event Flow | `02-architecture/02-system-overview-diagrams-and-flow.md` | Context/component diagrams, CLI sitemap/navigation, wireframes, event flow, and happy path. |

## 6. IEEE 830 Waterfall Compliance Cross-Reference

This cross-reference maps the required IEEE 830 Waterfall compliance deliverable headings to the specification location(s) in this documentation set.

| Required section / artifact | Specification location | Coverage status |
|---|---|---|
| Document Control | `01-overview/04-document-control-and-signoff.md` §1 | Covered: control metadata, controlled document inventory, owners, review/change triggers |
| Revision History | `01-overview/04-document-control-and-signoff.md` §2 | Covered: version 1.0 baseline and version 1.1 update record |
| Review & Sign-Off | `01-overview/04-document-control-and-signoff.md` §3 | Covered: required review areas, sign-off record, approval criteria, current status |
| Glossary & Acronyms | `01-overview/05-glossary-and-acronyms.md` | Covered: acronyms, domain terms, identifier patterns, role IDs, JSON lib reference |
| System Overview & Scope | `01-overview/01-master-srs.md` §§1.4, 2, 3; `02-architecture/02-system-overview-diagrams-and-flow.md` §2 | Covered: scope, exclusions, context, components |
| System Overview Diagram | `02-architecture/02-system-overview-diagrams-and-flow.md` §2.2, §2.3 | Covered: ASCII context diagram and component interaction diagram |
| Requirement Gathering & Elicitation | `06-requirements-engineering/01-requirement-gathering-and-elicitation.md` §§2–9 | Covered: sources, elicitation record, requirement register, Q&A, conflicts, validation |
| NFR & Data Requirements | `04-non-functional-requirements/01-quality-attributes.md`; `03-functional-requirements/04-data-dictionary-and-schema-migrations.md` §3.5 | Covered: NFR quality/security/reliability and data requirements/controls |
| Sitemap & Navigation Hierarchy | `02-architecture/02-system-overview-diagrams-and-flow.md` §3 | Covered: CLI command tree, argument paths, outcomes, persistence flags |
| Mockup / Wireframes | `02-architecture/02-system-overview-diagrams-and-flow.md` §4 | Covered: usage/help, task list, search no-result, stats, and error terminal wireframes |
| Event Flow | `02-architecture/02-system-overview-diagrams-and-flow.md` §5 | Covered: startup/load, write command, error event flow |
| Normal Flow (Happy Path) | `02-architecture/02-system-overview-diagrams-and-flow.md` §6; `03-functional-requirements/03-use-cases-and-acceptance-criteria.md` | Covered: end-to-end add → list → mark-in-progress → mark-done → stats → clear-done |
| Data Dictionary & Field Spec | `03-functional-requirements/04-data-dictionary-and-schema-migrations.md` §2 | Covered: Task entity, TaskStatus, JSON fields, CLI inputs/outputs, derived values |
| Database Schema & Migrations | `03-functional-requirements/04-data-dictionary-and-schema-migrations.md` §§3–4 | Covered: physical/logical schema, constraints, example, migration policy/log/rollback |
| Formal Test Cases | `05-verification/03-formal-test-cases.md` | Covered: fixtures, formal `FTC-*` cases, expected results, evidence, execution record |
| Change Request (CR) Governance | `06-requirements-engineering/02-change-request-management.md` | Covered: CR lifecycle, template, roles, approval rules, impact analysis, emergency path, register, baselines |
