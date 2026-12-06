package com.mahmoud.securitylab.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.mahmoud.securitylab.data.local.SessionPrefs
import com.mahmoud.securitylab.data.network.InsecureNetworkClient
import com.mahmoud.securitylab.ui.AdminPanelActivity
import com.mahmoud.securitylab.ui.theme.AmberWarn
import com.mahmoud.securitylab.ui.theme.CyanAccent
import com.mahmoud.securitylab.ui.theme.RoseVulnerable
import com.mahmoud.securitylab.ui.theme.SlateSurface
import kotlinx.coroutines.launch

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun NetworkWebScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { SessionPrefs(context) }

    var apiUrl by remember { mutableStateOf("http://httpbin.org/get") }
    var apiResult by remember { mutableStateOf("Tap 'Send Request' to test cleartext HTTP + body logging.") }
    var webUrl by remember { mutableStateOf("https://example.com") }
    var loadedUrl by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Session 3A: Insecure Network Call
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Session 3 Lab: Cleartext HTTP & Unpinned OkHttp",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = CyanAccent
                )
                OutlinedTextField(
                    value = apiUrl,
                    onValueChange = { apiUrl = it },
                    label = { Text("Endpoint URL (http:// allowed in Stage 0!)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        apiResult = "Sending request..."
                        scope.launch {
                            val res = InsecureNetworkClient.sendTestRequest(apiUrl, prefs.getAuthToken())
                            apiResult = res.getOrElse { "Error: ${it.message}" }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = CyanAccent, contentColor = Color(0xFF0F172A))
                ) {
                    Text("Send Request (Logs Headers & Body)", fontWeight = FontWeight.Bold)
                }
                Text(
                    text = apiResult,
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFCBD5E1)
                )
            }
        }

        // Session 3B: Insecure WebView
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Session 3 Lab: Hardening WebView",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AmberWarn
                )
                Text(
                    text = "Stage 0 enables JS + allowFileAccess + mixed content without a domain allowlist.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF94A3B8)
                )
                OutlinedTextField(
                    value = webUrl,
                    onValueChange = { webUrl = it },
                    label = { Text("WebView URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { loadedUrl = webUrl.trim() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Load in WebView")
                }
                if (loadedUrl != null) {
                    AndroidView(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        factory = { ctx ->
                            WebView(ctx).apply {
                                // ⚠️ STAGE 0 VULNERABLE WebView settings (fixed in Session 3)
                                settings.javaScriptEnabled = true
                                settings.allowFileAccess = true
                                settings.allowContentAccess = true
                                settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                                webViewClient = WebViewClient()
                            }
                        },
                        update = { view ->
                            loadedUrl?.let { view.loadUrl(it) }
                        }
                    )
                }
            }
        }

        // Session 5: Exported Component Info
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Session 5 Lab: Exported Internal Activity",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = RoseVulnerable
                )
                Text(
                    text = "AdminPanelActivity has android:exported=\"true\" in AndroidManifest.xml. Test via ADB:\nadb shell am start -n com.mahmoud.securitylab/.ui.AdminPanelActivity",
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFFDA4AF)
                )
                OutlinedButton(
                    onClick = { context.startActivity(Intent(context, AdminPanelActivity::class.java)) }
                ) {
                    Text("Preview AdminPanelActivity")
                }
            }
        }
    }
}
