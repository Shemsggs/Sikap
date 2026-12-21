# SIKAP — repository instructions

## Project contract
Native Android; Kotlin, Jetpack Compose, Material 3, MVVM/Clean Architecture, Room, Supabase, NVIDIA API. Online-first with bounded offline cache. English, Filipino and Taglish tutor; light/dark/system themes; Elementary and Secondary with configurable degree and specialization profiles. Freemium-ready, no live billing in initial beta.

## Working rules
- Read the approved blueprint and existing repository before modifying anything. Planning-only requests prohibit implementation. Do one approved milestone at a time; avoid unrelated changes.
- Use Gradle version catalog and pinned compatible dependencies. Keep domain pure Kotlin, UI state immutable, repositories behind interfaces, I/O off main thread. Use Hilt, StateFlow, coroutines, WorkManager and Room migrations. Never destructive-migrate user data.
- All UI screens require loading, empty, error and offline handling; support accessibility and light/dark theme. No hardcoded UI strings; localize resources.
- Supabase is authoritative; use RLS, scoped queries, server-side roles and entitlements. Store NVIDIA API keys and Supabase service-role keys only in backend secrets. Never commit secrets, signing keys, personal data or private reviewer text. Use HTTPS and secure token storage.
- Version curriculum profiles with official references and effective dates. Do not guess official weights, timing or eligibility. Require human editorial approval for verified questions. Label unverified AI practice and exclude it from verified scoring/mastery.
- AI requests go through authenticated Edge Functions; enforce atomic quotas and request limits; validate outputs, scope retrieval by owner, and reject document prompt injection. Do not fabricate citations. Never mix private PDFs into shared knowledge.
- Use idempotent offline operations, append-only attempts, server scoring and tombstones. Do not expose online mock answer keys prior to submission. Separate offline practice from online mock scoring.
- Tests: run available Gradle unit tests, lint, debug assembly, Compose instrumentation where available, backend tests and RLS cross-account tests. Do not claim tests passed unless executed. Document any unavailable prerequisites.
- No release signing, remote deployment, paid infrastructure or production changes without explicit authorization. Keep migration and rollback notes.

## Definition of done
Acceptance criteria met, relevant tests executed or limitations recorded, no credentials in diff, docs/checklist updated, user-visible error states handled, and changes summarized with risks.
