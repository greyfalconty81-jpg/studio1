# GREYFALCON DESIGN — Android repository

**Version:** 0.2.0 (offline-first foundation)  
**Application ID:** `com.greyfalcon.design`  
**Minimum Android:** Android 6.0 / API 23  
**Target SDK:** 35  
**Build:** GitHub Actions → APK artifact

## What is implemented in this repository

- Turkish dark-themed application shell and studio navigation.
- Logo, photo, video and offline-AI module landing pages.
- Drawing canvas with touch input and adjustable brush size.
- Color palette and background color toggle.
- Add text to canvas.
- Add rectangle and circle outline elements.
- Import an image from the device using Android's document picker.
- Export the canvas as a 1080 × 1350 PNG using Android's save-document picker.
- Undo last drawing stroke (then text/shape fallback) and clear canvas.
- No `INTERNET` permission: the app does not make network requests.
- GitHub Actions workflow builds a debug APK and publishes it as an artifact.

## Important feature status

This is a buildable **development foundation**, not yet a complete Canva/Adobe Express replacement. In particular:

- Video editing/timeline/rendering is not implemented in this version.
- A generative on-device AI model is not bundled. The AI screen is an architecture placeholder; it does not generate images yet.
- Advanced photo filters, background removal, vector/SVG editor, PDF export, project files, multi-layer selection/reordering, typography catalogue and advanced effects remain future work.
- The current editor's image is placed as a full-canvas background layer; the canvas uses simple shapes, text and freehand strokes.
- Oppo Reno 2Z compatibility is a target, not a verified device-test result. Performance depends on OS version and available memory.

## Build APK using GitHub — no Android Studio needed

1. Create a new **empty** GitHub repository, for example `greyfalcon-design`.
2. Download this project ZIP and extract it on your computer.
3. Upload the **contents** of the extracted `GREYFALCON_DESIGN` folder to the root of your GitHub repository. The `.github/workflows/android-apk.yml` file must be included.
4. Commit the files to the `main` branch.
5. Open the repository's **Actions** tab. Select **Build GREYFALCON DESIGN APK** and choose **Run workflow**, or let the workflow start after the push.
6. Wait for the workflow to finish successfully.
7. Open the completed workflow run. Under **Artifacts**, download `GREYFALCON-DESIGN-debug-apk`.
8. Extract the downloaded artifact ZIP. It contains `app-debug.apk`.
9. Transfer the APK to the Android phone and install it. Android may ask you to allow installation from that file manager/browser.

The workflow uses GitHub-hosted build machines and downloads Android/Gradle dependencies during the build. The resulting debug APK is installable for testing but is not a Play Store release-signed APK.

## Release signing

For a distributable release, create a private Android signing keystore and store its credentials as GitHub Actions secrets. Never commit a keystore or passwords to this repository. A release-signing workflow should be added only after the app's package, versioning and signing ownership are settled.

## Local build (optional)

If Gradle 8.9 and Android SDK 35 are installed:

```bash
gradle :app:assembleDebug
```

APK output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Privacy / offline note

The Android manifest does not request Internet access. Image selection and PNG export use Android's system document pickers. The current app does not contain an offline generative-AI model, nor does it claim AI generation is available.
