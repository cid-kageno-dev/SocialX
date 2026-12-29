package com.socialx.ai.ui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Colors = darkColorScheme(
    primary = Color(0xFF9D8CFF), onPrimary = Color(0xFF15103A),
    secondary = Color(0xFF5EE6C5), background = Color(0xFF0B0B12), onBackground = Color(0xFFECEBF5),
    surface = Color(0xFF14141F), onSurface = Color(0xFFECEBF5),
)

@Composable
fun SocialXTheme(content: @Composable () -> Unit) = MaterialTheme(colorScheme = Colors, content = content)
