# TONY MC Marketplace — Offline Edition

Starter Android project for Android 9+ (minSdk 28).

## Included
- Offline catalog with one small sample Bedrock behavior pack.
- Import bundled `.mcaddon` through Android's share/open flow.
- Pick a locally stored `.mcaddon`, `.mcpack`, or `.mcworld` and pass it to Minecraft.
- No MCPEDL, third-party marketplace, analytics, or automatic add-on updates.

## Important implementation note
The app is a functional starter project, not a verified APK. It has not been compiled or tested against a device or Minecraft 1.26.70 in this environment. Android Studio/Gradle build is required.

## Build
1. Open this folder in Android Studio.
2. Let Gradle sync.
3. Build > Build Bundle(s) / APK(s) > Build APK(s).
4. Install `app/build/outputs/apk/debug/app-debug.apk`.

## Add more offline add-ons
Place a legally redistributable `.mcaddon` file in:
`app/src/main/assets/addons/`
Then add a matching catalog card/import action in `MainActivity.kt` and rebuild the APK.

## Minecraft usage
After importing, open Minecraft > Edit World > Behavior Packs > My Packs and activate the imported pack. Some add-ons also require a resource pack. Import success does not guarantee compatibility; test each pack in a copied world first.
