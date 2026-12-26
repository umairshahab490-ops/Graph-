# CURRICULUM_SYSTEM.md

Universal concepts, curriculum adapters, provenance and licensing. Implementation is Stages I–J; content distribution is gated on licensing review.

## Principle

Math and physics engines stay **universal**. Curriculum adapters organize universal concepts according to an authority, grade, level or examination framework. Educational content is data — never hardcoded into engines.

## Universal concept model (`domain/learning/Concept`)

- Concept ID + subject; topic and prerequisite relationships.
- Learning objectives; mathematical relationships/definitions.
- Visual demonstration and experiment links (a lesson may call a graph/experiment).
- Worked examples and practice questions; difficulty; source/provenance.

## Curriculum adapter (Stage J)

| Field | Purpose |
|---|---|
| Authority + curriculum name | Official/educational framework identity |
| Version/year + level | Edition, year, grade, qualification |
| Subject structure | Subjects → units → chapters → outcomes |
| Concept mappings | Curriculum topics → universal concept IDs |
| Exam specifications | Verified exam scope and question formats |
| Source metadata | Official source, review date, verification state |

## Provenance and trust (`ContentProvenance`)

Every item records: source title, publisher/authority, edition/year, chapter/section, verification status (`UNVERIFIED` / `REVIEWED` / `OFFICIAL_SOURCE`), last-reviewed date, license/usage rights.

- Curriculum mapping does **not** verify underlying content.
- Never label generated/unverified questions as official examination questions.
- Clearly distinguish: official past questions • licensed material • teacher-authored practice • AI-generated practice.

## Learning experience

Concept explanations with diagrams/equations; prerequisite-aware paths; worked examples with per-step explanation; practice with feedback and error analysis; links from concept → graph/experiment; local progress and review history.

## Open decisions (see DECISION_LOG.md)

- Curriculum pack format: versioning, offline delivery, localization, provenance, updates (D-007, before Stage J).
- Content licensing: permission to reproduce textbooks/questions/diagrams/exam material (D-008, before any content distribution). **No third-party curriculum content ships until this is resolved.** Starter lessons must be original or properly licensed.
