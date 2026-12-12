# LifeQuest — Scope, Verification, and Release Gaps

## Product promise

LifeQuest helps a person turn a meaningful goal into a realistic plan, execute daily actions, prove progress, and adapt the plan over time. It supports career and technology, academics and exams, fitness and health habits, sports, and personal development.

This checklist records implemented foundations separately from acceptance gaps. A screen or endpoint existing is not sufficient evidence of a complete, secure end-to-end feature. Android CI currently runs JVM unit tests and APK builds; the Compose instrumentation tests exist but are not run by CI yet.

## 1. Identity, authentication, and onboarding

- [x] Registration and password hashing on the backend.
- [x] Login and signed JWT access tokens.
- [x] Android login/register with encrypted token storage.
- [x] Profile create/read/update API.
- [x] Profile onboarding persistence and completion flag.
- [ ] Verify first-registration → profile onboarding → dashboard on a clean install.
- [ ] Returning-user session restoration and expired-token behavior.
- [ ] Password reset and account recovery.
- [ ] Profile editing, account deletion, and privacy controls in Android.

## 2. Goals and personalization

- [x] Create/list goals with ownership validation.
- [x] Goal fields for category, current level, target outcome, dates, and daily time commitment.
- [ ] Edit and delete goals. (Pause, resume, and archive are implemented; verify end-to-end before marking this item complete.)
- [ ] Category picker with validated supported categories and helpful descriptions.
- [ ] Goal prioritization and active-goal selection.
- [ ] Timezone-aware scheduling and date handling throughout the app.

## 3. Assessment and planning

- [x] Self-report assessment capture and history API/UI.
- [x] Deterministic roadmap generation using goal and latest assessment.
- [x] Roadmap, milestone, and weekly-target persistence and UI foundations.
- [ ] Validate assessment ranges and meaningful baseline scoring.
- [ ] Category-specific assessment questions and scoring.
- [ ] Roadmap generation quality review for every supported category.
- [ ] Roadmap regeneration/version comparison and user approval.
- [ ] Reassessment-driven roadmap adaptation.
- [ ] Edit and reorder milestones and weekly targets.

## 4. Daily execution and proof of work

- [x] Mission create/list and status transitions.
- [x] Mission ownership checks.
- [x] Text and URL proof submission.
- [x] Internal proof review and approval/rejection.
- [x] XP awarded only after approval, with duplicate protection.
- [x] Local mission cache and queued proof retry foundation.
- [x] User-facing proof review history and reviewer feedback.
- [ ] Image/file evidence upload with safe storage and limits.
- [ ] Mission edit, reschedule, skip, and cancellation.
- [ ] Reliable sync conflict handling, retry visibility, and manual retry.
- [ ] Verify offline submit → reconnect → sync → review → XP on a real Android device.

## 5. Gamification and progress

- [x] XP ledger, level calculation, verified mission count, and streak summary API.
- [x] Basic XP and streak dashboard card.
- [x] Achievement definitions, unlock rules, and achievement gallery.
- [ ] Badges and milestone celebrations.
- [ ] Goal-specific progress and completion percentages.
- [ ] Streak recovery rules, rest days, and timezone correctness.
- [ ] Weekly/monthly reports and historical charts.
- [ ] Progress export and shareable summaries.

## 6. AI Growth Coach

- [ ] Coach conversation UI with conversation history.
- [ ] Context-aware suggestions using the user's goals, assessment, and progress.
- [ ] Daily/weekly planning suggestions.
- [ ] Explainable recommendations with user approval before changing plans.
- [ ] Safe fallback behavior when an AI provider is unavailable.
- [ ] Rate limits, privacy boundaries, prompt-injection defenses, and evaluation tests.
- AI output is advisory; backend rules remain authoritative for completion, ownership, and XP.

## 7. Community and challenges

- [ ] Public/private challenge creation and discovery.
- [ ] Join/leave challenge flows and participation tracking.
- [ ] Community posts or progress updates with moderation/reporting.
- [ ] User privacy settings and block/report controls.
- [ ] Anti-spam and abuse prevention.
- [ ] Leaderboards only with transparent opt-in and privacy controls.

## 8. Notifications and reminders

- [ ] User-configurable mission reminders.
- [ ] Weekly review and milestone reminders.
- [ ] Android notification permission and channel handling.
- [ ] Backend scheduling/delivery strategy and device token management.
- [ ] Quiet hours, timezone handling, and notification preferences.
- [ ] No duplicate or stale reminders after a goal is paused or deleted.

## 9. Professional Android experience

- [x] Shared LifeQuest color palette, typography, and light/dark theme foundation.
- [x] Redesigned login/register and initial profile onboarding UI.
- [x] Dashboard, goal cards, roadmap and assessment visual polish foundation.
- [ ] Consistent visual treatment across every screen and dialog.
- [ ] Bottom navigation or clear information architecture for Home, Plan, Progress, Coach, and Profile.
- [ ] Loading, empty, offline, retry, success, and validation states on every flow.
- [ ] Accessibility: content descriptions, touch targets, contrast, scalable text, and screen-reader order.
- [ ] Responsive layouts for compact and large screens.
- [ ] UI tests for critical journeys and screenshot/regression coverage.
- [ ] No dead buttons, placeholder screens, or unexplained technical error messages.

## 10. Backend, security, and operations

- [x] Spring Boot modular-monolith foundation and PostgreSQL persistence.
- [x] Flyway migrations.
- [x] JWT-authenticated routes and ownership checks in core flows.
- [x] Backend CI with PostgreSQL service.
- [ ] Complete validation and consistent API error contract for every endpoint.
- [ ] Refresh/revocation strategy or clear short-lived-token re-auth behavior.
- [ ] Rate limiting and abuse protection for authentication, proof, and AI endpoints.
- [ ] Idempotency for retried write requests beyond XP awards.
- [ ] Audit trail for proof review and sensitive profile actions.
- [ ] Secrets management and production configuration review.
- [ ] Backups, restore drill, retention policy, and observability alerts.
- [ ] API integration tests covering authorization and cross-user access denial.
- [ ] Load/performance checks for key endpoints.

## 11. Quality, release, and documentation

- [x] Android GitHub Actions build workflow exists.
- [x] Backend GitHub Actions test workflow exists.
- [x] Android JVM tests and debug/release APK builds pass on the latest UI commit (GitHub Actions run 49033137393).
- [x] Backend tests, package, Docker Compose validation, and container health check pass on backend code commit d6ad908 (GitHub Actions run 49031199640). The later master commit only updates this scope checklist.
- [ ] End-to-end acceptance tests on a clean PostgreSQL database and Android emulator/device.
- [ ] Verify migrations from both empty and previous-version databases.
- [ ] Release build, signing configuration, versioning, and crash reporting.
- [ ] Privacy policy, terms, data deletion, and support contact.
- [ ] README setup instructions, environment variable reference, API examples, and troubleshooting.
- [ ] Final release checklist and known-limitations document.

## Architecture guardrails

- Start with a modular monolith; do not add microservices, Kafka, Redis, or Kubernetes without a measured need.
- PostgreSQL is the source of truth. Room is the local cache and offline queue.
- The backend owns identity, authorization, mission state, proof review, and XP.
- AI suggestions never directly award XP or bypass business rules.
- Store timestamps in UTC and use the user's IANA timezone for local schedules.
- Every retryable write must be idempotent or have explicit duplicate/conflict handling.

## Definition of 100%

LifeQuest is 100% complete only when every required item above is implemented or explicitly removed from the agreed product scope, critical journeys pass on a real/emulated Android client against the Java backend, both CI workflows are green on the final commits, security/ownership tests pass, and release/setup documentation is usable by someone other than the original developer.

The checked boxes describe implementation foundations already present in the repository. They do not imply that every item has passed end-to-end acceptance. Unchecked items remain open.
