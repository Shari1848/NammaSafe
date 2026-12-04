# NammaSafe – 60% Feature Milestone

This package is based on the uploaded `NammaSafe-master` project snapshot (commit `c4d6f78`). It adds the following milestone features:

1. URL extraction and heuristic URL risk scoring are integrated into `ScamDetector`.
2. Sender analysis checks a locally maintained trusted-sender list and flags suspicious sender-ID patterns. This is a heuristic; Android SMS sender IDs are not cryptographically authenticated by this app.
3. Message preprocessing uses Unicode NFKC normalization, removes zero-width characters, normalizes whitespace, and applies English/Hindi keyword and phrase checks.
4. `ScamKnowledgeBase.kt` contains more than 50 offline scam-pattern entries. These patterns are indicators, not a machine-learning model or proof of fraud.
5. Hindi is added to language selection and to the main risk, notification, popup, explanation, reason, and voice-warning paths. English and Tamil remain available.
6. Notification actions are added: Ignore, Block sender, Delete alert, and Trust sender.

## Important action semantics

- **Block sender** adds the sender ID/number to NammaSafe's local block list. Future messages from that sender are still delivered by the carrier and remain in the phone's SMS app; NammaSafe simply suppresses its own alerts for that sender.
- **Delete alert** clears NammaSafe's locally saved last-alert record and dismisses the notification. It does not delete the SMS from the device inbox.
- **Trust sender** adds the sender string to a local trusted list. This is a user-maintained local preference, not carrier or bank verification. A spoofed sender ID may still appear trusted if the user adds it.
- **Ignore** dismisses the current notification only.

## Build instructions

1. Open the extracted project root in Android Studio.
2. Wait for Gradle Sync.
3. Select **Build > Make Project**.
4. If compilation succeeds, use **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

The container used to prepare this package did not have the project's Gradle distribution or Android SDK installed, and network access to `services.gradle.org` was unavailable. The pure Kotlin detection core was syntax-compiled separately, and the manifest XML was parsed. A complete Android Gradle build still needs to be confirmed in Android Studio.

## Scope limitations

- URL analysis is heuristic and offline. It does not query reputation feeds, perform DNS checks, or prove that a URL is malicious.
- Sender verification is local/heuristic, not cryptographic or telecom-verified.
- The offline knowledge base is a phrase-pattern catalogue, not a trained classifier.
- Hindi support covers the main application labels, detection explanations, notification text, popup text, reasons supported by the translation map, and TTS warning text. Some less frequently used descriptive text may remain English/Tamil.
- The Android platform restricts third-party apps from silently deleting SMS messages or universally blocking senders. Those operations are intentionally not misrepresented as system-level SMS actions.
