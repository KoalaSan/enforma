package com.koalasa.enforma.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import com.koalasa.enforma.data.AccentColor
import com.koalasa.enforma.data.AppSettings
import com.koalasa.enforma.data.ThemeMode

val Coral = Color(0xFFF05228)
val CoralDark = Color(0xFFC43815)
val Ocean = Color(0xFF2563EB)
val Mint = Color(0xFF0D9488)
val Violet = Color(0xFF7C3AED)
val Sunset = Color(0xFFE11D48)
val CyberCyan = Color(0xFF06B6D4)
val Emerald = Color(0xFF10B981)
val Gold = Color(0xFFF59E0B)
val Arctic = Color(0xFF38BDF8)

fun accentSeed(accent: AccentColor): Color = when (accent) {
    AccentColor.CORAL -> Coral
    AccentColor.OCEAN -> Ocean
    AccentColor.MINT -> Mint
    AccentColor.VIOLET -> Violet
    AccentColor.SUNSET -> Sunset
    AccentColor.CYBER -> CyberCyan
    AccentColor.EMERALD -> Emerald
    AccentColor.GOLD -> Gold
    AccentColor.ARCTIC -> Arctic
}

fun accentName(accent: AccentColor): String = when (accent) {
    AccentColor.CORAL -> "Coral"
    AccentColor.OCEAN -> "Océano"
    AccentColor.MINT -> "Menta"
    AccentColor.VIOLET -> "Violeta"
    AccentColor.SUNSET -> "Atardecer"
    AccentColor.CYBER -> "Cyber"
    AccentColor.EMERALD -> "Esmeralda"
    AccentColor.GOLD -> "Oro Real"
    AccentColor.ARCTIC -> "Ártico"
}

private fun cyberScheme(isDark: Boolean) = if (isDark) {
    darkColorScheme(
        primary = Color(0xFF00F5D4),
        onPrimary = Color(0xFF00382F),
        primaryContainer = Color(0xFF00F5D4),
        onPrimaryContainer = Color(0xFF006C5C),
        secondary = Color(0xFFFF2E93),
        onSecondary = Color(0xFFFFFBFF),
        secondaryContainer = Color(0xFFE1037D),
        onSecondaryContainer = Color(0xFFFFFBFF),
        tertiary = Color(0xFFB57EDC),
        onTertiary = Color(0xFF49126E),
        tertiaryContainer = Color(0xFFEECFFF),
        onTertiaryContainer = Color(0xFF7C48A1),
        background = Color(0xFF0B0D13),
        onBackground = Color(0xFFE2E2EB),
        surface = Color(0xFF111319),
        onSurface = Color(0xFFE2E2EB),
        surfaceVariant = Color(0xFF1A2030),
        onSurfaceVariant = Color(0xFFB9CAC4),
        outline = Color(0xFF242C42),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
    )
} else {
    lightColorScheme(
        primary = Color(0xFF006B5B),
        onPrimary = Color.White,
        primaryContainer = Color(0xFF26FEDC),
        onPrimaryContainer = Color(0xFF00201A),
        secondary = Color(0xFF8E004C),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFFD9E3),
        onSecondaryContainer = Color(0xFF3E001E),
        tertiary = Color(0xFF612E87),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFF3DAFF),
        onTertiaryContainer = Color(0xFF2E004D),
        background = Color(0xFFF7FAF9),
        onBackground = Color(0xFF111319),
        surface = Color.White,
        onSurface = Color(0xFF111319),
        surfaceVariant = Color(0xFFE6F5F1),
        onSurfaceVariant = Color(0xFF3A4A46),
        outline = Color(0xFF83948F),
    )
}

private fun scheme(isDark: Boolean, seed: Color) = if (seed == CyberCyan) {
    cyberScheme(isDark)
} else if (isDark) {
    darkColorScheme(
        primary = lighten(seed, 0.28f),
        onPrimary = Color(0xFF1A100C),
        primaryContainer = darken(seed, 0.62f),
        onPrimaryContainer = lighten(seed, 0.55f),
        secondary = lighten(seed, 0.12f),
        tertiary = Color(0xFFF2B544),
        background = Color(0xFF131316),
        surface = Color(0xFF1D1D21),
        surfaceVariant = Color(0xFF2A2A30),
        onSurface = Color(0xFFF2F1F4),
        onSurfaceVariant = Color(0xFFBCBAC4),
    )
} else {
    lightColorScheme(
        primary = seed,
        onPrimary = Color.White,
        primaryContainer = lighten(seed, 0.86f),
        onPrimaryContainer = darken(seed, 0.75f),
        secondary = darken(seed, 0.82f),
        tertiary = Color(0xFFE7A11E),
        background = Color(0xFFFAF8F6),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFF1EEEA),
        onSurface = Color(0xFF211D1A),
        onSurfaceVariant = Color(0xFF6B6560),
    )
}

private fun lighten(color: Color, amount: Float): Color = Color(
    red = color.red + (1f - color.red) * amount,
    green = color.green + (1f - color.green) * amount,
    blue = color.blue + (1f - color.blue) * amount,
)

private fun darken(color: Color, amount: Float): Color = Color(
    red = color.red * (1f - amount),
    green = color.green * (1f - amount),
    blue = color.blue * (1f - amount),
)

val LocalLargeButtons = compositionLocalOf { false }
val LocalReduceMotion = compositionLocalOf { false }

private fun TextStyle.scaled(scale: Float): TextStyle = copy(fontSize = fontSize * scale)

private fun Typography.scaled(scale: Float): Typography = copy(
    displayLarge = displayLarge.scaled(scale),
    displayMedium = displayMedium.scaled(scale),
    displaySmall = displaySmall.scaled(scale),
    headlineLarge = headlineLarge.scaled(scale),
    headlineMedium = headlineMedium.scaled(scale),
    headlineSmall = headlineSmall.scaled(scale),
    titleLarge = titleLarge.scaled(scale),
    titleMedium = titleMedium.scaled(scale),
    titleSmall = titleSmall.scaled(scale),
    bodyLarge = bodyLarge.scaled(scale),
    bodyMedium = bodyMedium.scaled(scale),
    bodySmall = bodySmall.scaled(scale),
    labelLarge = labelLarge.scaled(scale),
    labelMedium = labelMedium.scaled(scale),
    labelSmall = labelSmall.scaled(scale),
)

@Composable
fun EnFormaTheme(settings: AppSettings, content: @Composable () -> Unit) {
    val systemDark = isSystemInDarkTheme()
    val dark = when (settings.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val context = LocalContext.current
    val baseColorScheme = when {
        settings.dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        else -> scheme(dark, accentSeed(settings.accentColor))
    }
    val colorScheme = if (settings.highContrast) {
        baseColorScheme.copy(
            primary = if (dark) lighten(baseColorScheme.primary, 0.4f) else darken(baseColorScheme.primary, 0.16f),
            onPrimary = if (dark) Color.Black else Color.White,
            background = if (dark) Color.Black else Color.White,
            onBackground = if (dark) Color.White else Color.Black,
            surface = if (dark) Color(0xFF0B0B0D) else Color.White,
            onSurface = if (dark) Color.White else Color.Black,
            surfaceVariant = if (dark) Color(0xFF202024) else Color(0xFFEDEAE6),
            onSurfaceVariant = if (dark) Color(0xFFE6E4EA) else Color(0xFF39342F),
            outline = if (dark) Color(0xFFA5A2AC) else Color(0xFF504C47),
        )
    } else baseColorScheme
    MaterialTheme(colorScheme = colorScheme, typography = Typography().scaled(settings.fontSizeScale)) {
        CompositionLocalProvider(
            LocalLargeButtons provides settings.largeButtons,
            LocalReduceMotion provides settings.reduceMotion,
        ) {
            content()
        }
    }
}
