# RPGMVP Viewer

Android app for locally opening RPG Maker MV encrypted image files (.rpgmvp), previewing them, and exporting PNG.

## Build
Push to main or run the workflow manually in GitHub Actions. Download the artifact named RPGMVP-Viewer-debug.

## Encryption key
Use the 32-character hexadecimal encryptionKey from www/data/System.json. The key is stored in the app's private preferences.

## Current scope
- Open one RPGMVP file at a time.
- Decrypt and preview PNG locally.
- Export the decrypted image as PNG.
- MT Manager external-open behavior and game-specific variants still need device testing.
