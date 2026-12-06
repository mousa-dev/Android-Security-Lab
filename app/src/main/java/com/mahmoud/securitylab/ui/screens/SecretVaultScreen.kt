package com.mahmoud.securitylab.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mahmoud.securitylab.data.network.BackendProxyClient
import com.mahmoud.securitylab.security.RuntimeSecurityGuard
import com.mahmoud.securitylab.security.SecretValidator
import com.mahmoud.securitylab.ui.theme.AmberWarn
import com.mahmoud.securitylab.ui.theme.CyanAccent
import com.mahmoud.securitylab.ui.theme.EmeraldSecure
import com.mahmoud.securitylab.ui.theme.SlateSurface

@Composable
fun SecretVaultScreen(deepLinkNote: String?) {
    val context = LocalContext.current
    var secretInput by remember { mutableStateOf("") }
    var feedbackText by remember { mutableStateOf("Enter the vault code (verified in Native C++).") }
    var isUnlocked by remember { mutableStateOf(SecretValidator.isVaultUnlocked()) }
    var raspReport by remember { mutableStateOf(RuntimeSecurityGuard.runAudit(context)) }
    var ndkAuditStatus by remember { mutableStateOf("Tap button to test scoped C++ Split-XOR key lifecycle.") }
    val proxyPreview = remember { BackendProxyClient.buildProxyRequestPreview("", "") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ✅ Stage 2 Banner
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF064E3B)),
            border = BorderStroke(1.dp, EmeraldSecure),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(14.dp)) {
                Text(
                    text = "STAGE 2 • ZERO BUILDCONFIG KEYS + NDK + PROXY",
                    color = EmeraldSecure,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "✅ R8 + Log Strip + RASP • ✅ 0 Paid Keys in BuildConfig/DEX • ✅ C++ Split-XOR Vault\n⚠️ Still open for Stages 3–5: HTTP/WebView, Plain Room/Prefs, Exported Admin",
                    color = Color(0xFFD1FAE5),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        if (!deepLinkNote.isNullOrBlank()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSurface),
                border = BorderStroke(1.dp, AmberWarn),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Deep Link Received (Unvalidated): $deepLinkNote",
                    color = AmberWarn,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // ✅ Session 2 Defense Card: Secrets & NDK Vault Audit
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            border = BorderStroke(1.dp, EmeraldSecure),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Session 2 Hardened: Secrets & Keys",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldSecure
                )
                Text(
                    text = "1. Paid API Keys → Backend Proxy (${proxyPreview.endpoint})\n   Client keys in BuildConfig: 0 ✅",
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFD1FAE5),
                    style = MaterialTheme.typography.labelSmall
                )
                Text(
                    text = "2. Offline assets/ DB Passphrase → Native C++ Split-XOR (libsecurity_vault.so)",
                    style = MaterialTheme.typography.bodySmall,
                    color = CyanAccent,
                    fontWeight = FontWeight.SemiBold
                )
                OutlinedButton(
                    onClick = { ndkAuditStatus = SecretValidator.auditOfflineDbPassphraseLifecycle() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Test NDK Scoped Key Access + RAM Wipe")
                }
                Text(
                    text = ndkAuditStatus,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFF94A3B8),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

        // Native C++ Vault Check
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Native C++ Constant-Time Vault Check",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = CyanAccent
                )
                Text(
                    text = "Zero Base64 strings in Kotlin — comparison runs inside libsecurity_vault.so & wipes RAM.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF94A3B8)
                )
                OutlinedTextField(
                    value = secretInput,
                    onValueChange = { secretInput = it },
                    label = { Text("Enter Vault Code") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        val result = SecretValidator.verifySecret(secretInput)
                        isUnlocked = result.isValid
                        feedbackText = result.message
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = Color(0xFF0F172A))
                ) {
                    Text("Verify in Native C++", fontWeight = FontWeight.Bold)
                }
                Text(
                    text = feedbackText,
                    color = if (isUnlocked) EmeraldSecure else Color(0xFFFDA4AF),
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Live RASP Monitor (from Stage 1)
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            border = BorderStroke(1.dp, CyanAccent),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Live RASP Monitor (${raspReport.flaggedCount} Signals)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = CyanAccent
                    )
                    Button(
                        onClick = { raspReport = RuntimeSecurityGuard.runAudit(context) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0B1120), contentColor = CyanAccent)
                    ) {
                        Text("Re-Scan", style = MaterialTheme.typography.labelSmall)
                    }
                }
                raspReport.checks.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = item.detail,
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFF94A3B8),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        Text(
                            text = if (item.isFlagged) "FLAGGED" else "CLEAR",
                            color = if (item.isFlagged) AmberWarn else EmeraldSecure,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}
