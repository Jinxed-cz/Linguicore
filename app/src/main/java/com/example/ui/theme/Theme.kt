package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.data.model.StudyEnvironment

private val SlovickoShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SlovickoTheme(
    darkTheme: Boolean = true,
    environment: StudyEnvironment = StudyEnvironment.MINIMAL,
    content: @Composable () -> Unit
) {
    val envAccent = when (environment) {
        StudyEnvironment.MINIMAL -> EnvMinimalAccent
        StudyEnvironment.SCIFI -> EnvSciFiAccent
        StudyEnvironment.MOTORSPORT -> EnvMotorsportAccent
        StudyEnvironment.KIDS -> EnvKidsAccent
        StudyEnvironment.MUSIC -> EnvMusicAccent
    }

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = envAccent,
            onPrimary = Color(0xFF06121E),
            primaryContainer = envAccent.copy(alpha = 0.18f),
            onPrimaryContainer = envAccent,
            secondary = AmberGold,
            onSecondary = Color(0xFF1A1000),
            secondaryContainer = AmberGold.copy(alpha = 0.16f),
            onSecondaryContainer = AmberGold,
            tertiary = VioletAccent,
            onTertiary = Color(0xFF160B2E),
            background = MidnightBg,
            onBackground = TextPrimaryDark,
            surface = MidnightSurface,
            onSurface = TextPrimaryDark,
            surfaceVariant = MidnightSurfaceElevated,
            onSurfaceVariant = TextSecondaryDark,
            outline = MidnightOutline,
            error = CoralError,
            onError = Color(0xFF2B070E)
        )
    } else {
        lightColorScheme(
            primary = if (environment == StudyEnvironment.MINIMAL) LightPrimary else envAccent,
            onPrimary = Color.White,
            primaryContainer = envAccent.copy(alpha = 0.15f),
            onPrimaryContainer = LightTextPrimary,
            secondary = AmberGold,
            onSecondary = Color.White,
            tertiary = VioletAccent,
            background = LightBg,
            onBackground = LightTextPrimary,
            surface = LightSurface,
            onSurface = LightTextPrimary,
            surfaceVariant = LightSurfaceVariant,
            onSurfaceVariant = LightTextSecondary,
            outline = Color(0xFFCBD5E1),
            error = Color(0xFFDC2626),
            onError = Color.White
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SlovickoTypography,
        shapes = SlovickoShapes,
        content = content
    )
}
