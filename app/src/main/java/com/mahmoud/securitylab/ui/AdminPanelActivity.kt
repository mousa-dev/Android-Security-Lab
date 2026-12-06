package com.mahmoud.securitylab.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mahmoud.securitylab.ui.theme.AndroidSecurityLabTheme
import com.mahmoud.securitylab.ui.theme.EmeraldSecure
import com.mahmoud.securitylab.ui.theme.RoseVulnerable

/**
 * ⚠️ STAGE 0–4 VULNERABILITY (Fixed in Stage 5 — Session 5):
 * Declared android:exported="true" in AndroidManifest.xml by mistake!
 * Can be launched directly without unlocking the Secret Vault.
 */
class AdminPanelActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AndroidSecurityLabTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "INTERNAL ADMIN PANEL",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = RoseVulnerable
                        )
                        Text(
                            text = "If you reached this screen via ADB without unlocking the Vault, android:exported=\"true\" leaked an internal screen! (Will be locked down in Stage 5).",
                            color = Color(0xFFE2E8F0)
                        )
                        Text(
                            text = "Stage 2 Status: PAID_API_KEY removed from BuildConfig ✅",
                            fontFamily = FontFamily.Monospace,
                            color = EmeraldSecure
                        )
                    }
                }
            }
        }
    }
}
