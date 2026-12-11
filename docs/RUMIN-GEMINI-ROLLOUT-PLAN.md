# Rumin AI — Gemini rollout plan

Status: planning only. This document does not claim that Gemini, Google OAuth, quotas, image editing, or Live Voice are implemented.

## Product rules
- Product name and user-facing identity remain **Rumin AI**.
- Users authenticate with their own Google account through Appwrite Google OAuth.
- Each authenticated account receives an independent usage ledger.
- The free quota and reset window must be configurable by the owner (proposed starting point: 10 image-edit operations per account per rolling 24 hours; the owner may later choose 12 hours or another policy).
- Chat, image understanding, image generation/editing, and Live Voice need separate feature entitlements and, where appropriate, separate quotas. Do not silently count every feature as an image edit.
- Paid plans can raise limits or unlock features later. Payment processing is not part of this first phase.
- APK download and the public customer document-upload form remain available without AI login.

## Required architecture
1. **Browser:** Appwrite Google OAuth session only. The browser must never contain a Gemini API key or decide whether a request is entitled.
2. **Authenticated backend:** Every AI request is sent to an Appwrite Function (or equivalent server endpoint). The function validates the Appwrite session/JWT and derives the stable Appwrite user ID from the verified identity; never trust a user ID/email supplied in the request body.
3. **Quota ledger:** Store usage in a private Appwrite database/table with server-side permissions. Record user ID, feature, plan, usage count, window start/end, request ID, outcome, and timestamps. Use atomic transactions/unique idempotency keys or equivalent concurrency control so parallel requests cannot exceed the quota.
4. **Provider adapter:** Keep Gemini calls server-side. Read the Gemini key from function secrets/environment variables. Select models by feature and configuration; do not assume that a model has a free image-generation tier.
5. **Response handling:** Reserve quota before expensive work; settle/refund reservation on definite provider failure. Prevent retries from charging twice. Return a clear quota-exhausted response with the next reset time.
6. **Admin controls:** Keep per-feature free limits, reset policy, model IDs, plan entitlements, and allowlisted admin identity in server-side configuration, not editable client JavaScript.

## Suggested initial entitlement configuration (not activated)
- Chat: free allowance to be decided separately.
- Image understanding: free allowance to be decided separately.
- Image edit: proposed 10 successful operations per account per rolling 24 hours; subject to actual Gemini model availability and provider cost.
- Image generation: separate allowance; do not assume it is free.
- Live Voice: separate entitlement and session-duration limit; Gemini Live requires its own secure ephemeral-token/session design and is not the same as browser speech recognition.

## Implementation sequence
1. Inspect and preserve the existing Appwrite chat Function source/configuration. Its deployed endpoint is referenced in rumin-ai.html; its source is not present in this repository search, so it must be located before changing or replacing it.
2. Repair and test Google OAuth. Existing PR #14 is only a client-side UI gate; it is not server-side authorization. Its latest Cloudflare PR build reported Failed / Not deployed.
3. Add backend session validation and private quota storage.
4. Add Gemini chat first, then image understanding, image generation/editing, and Live Voice as separate feature integrations.
5. Add abuse controls, request size limits, per-user and per-IP rate limits, audit logs, and privacy/retention rules.
6. Run automated tests for unauthenticated access, one-user quota isolation, parallel requests, reset boundary, provider 429/5xx, failed requests/refunds, and paid-plan entitlements.
7. Deploy only after Appwrite OAuth provider settings, function secrets, database permissions, and production tests are verified.

## Acceptance tests
- A signed-out visitor cannot call any AI backend endpoint, even by manually sending HTTP requests.
- Two Google accounts have independent quota ledgers.
- A user cannot bypass quota by changing browser storage, request fields, email, or user ID.
- Exactly the configured number of successful operations is allowed within the configured window; the next request is rejected with a server-calculated reset time.
- Concurrent requests cannot overspend the allowance.
- Provider failures and retries do not double-charge.
- APK download and customer upload remain usable while signed out.
- No API key, service key, or privileged Appwrite credential appears in HTML, JavaScript, source maps, or network responses.

## External setup still required
- Enable Google OAuth and configure allowed origins/redirect URLs in Appwrite.
- Locate the existing Appwrite Function source for the current chat endpoint.
- Add Gemini API key as a server-side function secret.
- Create/verify private usage-ledger database/table and permissions.
- Verify current Gemini model availability, free-tier eligibility, regional availability, and pricing before promising free image edits or voice sessions.

## Current verified repository findings (2026-12-11)
- Main page links to rumin-ai.html; APK and customer upload are separate public features.
- rumin-ai.html currently posts chat requests directly to the Appwrite endpoint https://starter-function-bs1o.nyc.appwrite.run.
- The current voice implementation uses browser Speech Recognition and Speech Synthesis, not Gemini Live.
- Open PR #14 adds Appwrite Google OAuth UI and client-side control disabling only. Its PR description explicitly says the backend function does not validate Appwrite JWTs and Gemini Live/image features are not implemented.
- Cloudflare's PR comment for commit 666da4f reports build Failed and deployment Not deployed.
- Repository search did not locate the deployed Appwrite Function source. Do not replace its endpoint or claim backend security until the actual function source/configuration is found.
