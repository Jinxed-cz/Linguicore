package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.StudyEnvironment

private val SlovickoShapes = Shapes(
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(30.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun SlovickoTheme(
    darkTheme: Boolean = false,
    environment: StudyEnvironment = StudyEnvironment.MINIMAL,
    content: @Composable () -> Unit
) {
    val lightPrimary = when (environment) {
        StudyEnvironment.MINIMAL -> EnvMinimalAccent
        StudyEnvironment.SCIFI -> EnvSciFiAccent
        StudyEnvironment.MOTORSPORT -> EnvMotorsportAccent
        StudyEnvironment.KIDS -> EnvKidsAccent
        StudyEnvironment.MUSIC -> EnvMusicAccent
    }
    val darkPrimary = when (environment) {
        StudyEnvironment.MINIMAL -> EnvMinimalAccentDark
        StudyEnvironment.SCIFI -> EnvSciFiAccentDark
        StudyEnvironment.MOTORSPORT -> EnvMotorsportAccentDark
        StudyEnvironment.KIDS -> EnvKidsAccentDark
        StudyEnvironment.MUSIC -> EnvMusicAccentDark
    }

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = darkPrimary,
            onPrimary = Color(0xFF231308),
            primaryContainer = darkPrimary.copy(alpha = 0.22f),
            onPrimaryContainer = Color(0xFFF9EAD9),
            secondary = AmberGold,
            onSecondary = Color(0xFF241300),
            secondaryContainer = AmberGold.copy(alpha = 0.20f),
            onSecondaryContainer = Color(0xFFFFE4C2),
            tertiary = VioletAccent,
            onTertiary = Color(0xFF201029),
            background = MidnightBg,
            onBackground = TextPrimaryDark,
            surface = MidnightSurface,
            onSurface = TextPrimaryDark,
            surfaceVariant = MidnightSurfaceElevated,
            onSurfaceVariant = TextSecondaryDark,
            outline = MidnightOutline,
            error = Color(0xFFF27D7D),
            onError = Color(0xFF330A0A)
        )
    } else {
        lightColorScheme(
            primary = lightPrimary,
            onPrimary = Color.White,
            primaryContainer = if (environment == StudyEnvironment.MINIMAL) LightPrimaryContainer else lightPrimary.copy(alpha = 0.16f),
            onPrimaryContainer = if (environment == StudyEnvironment.MINIMAL) LightOnPrimaryContainer else lightPrimary,
            secondary = AmberGold,
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFF6E3CA),
            onSecondaryContainer = Color(0xFF4A2B07),
            tertiary = VioletAccent,
            onTertiary = Color.White,
            background = LightBg,
            onBackground = LightTextPrimary,
            surface = LightSurface,
            onSurface = LightTextPrimary,
            surfaceVariant = LightSurfaceVariant,
            onSurfaceVariant = LightTextSecondary,
            outline = LightOutline,
            error = CoralError,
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
