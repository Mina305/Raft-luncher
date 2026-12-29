# RaftLauncher

Android launcher integration for the Winlator engine. This project does **not** contain the Raft game files. Select a legally obtained Raft installation folder from the Android file picker after installing the APK.

## Build the engine APK

The project uses the Winlator Android source at the pinned upstream revision `d8a1a25` and applies `engine/patch.py` during the GitHub Actions build. The launcher is integrated into Winlator's existing Android application so it can use the real Wine/Box64 engine and container implementation.

1. Create a new GitHub repository and upload the contents of this folder to its `main` branch.
2. Open the repository's **Actions** tab.
3. Run **Build RaftLauncher Engine APK**, or push a commit to `main`.
4. When the run finishes successfully, open its Artifacts section and download `RaftLauncher-engine-apk`.
5. Install the APK on an ARM64 Android device. On first launch, open Winlator engine settings and allow its initial system-file installation to finish.
6. Select the folder containing `Raft.exe`, `UnityPlayer.dll`, and `Raft_Data`, then run the launcher checks before attempting the game.

## What a successful build means

A green workflow means that the pinned engine source passed the workflow's interface checks, the integration patch applied, Gradle produced an APK, and the APK passed basic package/manifest/ARM64 checks. It does **not** prove that the game launches, that a particular phone has enough memory or graphics support, or that Raft reaches gameplay. Those require installation and runtime tests on the target device.

## Important limitations

- The launcher currently copies the selected game folder into the container's `C:\Raft` directory. Large game installations need substantial free storage.
- The first launch requires Winlator's RootFS/system files to finish installing.
- Runtime compatibility and performance depend on the phone, drivers, graphics settings, and the exact Raft build.
- Keep the upstream Winlator and bundled component licenses with any redistribution. The engine source is LGPL-2.1; third-party components retain their own licenses.

## Project files

- `engine/RaftActivity.java` — launcher activity integrated into Winlator.
- `engine/patch.py` — applies the launcher and manifest changes to the pinned Winlator source.
- `.github/workflows/build-engine.yml` — reproducible GitHub Actions build and APK checks.
- `REVIEW-REPORT.md` — review and test status.
- `SOURCES.md` — upstream and third-party attribution.
