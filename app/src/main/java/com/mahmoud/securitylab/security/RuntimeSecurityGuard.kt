package com.mahmoud.securitylab.security

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Debug
import java.io.File
import java.security.MessageDigest

/**
 * ✅ STAGE 1 HARDENING (Session 1 — Defense Layer 02):
 * Educational Runtime Application Self-Protection (RASP) telemetry monitor.
 *
 * Demonstrates the exact runtime signals checked by modern RASP libraries:
 *  1. Signing Certificate SHA-256 (detects Apktool repackaging & re-signing)
 *  2. Debugger attachment & FLAG_DEBUGGABLE
 *  3. Emulator environment indicators
 *  4. Root binary / build tag indicators
 *  5. Runtime instrumentation / hook libraries in /proc/self/maps (Frida / Xposed)
 *  6. Install source verification (Google Play vs. sideloaded / ADB)
 *
 * Production Note:
 * Pure Kotlin checks can be bypassed if an attacker hooks them directly.
 * In production, pair this with:
 *  - Google Play Integrity API (server-side verified attestation!)
 *  - Talsec freeRASP (`app.talsec.plugin`, native C++ hardened checks)
 */
object RuntimeSecurityGuard {

    data class SecurityCheckItem(
        val name: String,
        val isFlagged: Boolean,
        val detail: String
    )

    data class SecurityReport(
        val signingCertSha256: String,
        val checks: List<SecurityCheckItem>
    ) {
        val flaggedCount: Int get() = checks.count { it.isFlagged }
    }

    fun runAudit(context: Context): SecurityReport {
        val certHash = getSigningCertSha256(context)
        val checks = listOf(
            checkDebugger(context),
            checkEmulator(),
            checkRoot(),
            checkRuntimeHooks(),
            checkInstallSource(context),
            SecurityCheckItem(
                name = "Signing Cert SHA-256",
                isFlagged = certHash == "UNKNOWN",
                detail = if (certHash == "UNKNOWN") "Unable to read signing cert"
                else "${certHash.take(23)}... (pin this in Backend/RASP)"
            )
        )
        return SecurityReport(signingCertSha256 = certHash, checks = checks)
    }

    private fun checkDebugger(context: Context): SecurityCheckItem {
        val isDebuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        val attached = Debug.isDebuggerConnected() || Debug.waitingForDebugger()
        val flagged = isDebuggable || attached
        val detail = when {
            attached -> "Debugger attached!"
            isDebuggable -> "Build is debuggable (FLAG_DEBUGGABLE)"
            else -> "Clear (Release non-debuggable)"
        }
        return SecurityCheckItem("Anti-Debugger", flagged, detail)
    }

    private fun checkEmulator(): SecurityCheckItem {
        val isEmu = (Build.FINGERPRINT.startsWith("generic")
            || Build.FINGERPRINT.startsWith("unknown")
            || Build.MODEL.contains("google_sdk")
            || Build.MODEL.contains("Emulator")
            || Build.MODEL.contains("Android SDK built for")
            || Build.MANUFACTURER.contains("Genymotion")
            || Build.HARDWARE.contains("goldfish")
            || Build.HARDWARE.contains("ranchu")
            || Build.PRODUCT.contains("sdk_gphone"))
        return SecurityCheckItem(
            name = "Emulator Detection",
            isFlagged = isEmu,
            detail = if (isEmu) "Emulator detected (${Build.MODEL})" else "Physical device (${Build.MODEL})"
        )
    }

    private fun checkRoot(): SecurityCheckItem {
        val testKeys = Build.TAGS?.contains("test-keys") == true
        val suPaths = listOf(
            "/system/bin/su",
            "/system/xbin/su",
            "/sbin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/app/Superuser.apk"
        )
        val suFound = suPaths.any { path -> File(path).exists() }
        val flagged = testKeys || suFound
        val detail = when {
            suFound -> "su binary detected on device"
            testKeys -> "ROM signed with test-keys"
            else -> "Clear (no su / test-keys found)"
        }
        return SecurityCheckItem("Root Detection", flagged, detail)
    }

    private fun checkRuntimeHooks(): SecurityCheckItem {
        val suspiciousTokens = listOf("frida", "xposed", "substrate", "lsposed")
        val detected = runCatching {
            File("/proc/self/maps").useLines { lines ->
                lines.firstOrNull { line ->
                    val lower = line.lowercase()
                    suspiciousTokens.any { token -> lower.contains(token) }
                }
            }
        }.getOrNull()

        return SecurityCheckItem(
            name = "Hook / Frida Guard",
            isFlagged = detected != null,
            detail = if (detected != null) "Suspicious library mapped in memory!" else "Clear (/proc/self/maps clean)"
        )
    }

    private fun checkInstallSource(context: Context): SecurityCheckItem {
        val installer = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                context.packageManager.getInstallSourceInfo(context.packageName).installingPackageName
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getInstallerPackageName(context.packageName)
            }
        }.getOrNull()

        val fromPlay = installer == "com.android.vending"
        return SecurityCheckItem(
            name = "Install Source",
            isFlagged = !fromPlay,
            detail = if (fromPlay) "Verified Google Play Store" else "Sideloaded / ADB (${installer ?: "unknown"})"
        )
    }

    fun getSigningCertSha256(context: Context): String = runCatching {
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val info = context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.GET_SIGNING_CERTIFICATES
            )
            info.signingInfo?.apkContentsSigners
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.GET_SIGNATURES
            ).signatures
        }
        val certBytes = signatures?.firstOrNull()?.toByteArray() ?: return "UNKNOWN"
        val digest = MessageDigest.getInstance("SHA-256").digest(certBytes)
        digest.joinToString(":") { "%02X".format(it) }
    }.getOrDefault("UNKNOWN")
}
