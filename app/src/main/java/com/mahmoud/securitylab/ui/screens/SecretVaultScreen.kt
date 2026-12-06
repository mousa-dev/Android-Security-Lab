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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mahmoud.securitylab.security.SecretValidator
import com.mahmoud.securitylab.ui.theme.AmberWarn
import com.mahmoud.securitylab.ui.theme.CyanAccent
import com.mahmoud.securitylab.ui.theme.EmeraldSecure
import com.mahmoud.securitylab.ui.theme.RoseVulnerable
import com.mahmoud.securitylab.ui.theme.SlateSurface

@Composable
fun SecretVaultScreen(deepLinkNote: String?) {
    var secretInput by remember { mutableStateOf("") }
    var feedbackText by remember { mutableStateOf("Enter the secret code to unlock the Vault.") }
    var isUnlocked by remember { mutableStateOf(SecretValidator.isPremiumUser()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Stage 0 Banner
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF4C0519)),
            border = BorderStroke(1.dp, RoseVulnerable),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(14.dp)) {
                Text(
                    text = "STAGE 0 • UNPROTECTED BASELINE",
                    color = RoseVulnerable,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "R8 is OFF • Secrets in BuildConfig & Kotlin • Plain Storage • Clear HTTP • Exported Admin",
                    color = Color(0xFFFFE4E6),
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

        // Session 1 Demo: Secret Code Validator
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Session 1 Lab: Secret Vault Check",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = CyanAccent
                )
                Text(
                    text = "Inspect SecretValidator in JADX to discover the hidden code — or compare after enabling R8.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF94A3B8)
                )
                OutlinedTextField(
                    value = secretInput,
                    onValueChange = { secretInput = it },
                    label = { Text("Enter Secret Code") },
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
                    Text("Verify Secret", fontWeight = FontWeight.Bold)
                }
                Text(
                    text = feedbackText,
                    color = if (isUnlocked) EmeraldSecure else Color(0xFFFDA4AF),
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Local Pro Status:", color = Color(0xFF94A3B8), style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = if (isUnlocked) "PRO UNLOCKED (Local Flag)" else "FREE TIER",
                        color = if (isUnlocked) EmeraldSecure else AmberWarn,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        // Session 2 Demo: Exposed Keys
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Session 2 Lab: Exposed Client Keys",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AmberWarn
                )
                Text(
                    text = "BuildConfig.PAID_API_KEY:",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF94A3B8)
                )
                Text(
                    text = SecretValidator.getExposedBuildConfigKey(),
                    fontFamily = FontFamily.Monospace,
                    color = RoseVulnerable,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Hardcoded Crypto Key:",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF94A3B8)
                )
                Text(
                    text = SecretValidator.HARDCODED_CRYPTO_KEY,
                    fontFamily = FontFamily.Monospace,
                    color = RoseVulnerable,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
