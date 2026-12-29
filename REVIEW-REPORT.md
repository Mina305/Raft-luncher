# RaftLauncher — Stage 4 handoff review

## Present in this package

- SAF game-folder selection and persisted read permission checks.
- Recursive detection requiring `Raft.exe`, `UnityPlayer.dll`, and `Raft_Data` in the same directory.
- PE header check for x86-64 `Raft.exe`.
- Container reuse/creation through Winlator `ContainerManager`.
- Game-file copy into the container's `C:\Raft` directory with free-space preflight and byte-count verification.
- `.desktop` shortcut generation and explicit launch intent to Winlator's `XServerDisplayActivity`.
- GitHub Actions workflow that fetches the pinned Winlator source, checks required APIs, applies the integration patch, builds the APK, and inspects the result.

## Changes made in this handoff

- Removed the old generic root `build.yml`. It built the small placeholder project rather than the integrated Winlator engine APK and could produce a misleading non-engine artifact.
- Made the engine workflow run on pushes to `main`/`master` as well as manual dispatch.
- Added explicit Android SDK setup, bounded build time, strict shell checks, patch verification, APK existence/size checks, SHA-256 recording, and artifact retention.
- Added repository setup/build instructions and explicit runtime-test limitations.

## Checks completed locally

- ZIP archive integrity checked successfully before extraction.
- Project tree and integration source reviewed.
- `engine/patch.py` Python syntax checked.
- `engine/patch.py` executed against a temporary mock Winlator manifest; launcher intent replacement, upstream activity resolution, Java source placement, and icon copy all passed.
- Workflow static checks passed for Android SDK setup, Gradle build invocation, and required APK artifact handling.
- Final ZIP archive integrity check passed.
- The actual Gradle build was not run locally because this environment has no Gradle installation and no Android SDK configured.
- GitHub Actions has not been run because this package is not connected to the user's GitHub repository.
- APK installation, Winlator RootFS initialization, Windows EXE smoke test, and Raft gameplay test remain unverified.

## Required device tests after APK build

1. Install APK and complete Winlator's first-run system-file installation.
2. Confirm the launcher opens and the device reports ARM64.
3. Select the actual Raft installation folder and confirm all three required game items are detected in the same directory.
4. Create/reuse a container and verify a harmless Windows test application starts before attempting Raft.
5. Attempt Raft and capture the launcher log plus Winlator log if it fails.

A successful APK build is not evidence of successful Windows execution or successful Raft gameplay.
