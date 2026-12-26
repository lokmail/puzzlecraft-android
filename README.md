# PuzzleCraft Android 1.0.1

PuzzleCraft is a standalone Kotlin WebView client based on the supplied MC3JS Android project. It opens [the PuzzleCraft chess site](http://43.136.73.210/public/chess/) directly. It does not include or modify website code, server data, or MC3JS. The dedicated app ID is `com.puzzlecraft.client`; this app has its own WebView cookies and storage, so sign in again if needed.

## Android 8.0 compatibility patch

Removed the API 27-only navigation bar attribute from the base theme. The minimum SDK remains API 26 (Android 8.0). Android Lint remains enabled. Run the fresh GitHub Actions build, then verify installation and puzzle play on an Android 8.0 device with its available WebView provider.

## Behavior

- Requests upright portrait in the Android manifest and keeps normal system bars visible. Some devices or windowing modes can override app orientation; test the actual devices you intend to use.
- Shows an ivory chess King as the launcher icon and startup mark. There is no artificial splash delay.
- Uses the Android WebView provider, not the default browser. An internet connection is required. Android Back goes through WebView history before offering to exit. Failed page loads offer Retry, which reopens the start page.
- Only the configured IP can use cleartext HTTP. Top-level page navigation stays on that IP over HTTP/HTTPS on the default ports; HTTPS certificate errors retain Android's default cancellation behavior. The HTTP exception does not encrypt traffic. Do not send sensitive credentials over HTTP on an untrusted network.

## Build on GitHub from Windows VS Code

1. Rename `PuzzleCraft_Android_v1.0.1_Source.html` to `PuzzleCraft_Android_v1.0.1_Source.zip`. It is a ZIP renamed for delivery, not an HTML page or an installable APK.
2. Extract the ZIP to a new folder. Open the folder containing `settings.gradle.kts` in VS Code.
3. Create a new, empty **private** GitHub repository named `puzzlecraft-android`. Do not initialize the repository with a README, license or .gitignore. Keep it separate from the MC3JS repository. Authenticate with GitHub if prompted.
4. In the VS Code PowerShell terminal run, after replacing `YOUR_GITHUB_USERNAME` (or the owner if different):

```powershell
git init -b main
git add --all
git commit -m "Initial PuzzleCraft Android app"
git remote add origin "https://github.com/YOUR_GITHUB_USERNAME/puzzlecraft-android.git"
git push -u origin main
```

5. In GitHub, go to **Actions > Build PuzzleCraft APK**. Open the successful run and download the `PuzzleCraft_Android_v1.0.1_debug` artifact. Extract `PuzzleCraft_Android_v1.0.1_debug.apk` and `SHA256SUMS.txt` from that artifact ZIP. Install the APK on Android, allowing installation from the app opening it only if prompted. This is a debug build for testing, not a Play Store release.

The workflow uses JDK 17, Gradle 8.9, Android Gradle Plugin 8.7.3, Kotlin 2.0.21, compile/target API 35, and minimum API 26 (Android 8.0). It also runs Android lint. No local Android SDK is required to push the project. To check the downloaded APK on Windows, run `Get-FileHash .\PuzzleCraft_Android_v1.0.1_debug.apk -Algorithm SHA256` and compare with `SHA256SUMS.txt`.

**Updating an installed copy:** Fresh GitHub runners may generate different debug signing keys. If Android rejects a later build as an update, do not uninstall before checking whether you need any local app data. For repeated in-place updates, set up a persistent signing key stored outside the repository, using GitHub Actions secrets if building in CI. Never commit the keystore or passwords.

## Update an existing repository

Extract this version into a separate folder. Copy the following four files into the corresponding paths in your existing PuzzleCraft repository (including the hidden `.github` folder). In VS Code PowerShell, run from that repository root:

```powershell
git add -- app/src/main/res/values/styles.xml app/build.gradle.kts .github/workflows/build-apk.yml README.md
git diff --cached --stat
git commit -m "Fix Android 8.0 compatibility in PuzzleCraft 1.0.1"
git push
```

## First device test

- Confirm both MC3JS and PuzzleCraft can be installed at the same time and that the King icon and splash appear.
- Turn on auto-rotate, launch PuzzleCraft with the phone held sideways, and confirm that the app stays upright. Repeat on your tablet if you use one.
- Confirm sign-in if used, play one puzzle to completion, background and resume the app, and test Android Back.
- Turn off Wi-Fi and mobile data, launch the app, then reconnect and tap Retry. Confirm that the chess site reloads.

## Sources

Visual in this file was generated with Microsoft Copilot.
