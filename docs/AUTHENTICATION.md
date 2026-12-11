# Authentication

LifeQuest uses short-lived HS256 JWT access tokens.

## Local configuration

Set a Base64-encoded secret containing at least 32 random bytes before starting the backend.

PowerShell:

```powershell
$bytes = New-Object byte[] 32
[Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
$env:LIFEQUEST_JWT_SECRET = [Convert]::ToBase64String($bytes)
```

Also configure `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` when your PostgreSQL settings differ from the local defaults. Never commit real secrets.

## Register

`POST /api/v1/auth/register`

```json
{
  "displayName": "Your name",
  "email": "you@example.com",
  "password": "at-least-8-characters"
}
```

## Login

`POST /api/v1/auth/login`

```json
{
  "email": "you@example.com",
  "password": "at-least-8-characters"
}
```

The response contains `accessToken`, `tokenType`, `expiresAt`, and the user's public identity. Send the token on protected requests:

```
Authorization: Bearer <accessToken>
```

Access tokens currently expire after 30 minutes. Login again after expiry. Refresh-token rotation and logout/revocation are not implemented yet.

## Protected routes

All routes require a valid bearer token except `GET /api/v1/health`, `POST /api/v1/auth/register`, and `POST /api/v1/auth/login`.

The user UUID is read from the verified JWT subject. Clients must not send a user ID to select whose data is read or changed.
