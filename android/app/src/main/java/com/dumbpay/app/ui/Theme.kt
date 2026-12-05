package com.dumbpay.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Brand = Color(0xFF008CFF)
val Ink = Color(0xFF0B0D12)
val Muted = Color(0xFF687080)
val Surface = Color(0xFFF5F6F8)
val Positive = Color(0xFF0B8A4A)
val SampleYellow = Color(0xFFFFF1C2)
val SampleInk = Color(0xFF4D3800)

@Composable
fun DumbPayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(primary = Brand, onPrimary = Color.White, background = Color.White, surface = Color.White, onSurface = Ink),
        content = content,
    )
}
