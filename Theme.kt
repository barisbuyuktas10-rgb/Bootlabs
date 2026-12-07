package com.bootlabs.optimizer.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

val BootBlack = Color(0xFF0A0D0C)
val BootSurface = Color(0xFF121715)
val BootCard = Color(0xFF18201D)
val BootCardElevated = Color(0xFF1F2A26)
val NeonGreen = Color(0xFF00FF88)
val NeonGreenDim = Color(0xFF00C86B)
val NeonCyan = Color(0xFF00E5FF)
val WarningAmber = Color(0xFFFFB300)
val DangerRed = Color(0xFFFF4D4D)
val TextPrimary = Color(0xFFF2F7F4)
val TextSecondary = Color(0xFF9BB0A6)

private val BootLabsDarkScheme = darkColorScheme(
    primary = NeonGreen,
    onPrimary = Color(0xFF002110),
    primaryContainer = Color(0xFF00522C),
    onPrimaryContainer = Color(0xFF7BFFB4),
    secondary = NeonCyan,
    onSecondary = Color(0xFF002026),
    secondaryContainer = Color(0xFF1E2D27),
    onSecondaryContainer = TextPrimary,
    tertiary = WarningAmber,
    background = BootBlack,
    onBackground = TextPrimary,
    surface = BootSurface,
    onSurface = TextPrimary,
    surfaceVariant = BootCard,
    onSurfaceVariant = TextSecondary,
    outline = Color(0xFF2E3E37),
    error = DangerRed
)

@Composable
fun BootLabsTheme(
    useDynamicColor: Boolean = false,
    accentHex: Long = 0xFF00FF88,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val customPrimary = Color(accentHex)
    val colorScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            dynamicDarkColorScheme(context)
        }
        else -> BootLabsDarkScheme.copy(
            primary = customPrimary,
            secondary = customPrimary.copy(alpha = 0.78f)
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
