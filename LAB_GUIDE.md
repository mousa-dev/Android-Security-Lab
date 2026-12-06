# AndroidSecurityLab — Hands-On Security Training Guide

Created by **Mahmoud Mousa** (`mahmoud.android.dev@outlook.com`) as the companion hands-on Android app for the **6-Session Android Security Series**.

## Training Progression (Before -> Hardened)

| Stage | Git Branch / Tag | Session Covered | What Changes |
| :--- | :--- | :--- | :--- |
| **Stage 0 (Current)** | `stage-0-baseline` | Baseline (No Security) | `isMinifyEnabled=false`, plain secrets, plain Room/Prefs, cleartext HTTP, insecure WebView, exported Admin Activity |
| **Stage 1** | `stage-1-r8-hardening` | Session 1 | Enable R8 Full Mode, clean ProGuard rules, strip `Log.d`, add Talsec freeRASP + Play Integrity blueprint |
| **Stage 2** | `stage-2-secrets` | Session 2 | Remove `PAID_API_KEY` from `BuildConfig`, switch to Backend Proxy pattern, add NDK/JNI obfuscation demo |
| **Stage 3** | `stage-3-network-webview` | Session 3 | `network_security_config.xml`, OkHttp `CertificatePinner`, Debug-only HTTP logging, hardened WebView allowlist |
| **Stage 4** | `stage-4-storage` | Session 4 | Room + SQLCipher, Encrypted DataStore (Android Keystore), `data_extraction_rules.xml`, `FLAG_SECURE` |
| **Stage 5** | `stage-5-components` | Session 5 & 6 | `exported="false"` on AdminPanel, App Links validation, Android Lint + MobSF final score comparison |

## Stage 0 Self-Audit Commands (Verify Baseline Exposure)

1. **Build the Release APK:**
   ```bash
   ./gradlew assembleRelease
   ```
   Output APK: `app/build/outputs/apk/release/app-release.apk`

2. **Inspect Static Exposure with JADX-GUI (Session 1 & 2):**
   - Open `app-release.apk` in `jadx-gui`.
   - Navigate to `com.mahmoud.securitylab.security.SecretValidator` and `com.mahmoud.securitylab.BuildConfig`.
   - Notice every class name, method name, `PAID_API_KEY`, `HARDCODED_CRYPTO_KEY`, and `ENCODED_VAULT_SECRET` (`Base64`) is completely readable!

3. **Run Automated Security Scan with MobSF (Session 1 & 6):**
   ```bash
   docker run -it --rm -p 8000:8000 opensecurity/mobile-security-framework-mobsf
   ```
   Upload `app-release.apk` at `http://localhost:8000` and record your **Stage 0 Baseline Score** to compare after each hardening stage!

4. **Inspect Local Storage in Android Studio (Session 4):**
   - Save a Token and Secret Note in Tab 2 (`DB & Prefs`).
   - Open **App Inspection -> Database Inspector** (`notes_plain.db`) and **Device Explorer** (`/data/data/com.mahmoud.securitylab/shared_prefs/user_session_prefs.xml`) to see everything stored in plain text.

5. **Test Exported Activity via ADB (Session 5):**
   ```bash
   adb shell am start -n com.mahmoud.securitylab/.ui.AdminPanelActivity
   ```
   Observe that the internal Admin Panel opens directly without unlocking the Vault!
