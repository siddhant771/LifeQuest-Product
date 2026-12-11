# LifeQuest — December 20 MVP Scope

This document is the acceptance checklist for the complete feature plan through December 20.
The Android client lives on `polish/integrated-project`; the Spring Boot API lives on `master`.
These branches intentionally remain separate.

## Product outcome

A signed-in user can define a goal, receive a practical roadmap, break it into milestones and weekly targets, work through daily missions, submit evidence, and see trustworthy progress. The backend is the source of truth for ownership, mission state, and XP. AI suggestions are advisory; deterministic templates remain available when no model is configured.

## Required MVP capabilities

- [x] Account registration and password hashing.
- [x] Login and signed JWT access tokens.
- [x] Authenticated API routes derive user identity from the JWT subject.
- [x] User profile read/update foundation.
- [x] Goal create/list foundation with ownership checks.
- [x] Roadmap, milestone, and weekly-target API/UI foundations.
- [x] Daily mission persistence, listing, and safe status transitions.
- [x] Proof-of-work submission with text/URL evidence and pending review state.
- [x] Reviewer-approved mission completion and unique XP ledger award.
- [x] Self-report assessment questionnaire and persisted results (automated baseline scoring and roadmap adaptation remain pending).
- [x] Deterministic three-phase roadmap generation from goal + latest assessment.
- [x] Progress summary: verified missions, XP, level, and UTC streak (goal-health scoring remains future work).
- [x] Android login/register flow and authenticated home navigation.
- [ ] Goal, assessment, generated roadmap, milestone, weekly target, mission and proof flows verified end-to-end on a built Android app.
- [x] Room mission cache and WorkManager retry/sync for queued proof submissions.
- [ ] Focused unit/API tests and CI green on both branches (backend CI is green; Android build verification is pending).
- [ ] Local runbook, API examples, environment setup, and release checklist.

## Implementation notes\n\n- Proof review is restricted to an internal reviewer credential configured as `LIFEQUEST_REVIEW_KEY`; this key must remain server-side.\n- XP is awarded only after approval and is protected by database uniqueness constraints.\n- Roadmap generation uses deterministic templates; no hosted AI provider is required.\n- Offline proof submissions are persisted locally and retried when connectivity returns.\n\n## Non-goals for this MVP

Live public community feeds, chat, complex social ranking, multiple independently deployed microservices, Kubernetes, and a mandatory hosted AI model. These are deferred until the core personal-growth loop is reliable.

## Acceptance gates

1. A new user can register, log in, and access only their own data.
2. Goal → assessment → roadmap → milestone → weekly target → mission can be created and retrieved.
3. A mission cannot be marked completed by directly changing its status; completion must pass through the proof workflow.
4. XP is written once per verified completion, in the same database transaction as the completion state.
5. A failed network request does not silently lose a queued offline action.
6. Android can build, backend tests pass, and migrations run against a clean PostgreSQL database.
7. No feature is labelled complete until the relevant test or manual acceptance check has passed.

## Delivery priority

P0: auth/session, goals, assessment, roadmap, daily missions, proof review, XP/progress, Android navigation.
P1: offline queue/sync, reminders, analytics polish, profile preferences.
P2: community, AI coach conversation, advanced recommendation engine.
