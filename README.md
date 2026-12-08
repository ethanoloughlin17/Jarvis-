# J.A.R.V.I.S. V2.0 — Android starter project

A free, local-first Android assistant foundation. This is source code, not a prebuilt or tested APK.

## Included
- Dark JARVIS-inspired dashboard
- Speech input using Android SpeechRecognizer (device speech service; may use network depending on provider)
- Spoken replies using Android TextToSpeech
- Local notes stored on-device with SharedPreferences
- Time, date and battery commands
- Web search through the installed browser
- Launch selected installed apps
- Basic arithmetic and engineering formula prompts

## Requirements
- Android Studio (free)
- JDK 17 (Android Studio includes a compatible runtime)
- Android SDK Platform 35
- Android phone running Android 8.0 or newer for installation
- Internet is only needed for web search and may be used by the phone's speech recognition provider

## Build an APK
1. Download and unzip this project.
2. Install Android Studio from https://developer.android.com/studio
3. Open Android Studio and choose **Open**.
4. Select the `JARVIS_V2_Android` folder (the folder containing `settings.gradle.kts`).
5. Allow Android Studio to download the Android Gradle Plugin and SDK components.
6. If prompted, install Android SDK Platform 35 and use JDK 17.
7. Wait for Gradle Sync to finish. Resolve any SDK installation prompt using the SDK Manager.
8. Connect your Android phone by USB, enable Developer options and USB debugging, then press Run; or build an APK using **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
9. Android Studio shows a link to the generated APK. The usual debug APK path is `app/build/outputs/apk/debug/app-debug.apk`.
10. Copy the APK to your phone, open it, and allow installation from that file manager when Android asks. Only install APKs you built or trust.

## Publish for free (shareable download)
You do not need Google Play to distribute a personal APK.
1. Create a free account at https://github.com
2. Create a new **public** repository named `jarvis-android`.
3. Upload the project source files (not the `.gradle` or `build` folders).
4. Commit the files.
5. Open the repository's **Releases** section and choose **Create a new release**.
6. Add a tag such as `v2.0.0`, title it `JARVIS V2.0`, and attach your `app-debug.apk` from the build output. For wider distribution, create a signed release APK using **Build > Generate Signed Bundle / APK > APK** and keep the signing key private and backed up.
7. Publish the release. Share the GitHub Release page link; users can download the APK there.

GitHub hosting/source and release downloads can be free. Google Play distribution is optional and is not free because it requires a developer registration fee. Never upload your private signing keystore or passwords to GitHub.

## Example commands
- "What time is it?"
- "What's my battery level?"
- "Search the web for Autodesk Inventor"
- "Open YouTube"
- "Remember my hoverboard uses a front hub motor"
- "What do you remember?"
- "Calculate 12 times 4"
- "Engineering formulas"
- "Help"

## Important limitations
- This version is a working foundation, not a film-equivalent autonomous AI.
- The Android speech recognition service may send audio to its provider; it is not guaranteed offline. Android's SpeechRecognizer is not intended for continuous always-on listening. See the official API documentation.
- No background hotword listener is included in this starter. Android restricts microphone/background execution; a robust always-on wake word requires a separately designed, user-visible foreground service and careful battery/privacy handling.
- Phone settings and third-party app control are restricted by Android permissions and app APIs.
- No camera face recognition, CCTV monitoring, AI model, remote desktop control or Inventor automation is implemented yet.
- No API keys or paid services are required by this starter.


## Build the APK using GitHub Actions (no computer required after upload)
This project includes `.github/workflows/build-apk.yml`.
1. Upload the extracted project files to a GitHub repository's `main` branch.
2. Open the repository's **Actions** tab.
3. Select **Build JARVIS APK** and press **Run workflow** (or wait for the automatic build after pushing).
4. Open the completed green workflow run.
5. Scroll to **Artifacts** and download `JARVIS-V2-debug-APK`.
6. Extract the downloaded artifact ZIP to obtain `app-debug.apk`.
7. Transfer the APK to your Android phone and install it. Android may ask you to allow your browser or file manager to install unknown apps.

The workflow compiles the source in GitHub-hosted runners. GitHub Actions usage limits and policies apply; public repositories have free standard runner usage. For a permanent public download page, attach the APK to a GitHub Release after building it. See GitHub's official release guide.
