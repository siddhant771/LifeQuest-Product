# Deterministic roadmap generation

## Endpoint

`POST /api/v1/roadmaps/generate/{goalId}` (Bearer access token required)

The endpoint uses the user's latest assessment for the selected goal. It creates a versioned roadmap, three sequential milestones, and dated weekly targets. The goal must belong to the authenticated user, and an assessment must exist before generation.

## Planning rules

- Uses the goal start date (or today if the start date is in the past).
- Uses the assessment target date, then the goal target date, or a 12-week default.
- Builds three phases: foundation, consistent practice, and application/demonstration.
- Scales weekly workload descriptions to the hours-per-week assessment.
- Selects category-specific focus language for career/technology, fitness/health, exams/academics, and sports; other categories use a general learning template.
- Does not require an AI provider. This deterministic plan is the reliable fallback and can later be enhanced by an advisory AI planner.

Each generation creates a new roadmap version. It does not overwrite an earlier roadmap.
