package com.mahmoud.securitylab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.mahmoud.securitylab.ui.screens.NetworkWebScreen
import com.mahmoud.securitylab.ui.screens.NotesStorageScreen
import com.mahmoud.securitylab.ui.screens.SecretVaultScreen
import com.mahmoud.securitylab.ui.theme.AndroidSecurityLabTheme
import com.mahmoud.securitylab.ui.theme.MidnightSlate

/**
 * ⚠️ STAGE 0 VULNERABILITY (Session 4):
 * Missing FLAG_SECURE — sensitive Vault & Notes screens appear in screenshots & Recent Apps.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val deepLinkNote = intent?.data?.getQueryParameter("note")

        setContent {
            AndroidSecurityLabTheme {
                SecurityLabApp(deepLinkNote = deepLinkNote)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecurityLabApp(deepLinkNote: String?) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Android Security Lab  •  Stage 1",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MidnightSlate)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF0B1120)) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Lock, contentDescription = "Vault") },
                    label = { Text("Vault & Keys") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.AutoMirrored.Filled.Notes, contentDescription = "Storage") },
                    label = { Text("DB & Prefs") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Public, contentDescription = "Network") },
                    label = { Text("Web & Net") }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                0 -> SecretVaultScreen(deepLinkNote = deepLinkNote)
                1 -> NotesStorageScreen()
                else -> NetworkWebScreen()
            }
        }
    }
}
