package com.mahmoud.securitylab.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val MidnightSlate = Color(0xFF0F172A)
val SlateSurface = Color(0xFF1E293B)
val EmeraldSecure = Color(0xFF10B981)
val RoseVulnerable = Color(0xFFF43F5E)
val CyanAccent = Color(0xFF38BDF8)
val AmberWarn = Color(0xFFF59E0B)

private val LabDarkColorScheme = darkColorScheme(
    primary = CyanAccent,
    secondary = EmeraldSecure,
    error = RoseVulnerable,
    background = MidnightSlate,
    surface = SlateSurface,
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFE2E8F0)
)

@Composable
fun AndroidSecurityLabTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LabDarkColorScheme,
        content = content
    )
}
