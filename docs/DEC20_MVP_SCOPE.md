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
- [ ] Proof-of-work submission with evidence metadata and review state.
- [ ] Verified mission completion and idempotent XP ledger.
- [x] Self-report assessment questionnaire and persisted results (automated baseline scoring and roadmap adaptation remain pending).
- [ ] Deterministic roadmap generation from goal + assessment.
- [ ] Progress summary: completed missions, XP, level, streak, and goal health.
- [x] Android login/register flow and authenticated home navigation.
- [ ] Goal, roadmap, milestone, weekly target, mission and proof flows connected end-to-end (proof submission/review is still pending).
- [ ] Room offline cache and WorkManager retry/sync for queued writes.
- [ ] Unit/API tests and CI green on both branches.
- [ ] Local runbook, API examples, environment setup, and release checklist.

## Non-goals for this MVP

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
