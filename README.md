# Academic Graph Lab

Offline-first Android app for mathematics, physics and learning — a professional scientific instrument: accuracy first, explicit result status, no faked results.

**Status: Stage A foundation.** Engine contracts, architecture documents, core units/validation infrastructure and a verified clean build. Functional engines (parser, graphing, physics) are implemented stage by stage — see `IMPLEMENTATION_ROADMAP.md`. The app currently shows a Home screen with honest "not implemented yet" placeholders naming each planned stage.

## Source of truth

Read these before making changes (blueprint governance rules):

`MASTER_SPECIFICATION.md` · `ARCHITECTURE.md` · `MATHEMATICS_ENGINE.md` · `PHYSICS_ENGINE.md` · `RENDERING_SPECIFICATION.md` · `CURRICULUM_SYSTEM.md` · `DATABASE_SCHEMA.md` · `VALIDATION_AND_TESTING.md` · `IMPLEMENTATION_ROADMAP.md` · `DECISION_LOG.md` · `CHANGELOG.md` · `docs/DEPENDENCY_AUDIT.md`

## Build

Verified baseline (D-001): **JDK 17, Gradle 8.9, AGP 8.7.3, Kotlin 2.0.21, Compose BOM 2024.12.01, compile/target SDK 35, minSdk 24.**

The Gradle wrapper JAR is committed alongside the wrapper scripts and properties. No wrapper regeneration step is required.

```bash
./gradlew assembleDebug          # APK: app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest      # foundation golden cases
./gradlew connectedDebugAndroidTest   # UI tests — requires a device/emulator
```

## Continuous integration and releases

Every push to `main`, pull request, or manual workflow run executes unit tests and a debug APK build. The debug APK is uploaded as a downloadable Actions artifact.

Signed releases are deliberately separate and run only when a version tag matching `v*` is pushed (for example, `v0.1.1`). Configure the four Actions secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD` before publishing a release. Ordinary CI never requires release-signing secrets.

## Hard rules (short form)

- Computation independent of UI; rendering never alters scientific results.
- User expression text is parsed to an AST, never executed as code.
- No expensive work on the main thread. No INTERNET permission in the core app.
- Never label approximate/unresolved results as exact. Unsupported features say so.
- No dependency without an audited need; no stage without an approved plan and evidence.

## License

Code license to be decided by the repository owner before public distribution (tracked in `DECISION_LOG.md` as part of release governance). Third-party curriculum content is gated on licensing review (D-008).
