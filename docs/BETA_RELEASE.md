# SIKAP 0.5.0-beta.1

This GitHub prerelease targets Android 8.0 and later. Download the APK from the release page. The beta package is `com.sikap.reviewer.beta` and uses the navy and gold S icon. The old debug-signed alpha can remain installed. The beta has separate local storage, so offline practice history stays with the alpha.

## First session

1. Open Study and select a subject. You can review examples without signing in.
2. Open Profile to sign in with a confirmed account. If a confirmation email contains a link, confirm in the browser and return to Sign in. For a six-digit code, use Confirm in the app.
3. Open AI, or ask the tutor from a lesson. Choose a language, edit the question and send. Each request is independent and requires internet.

The tutor sends the question through Supabase to NVIDIA. Leave out names, student records, passwords and private material. Replies are unverified. Compare them with the linked readings. The app holds up to four exchanges in memory. It does not send previous questions, answers or local PDF files with the request. The service tracks request IDs and timestamps for usage limits.

## Release maintenance

Build `assembleRelease` with the public Supabase settings from the README. The release build must use the same external beta signing certificate for every update. Keep the signing key and its password private and back them up securely outside Git. Verify the APK with Android Build Tools apksigner and publish its SHA-256 checksum. Do not publish the unsigned Gradle output.

If the beta has a serious problem, withdraw the prerelease and publish a corrected APK with a higher version code signed by the same key. Do not uninstall the beta to roll back if local practice history needs to be retained. No database schema change is required for the logo or beta package.
