package com.ksp.adhdplanner.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Light Theme — soft pastel, premium calm
val LightPrimary = Color(0xFF7C6DFB)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFE7E2FF)
val LightOnPrimaryContainer = Color(0xFF2A1A8E)

val LightSecondary = Color(0xFFFF6B9D)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFFFD9E5)
val LightOnSecondaryContainer = Color(0xFF7A1E40)

val LightTertiary = Color(0xFF4ECCA3)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFCFF5E3)
val LightOnTertiaryContainer = Color(0xFF0F4A37)

val LightBackground = Color(0xFFFAFBFD)
val LightOnBackground = Color(0xFF1A1A24)
val LightSurface = Color(0xFFFFFFFF)
val LightOnSurface = Color(0xFF1A1A24)
val LightSurfaceVariant = Color(0xFFF1F0F7)
val LightOnSurfaceVariant = Color(0xFF5A5A6B)
val LightOutline = Color(0xFFE2E1EC)
val LightOutlineVariant = Color(0xFFEEEDF4)

val LightError = Color(0xFFE5484D)
val LightOnError = Color(0xFFFFFFFF)

// Dark Theme — true dark, soft elevated, neon accents
val DarkPrimary = Color(0xFFB39BFF)
val DarkOnPrimary = Color(0xFF1A0A55)
val DarkPrimaryContainer = Color(0xFF3A2A9E)
val DarkOnPrimaryContainer = Color(0xFFE7E2FF)

val DarkSecondary = Color(0xFFFF8FB7)
val DarkOnSecondary = Color(0xFF55102C)
val DarkSecondaryContainer = Color(0xFF7A1E40)
val DarkOnSecondaryContainer = Color(0xFFFFD9E5)

val DarkTertiary = Color(0xFF6FE8C0)
val DarkOnTertiary = Color(0xFF003826)
val DarkTertiaryContainer = Color(0xFF1F6E55)
val DarkOnTertiaryContainer = Color(0xFFCFF5E3)

val DarkBackground = Color(0xFF0A0A12)
val DarkOnBackground = Color(0xFFEDEDF5)
val DarkSurface = Color(0xFF14141E)
val DarkOnSurface = Color(0xFFEDEDF5)
val DarkSurfaceVariant = Color(0xFF1E1E2C)
val DarkOnSurfaceVariant = Color(0xFFB0B0C0)
val DarkOutline = Color(0xFF2C2C3D)
val DarkOutlineVariant = Color(0xFF22222F)

val DarkError = Color(0xFFFF6B70)
val DarkOnError = Color(0xFF690005)

// Semantic Priority colors
val PriorityHigh = Color(0xFFFF6B6B)
val PriorityMedium = Color(0xFFFFB547)
val PriorityLow = Color(0xFF4ECCA3)

// Category colors
val CategoryWork = Color(0xFF7C6DFB)
val CategoryHealth = Color(0xFF4ECCA3)
val CategoryPersonal = Color(0xFFFF6B9D)
val CategoryLearning = Color(0xFFFFB547)
val CategoryHome = Color(0xFF6FB8FF)

// Gradients
data class GradientPair(val start: Color, val end: Color) {
    fun brush(): Brush = Brush.linearGradient(listOf(start, end))
}

val GradientLavender = GradientPair(Color(0xFF8B7BFF), Color(0xFFC7A4FF))
val GradientCoral = GradientPair(Color(0xFFFF7B92), Color(0xFFFFB07A))
val GradientMint = GradientPair(Color(0xFF4ECCA3), Color(0xFF6FE8C0))
val GradientSky = GradientPair(Color(0xFF6FB8FF), Color(0xFFA4C9FF))
val GradientSunset = GradientPair(Color(0xFFFF6B9D), Color(0xFFFFB547))
val GradientNight = GradientPair(Color(0xFF3A2A9E), Color(0xFF7A1E40))
