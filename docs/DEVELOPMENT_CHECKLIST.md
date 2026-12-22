# Implementation checklist

The [discussion map](TOS_DISCUSSIONS.md) tracks 20 General Education and 26 Elementary Professional Education examples. Educator review of topic alignment, examples and bilingual answers remains open.

| Phase | Implemented | Still open |
| --- | --- | --- |
| 1. Foundation | Android project, pinned Gradle catalog, Hilt, Compose navigation, English and Filipino resources, persistent system/light/dark themes, and CI workflow | Physical device and TalkBack verification |
| 2. Auth and onboarding | Guest onboarding, email-code sign-up and recovery, sign-in/sign-out, Keystore session storage, and owner-scoped study profile sync | Hosted Auth and email delivery verification with two disposable test accounts |
| 3. Curriculum and bank | Versioned catalog with 20 initial study profiles, PRC references, draft and published question schema, private answer-key storage | Full Table of Specifications dataset, editorial review, verified content and in-app catalog |
| 4. Practice and mocks | Offline subject and lesson practice, quick samples, explanations, repeated sets, latest answers and mistake retries using local Room history | Server-scored practice, timed mocks, bookmarks and account sync |
| 5. Adaptive and analytics | Sample flashcards with due dates, local practice progress, study goal and target-date countdown | Verified mastery, diagnostic selection, readiness and full study planner |
| 6. AI | Authenticated gateway v1, live Taglish response, quota reservation, Android single-question tutor in three languages, four recent exchanges in memory, TOS prompts and offline examples | Contextual follow-ups, quiz generation and moderation |
| 7. PDF and RAG | Android PDF picker with external viewer handoff, document ownership and keyword search with page references | Private PDF ingestion and storage, in-app viewer, extraction, consent, AI citations and semantic retrieval |
| 8. Admin and sync | Server-side roles, version-bound reviewer approval, idempotent bookmark operations and tombstones | Admin UI, entitlements, Android WorkManager queue and account deletion |
| 9. Testing and release | Debug APK workflow, Android 17 emulator tests, [beta packaging](BETA_RELEASE.md), hosted login and AI smoke checks | Physical device runs, performance measurements, email delivery, cross-account tests and educator review |

Phase 3 now includes a bilingual offline guide with four GenEd and two Elementary ProfEd examples. See [Curriculum sources](CURRICULUM_SOURCES.md) for the mappings and outstanding review before publication.

The sample bank now supplies 12 bilingual flashcards and questions. Both mixed and topic sessions save the ordered item keys. The four original keys and answers remain unchanged. Pending educator review, all attempts stay local and outside verified scoring.

Sample bank v2 debug APK SHA-256 is `7c6161dc3a41a2134caaeb3a749a5c2ee039c647adcb7b7f72648085dd02b4a2`. Both APKs built, 12 unit tests and five simulated gateway tests passed. Direct API 37 instrumentation passed six tests with the hosted account test skipped. All four Compose tests passed again with the Filipino app locale. Lint reported zero errors and 14 warnings, including two new fraction typography suggestions. No hosted or cross-account database checks ran for this local change.

## Migration and rollback notes

### 0.2.0-alpha.1 · ProfEd classroom decisions

The subsequent local build adds four [worked scenarios](CURRICULUM_SOURCES.md) under the offline review guide. No attempts or database changes are involved. Remove the scenario calls and their resources together to withdraw this material. Updated debug APK SHA-256 is `33b15324784b9186ee9e6d05f710dbcf5a20daadb758553f4c5b969b424cedbf`. Both debug APKs built. Eighteen unit tests, 12 API 37 tests and five simulated gateway tests passed. The new guide test also passed in Filipino. The hosted account test skipped. Lint reported zero errors and 21 warnings. Educator review and hosted database checks remain pending.

Debug APK SHA-256 is `4da27478b239f1ff78fee22fe948757ecc3f9a6aad4f7f1a29a3be0e7ee6c359`. Both APKs built. Eighteen unit tests, eleven API 37 emulator tests and five simulated gateway tests passed. Both classroom tests passed again in Filipino. Lint reported zero errors and 21 warnings, including a plural suggestion for the score. The hosted account test skipped. Cross-account database checks, physical device testing and educator review remain pending.

Two independent rounds add 20 bilingual offline questions to Study. Each round has three concept checks, three principle identification cases and four teaching decisions. See the [pilot](CONTENT_PILOT.md) and [editorial sheet](../content/validation-reports/classroom-v1-draft.csv). The links to Elementary ProfEd outcomes are proposed for review. These drafts are excluded from verified scoring.

Room schema 1 is unchanged. A versioned run prefix separates each round from general practice and mistake retries. The latest run with a checked answer supplies its resume point and result. Repeating a round uses a new ID. Reopening a result writes no attempt. Old sample and drill keys are unchanged. To withdraw the feature, hide its Study entry and retain key decoding and stored attempts. No backend migration or deployment is needed.

### Subject lessons and repeat review

Study groups the existing 500 questions into 15 subjects and 25 bilingual mini-lessons. Learners can practice one lesson, repeat a finished set or answer all lessons in a subject. All sets are unverified. The separate LEPT guide still has six short topics.

The review query reads the latest insertion for each versioned question key on this device. Correcting a mistake removes it from the retry list. Progress retains all submitted attempts. Quick samples appear in the overall review. Subject review includes only drills from that subject. Room schema 1 and the backend are unchanged. Rollback can restore the previous Study UI without deleting any attempts.

The subject review debug APK SHA-256 is `d0c1baa906fb7823224bca85ee66b0d3dae812026880e70a77514d8730e45708`. Both debug APKs built. Sixteen Android unit tests, nine API 37 emulator tests and five simulated gateway tests passed. The hosted account test skipped. The six Compose tests also passed with the Filipino locale. Lint reported zero errors and 20 warnings. Physical device, TalkBack and hosted cross-account checks remain pending.

### Phase 3 practice bank v1

The [practice bank](DRILL_BANK.md) adds 500 unverified drills in 25 offline sets. The [editorial CSV](../content/validation-reports/drills-v1-draft.csv) contains the Android export with a background reference URL added per row. All 500 IDs are distinct and pending. Keep reviewer notes in a separate working copy. No database migration is needed.

Both debug APKs built. The app SHA-256 is `72e6276cff7720fc76efe267a50cf1d8d39aff235f2d26365be48f6babd2c338`. Fourteen unit tests and five simulated gateway tests passed. API 37 direct instrumentation passed eight tests and skipped the hosted account check. All five Compose tests passed again in Filipino. Lint found zero errors and 19 warnings including five new plural suggestions for numeric prompts. Hosted Supabase, cross-account pgTAP and physical device checks remain pending.

### Database changes

Room schema 1 is exported under `app/schemas`. Preserve guest practice history with forward migrations. The Supabase migrations are ordered from profiles through review and sync. Apply and verify them first in a disposable hosted test project. Fix deployed migrations with a forward migration and restore data from a verified backup if needed.

## Local verification

The Android build produced both debug APKs. Seven unit tests and three Android 17 emulator tests passed. Android lint reported zero errors and 21 warnings. The Node.js gateway suite passed five tests with simulated authentication, quotas, and inference. Five migrations and 24 SQL assertions passed against embedded PostgreSQL with a simulated Supabase Auth context. Full Supabase verification will use the hosted test project.

The initial offline prototype APK SHA-256 was `aa95197ade84d99bedb6f1fe053f4bd533fa9792c2d395be9f63c9115909e592`.

## Account milestone

The Android app accepts an HTTPS Supabase URL and a publishable key at build time. It stays usable in guest mode when these settings are absent. The account profile is loaded from Supabase after sign-in. Failed online saves can be retried from the editor. Guest preferences stay separate and no offline account writes are queued.

Migration `20261203000600_account_study_profile.sql` adds two authenticated functions. Both run with the caller’s permissions and derive ownership from `auth.uid()`. They leave existing account and guest data intact. If a rollback is needed, withdraw the account-enabled build before reverting those functions in a forward migration. Keep the study preferences table and its data.

Embedded PostgreSQL applied all six migrations and passed seven account profile assertions with simulated Auth roles. Docker-based checks were stopped at the user’s request. The hosted email-code and account integration tests remain pending.

The HTTPS-only debug build passed 9 Android unit tests and 4 emulator tests, including the Keystore check. The live account test was skipped because no hosted test project was configured. Android lint reported 0 errors, 24 warnings. The existing tutor gateway suite passed five simulated-service tests.

Account milestone debug APK SHA-256 was f5429cc2fc9f051b0d1b3050ed08432338bbc967ed766e90c12423718c71c660.

## Review guide v1 verification

Debug APK SHA-256 is `93c08e5530cb1aa635cc9c2838b3c6f9e0439bcd8746e541b329e70a6c88424b`. Both debug APKs built. Nine unit tests and five simulated gateway tests passed. Lint reported zero errors and 12 warnings, including fraction typography in the two guide translations. Slash notation matches the existing sample practice.

Gradle could not resolve the offline UTP additional-output plugin. Direct ADB instrumentation on API 37 passed five tests including guide navigation. The live account test skipped because hosted test configuration was absent. Cross-account pgTAP tests were not rerun without a disposable Supabase environment. External browser downloads and TalkBack still need device checks.
