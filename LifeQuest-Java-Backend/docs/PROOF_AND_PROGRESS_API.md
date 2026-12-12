# Proof submission and verified progress

All user-facing endpoints require a valid access token.

## Submit evidence
`POST /api/v1/missions/{missionId}/proofs`

```json
{
  "evidenceType": "TEXT",
  "evidenceContent": "Completed the 30-minute practice session and documented the result."
}
```

Supported evidence types: `TEXT` and `URL`. URL evidence must use http or https. A mission must be `IN_PROGRESS`; submission moves it to `SUBMITTED`.

## List a user's submissions for a mission
`GET /api/v1/missions/{missionId}/proofs`

Ownership is checked through the mission's goal. Users cannot read another user's submissions.

## Internal review
`POST /api/v1/proofs/{proofId}/review`

Requires the authenticated internal reviewer plus `X-LifeQuest-Review-Key`, configured with `LIFEQUEST_REVIEW_KEY`. Do not put this key in the Android app.

```json
{
  "approved": true,
  "reviewNote": "Evidence checked."
}
```

Approval completes the mission and writes the XP ledger entry in the same database transaction. Unique constraints on mission and proof prevent duplicate awards. Rejection returns the mission to `IN_PROGRESS` so the user can resubmit.

## Progress summary
`GET /api/v1/progress/summary`

Returns total verified XP, level (100 XP per level), XP within the current level, XP remaining, verified mission count, and consecutive UTC days with at least one approved mission.

## Local configuration
Set `LIFEQUEST_REVIEW_KEY` to a long random secret before testing review. Keep it server-side; never include it in the Android build.
