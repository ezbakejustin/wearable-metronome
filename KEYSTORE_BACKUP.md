# ⚠️ IMPORTANT: Keystore Backup Information

## Keystore Location
- **File:** `bpm-release.keystore`
- **Location:** Project root directory

## Backup Required!
**If you lose this keystore, you can NEVER update your app on Google Play Store!**

### Backup Steps:
1. Copy `bpm-release.keystore` to a secure location:
   - Cloud storage (Google Drive, Dropbox, iCloud)
   - USB drive
   - Password manager with file storage
   - Encrypted backup service

2. Store the passwords securely (password manager recommended):
   - Keystore password: See keystore.properties or your secure password manager
   - Key password: See keystore.properties or your secure password manager

3. **DO NOT** commit these files to git (they're already in .gitignore)

### Keystore Details:
- **Alias:** bpm-key
- **Algorithm:** RSA 2048-bit
- **Validity:** 10,000 days (~27 years)
- **Created:** December 17, 2024

### For Release Builds:
The keystore is automatically used when running:
```bash
./gradlew bundleRelease
```

The signed AAB will be at:
`app/build/outputs/bundle/release/app-release.aab`

