# Android Keystore & Release Signing Instructions — Ludu ভাই

This document contains the signing credentials and setup instructions for building signed **Release APKs** and **Android App Bundles (AAB)** for Google Play Store release.

---

## 🔑 Release Keystore Credentials

| Parameter | Value |
| :--- | :--- |
| **Keystore File** | `keystore/ludubhai_release.jks` |
| **Keystore Configuration** | `keystore/keystore.properties` |
| **Key Alias** | `ludubhai_key` |
| **Store Password** | `ludubhaipassword` |
| **Key Password** | `ludubhaipassword` |
| **Key Algorithm** | RSA 2048-bit |
| **Certificate Validity** | 10,000 Days |
| **Distinguished Name (DName)** | `CN=Ludu Bhai, OU=Game Studio, O=Ludu Bhai Team, L=Dhaka, ST=Dhaka, C=BD` |

---

## 🛠️ How to Build Signed Release Artifacts

### 1. Build Signed Release AAB (For Google Play Console Upload)
```bash
./gradlew.bat bundleRelease
```
Output location: `app/build/outputs/bundle/release/app-release.aab`

### 2. Build Signed Release APK (For Direct Installation / Testing)
```bash
./gradlew.bat assembleRelease
```
Output location: `app/build/outputs/apk/release/app-release.apk`

---

## 📌 Important Security Notes for Future Maintenance

1. **Keep `ludubhai_release.jks` Safe**:
   - Google Play Console requires all future application updates to be signed with this exact keystore certificate.
   - Never delete or lose `keystore/ludubhai_release.jks` or its passwords!

2. **Automated Gradle Signing**:
   - `app/build.gradle` automatically reads credentials from `keystore/keystore.properties` during `bundleRelease` and `assembleRelease` tasks.
