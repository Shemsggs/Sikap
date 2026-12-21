# SIKAP — AI-Powered LET Reviewer

**Magsikap ngayon. Magturo bukas.**

Smart Intelligent Knowledge Assessment and Preparation.
Native Android LET/LEPT reviewer.

## Run locally

Open this folder in Android Studio with JDK 17, SDK Platform 37.0, and Android SDK Build Tools 36.0.0. The minimum device version is Android 8.0 (API 26). Set `ANDROID_HOME` or let Android Studio create the ignored `local.properties` file.

Run the debug build, unit tests, and Android lint from PowerShell:

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug assembleDebugAndroidTest
```

On Linux or macOS, use `bash ./gradlew` with the same tasks. With an emulator or device attached, run `connectedDebugAndroidTest`. The APK for local installation is `app/build/outputs/apk/debug/app-debug.apk`.

Guest mode supports study-profile setup, offline sample practice, flashcards, local progress, theme settings, and opening PDFs in an installed viewer. Sample questions are excluded from verified mastery. The NVIDIA API setup is deferred.

In Study, open **Lessons by subject** for 10 General Education and five Elementary Professional Education subjects. Read the 25 short lessons offline, try 20 questions per lesson or practice the whole subject. You can repeat any finished set. The original 12-question practice, flashcards and six-topic LEPT guide remain available.

Open **Review my answers** from Study for all saved answers or from a subject for its drills. Each question shows your latest choice on this device. Reading explanations again leaves progress unchanged. Practicing mistakes records new attempts and removes corrected questions from the mistakes list. The original attempts still count in local history.

English and Filipino prompts and explanations work offline. Language exercises retain the language being studied. Source links need internet access. All drills await educator review. See [coverage and review instructions](docs/DRILL_BANK.md).

## Enable accounts with hosted Supabase

SIKAP uses hosted Supabase for account features. Start with a hosted test project. Apply the SQL files in `supabase/migrations` in filename order, enable email confirmation, and install the six-digit confirmation and recovery templates in `supabase/templates`. Keep the Android build pointed at the test project while verifying sign-in, email delivery, and study profile sync.

Set the hosted project’s HTTPS URL and publishable key in the shell or CI environment used to build the app. The app can build and run in guest mode without these settings.

```powershell
$env:SIKAP_SUPABASE_URL = "https://<project-ref>.supabase.co"
$env:SIKAP_SUPABASE_PUBLISHABLE_KEY = "<publishable key>"
.\gradlew.bat assembleDebug
```

Open Profile to create an account, sign in, or reset your password. Confirmation and recovery codes arrive by email. Guest settings remain on the device. Account settings load from Supabase on sign-in, and an online save updates the account.

## Run backend checks

Node.js 24 can run the tutor gateway tests against simulated services:

```text
node --test supabase/functions/ai-chat/gateway.test.mjs
```

The pgTAP files in `supabase/tests/database` cover account isolation and the server workflows. Run them only in a disposable database with the Supabase schemas and roles. The Android suite includes an encrypted session-storage test that can run with guest-mode configuration.

The tutor gateway reads `NVIDIA_API_KEY`, `NVIDIA_MODEL`, `AI_TUTOR_DAILY_LIMIT`, and `AI_TUTOR_MONTHLY_LIMIT` from the Edge Function environment once provisioned. Limits count accepted requests in UTC. Reused request IDs are rejected before inference. Keep service-role and provider credentials in backend secrets.

Read `AGENTS.md` and `docs/BLUEPRINT.md` for the project contract and `docs/DEVELOPMENT_CHECKLIST.md` for milestone status.
