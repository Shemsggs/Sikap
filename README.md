# SIKAP — AI-Powered LET Reviewer

**Magsikap ngayon. Magturo bukas.**

Smart Intelligent Knowledge Assessment and Preparation.
Native Android LET/LEPT reviewer.

See the [beta installation and privacy notes](docs/BETA_RELEASE.md) before joining the [GitHub prerelease](https://github.com/Shemsggs/Sikap/releases/tag/v0.5.0-beta.1).

## Run locally

Open this folder in Android Studio with JDK 17, SDK Platform 37.0, and Android SDK Build Tools 36.0.0. The minimum device version is Android 8.0 (API 26). Set `ANDROID_HOME` or let Android Studio create the ignored `local.properties` file.

Run the debug build, unit tests, and Android lint from PowerShell:

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug assembleDebugAndroidTest
```

On Linux or macOS, use `bash ./gradlew` with the same tasks. With an emulator or device attached, run `connectedDebugAndroidTest`. The APK for local installation is `app/build/outputs/apk/debug/app-debug.apk`.

Guest mode supports study-profile setup, offline sample practice, flashcards, local progress, theme settings, and opening PDFs in an installed viewer. Sample questions are excluded from verified mastery.

## AI tutor

Open AI or choose **Ask the AI tutor** from a TOS discussion. Guests and unconfigured builds can read a local lesson example and edit a suggested question. This preview requires no network and does not run a model. Choose English, Filipino or Taglish for online replies. Each send is independent. Only the edited question, language and a request ID accompany the authenticated call. PDFs, answers and earlier turns stay out of the request.

Online answers require a configured Supabase build, sign-in, the quota migration, and a provisioned ai-chat Edge Function with the secrets below. The app keeps up to four unverified exchanges in memory. Clearing the tutor, signing out or ending the app process removes them. The server can count an accepted request even when the provider times out. Re-sending creates a new request. No new migration is needed. To roll back the client, restore the prior build without changing the gateway or quota data.

In Study, open **Lessons by subject** for 10 General Education and five Elementary Professional Education subjects. Explore [46 draft discussions mapped to the 2025 TOS](docs/TOS_DISCUSSIONS.md) offline in English or Filipino. Each includes an example and a self-check with a hidden answer. The 25 practice sets cover selected topics with 20 questions each. You can repeat any finished set. The original 12-question practice, flashcards and six-topic LEPT guide remain available.

For a shorter session, open **Study → ProfEd • Classroom decisions**. Pick one of two 10-question rounds. Check an answer to save it on the device. Return to the round to continue at the first unanswered question or review a finished round. The latest round score stays available until you submit the first answer of a repeat.

Open **Review my answers** from Study for all saved answers or from a subject for its drills and related classroom cases. Each question shows your latest choice on this device. Reading explanations again leaves progress unchanged. Practicing mistakes records new attempts and removes corrected questions from the mistakes list. The original attempts still count in local history.

English and Filipino prompts and explanations work offline. Language exercises retain the language being studied. Source links need internet access. All drills await educator review. See [coverage and review instructions](docs/DRILL_BANK.md).

## Enable accounts with hosted Supabase

SIKAP uses hosted Supabase for account features. Start with a hosted test project. Apply the SQL files in `supabase/migrations` in filename order, enable email confirmation, and install the six-digit confirmation and recovery templates in `supabase/templates`. Keep the Android build pointed at the test project while verifying sign-in, email delivery, and study profile sync.

For Android Studio, add `SIKAP_SUPABASE_URL` and `SIKAP_SUPABASE_PUBLISHABLE_KEY` as unquoted `NAME=value` lines in the ignored root `local.properties` file. Rebuild after changes. Both settings are embedded in the APK, so use only the public client key. Remove both lines to undo local configuration.

For shell or CI builds, setting either environment variable overrides the entire local pair. Supply both together. Without a configured pair the app runs in guest mode.

```powershell
$env:SIKAP_SUPABASE_URL = "https://<project-ref>.supabase.co"
$env:SIKAP_SUPABASE_PUBLISHABLE_KEY = "<publishable key>"
.\gradlew.bat assembleDebug
```

Open Profile to create an account, sign in, or reset your password. Confirmation and recovery codes arrive by email. Guest settings remain on the device. Account settings load from Supabase on sign-in, and an online save updates the account.

## Run backend checks

Node.js 24 can run the tutor gateway tests against simulated services:

```text
node --test supabase/functions/ai-chat/*.test.mjs
```

The pgTAP files in `supabase/tests/database` cover account isolation and the server workflows. Run them only in a disposable database with the Supabase schemas and roles. The Android suite includes an encrypted session-storage test that can run with guest-mode configuration.

The tutor gateway reads `NVIDIA_API_KEY`, `NVIDIA_MODEL`, `AI_TUTOR_DAILY_LIMIT`, and `AI_TUTOR_MONTHLY_LIMIT` from the Edge Function environment once provisioned. Limits count accepted requests in UTC. Reused request IDs are rejected before inference. Keep service-role and provider credentials in backend secrets.

### SIKAP production deployment on 2026-12-22

The first ai-chat deployment uses JWT verification. The CLI reported ACTIVE and an unsigned POST returned HTTP 401. Quota RLS is on. Only the backend service role among the three API roles can execute the quota RPC. A subsequent beta smoke test with a temporary confirmed account verified password login, profile retrieval, a Taglish response through NVIDIA and sign-out. The temporary account was deleted. Email delivery and cross-account behavior remain unverified.

The project received migrations 20261203000100, 20261203000200 (private schema prerequisite), 20261203000300 and 20261203000600. Document search and bookmark sync remain pending. Before a separately authorized deployment of those older files, review the migration history and run a dry run with `--include-all` against the intended project.

For rollback of v1, disable access by removing just the ai-chat function after operational approval. Preserve the applied migrations, quota records and profiles. Use a reviewed forward migration for any database correction.

Read `AGENTS.md` and `docs/BLUEPRINT.md` for the project contract and `docs/DEVELOPMENT_CHECKLIST.md` for milestone status.
