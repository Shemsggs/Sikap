package com.sikap.reviewer.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val lightColors = lightColorScheme(
    primary = Color(0xFF4F46E5),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE9E8FF),
    onPrimaryContainer = Color(0xFF211A73),
    secondary = Color(0xFF087369),
    onSecondary = Color.White,
    tertiary = Color(0xFF8A5100),
    onTertiary = Color.White,
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF151C2F),
    surface = Color(0xFFF8FAFC),
    onSurface = Color(0xFF151C2F),
    surfaceContainer = Color(0xFFEEF1F7),
    onSurfaceVariant = Color(0xFF49536A),
)

private val darkColors = darkColorScheme(
    primary = Color(0xFFBFBCFF),
    onPrimary = Color(0xFF242071),
    primaryContainer = Color(0xFF303075),
    onPrimaryContainer = Color(0xFFE9E8FF),
    secondary = Color(0xFF70DED0),
    onSecondary = Color(0xFF003731),
    tertiary = Color(0xFFFFC677),
    onTertiary = Color(0xFF4C2A00),
    background = Color(0xFF0F172A),
    onBackground = Color(0xFFE8ECF9),
    surface = Color(0xFF0F172A),
    onSurface = Color(0xFFE8ECF9),
    surfaceContainer = Color(0xFF192238),
    onSurfaceVariant = Color(0xFFB9C3D9),
)

private val shapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
)

@Composable
fun SikapTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) darkColors else lightColors,
        shapes = shapes,
        content = content,
    )
}
