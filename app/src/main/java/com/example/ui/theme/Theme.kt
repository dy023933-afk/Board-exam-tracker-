package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = VelvetIndigo,
    onPrimary = VelvetBg,
    primaryContainer = Color(0xFF2B3563),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = VelvetApricot,
    onSecondary = Color(0xFF3E1D04),
    secondaryContainer = Color(0xFF5A3114),
    onSecondaryContainer = SoftApricotContainer,
    tertiary = VelvetMint,
    onTertiary = Color(0xFF052E1E),
    tertiaryContainer = Color(0xFF134834),
    onTertiaryContainer = SoftMintContainer,
    background = VelvetBg,
    onBackground = VelvetInk,
    surface = VelvetCard,
    onSurface = VelvetInk,
    surfaceVariant = VelvetCardHigh,
    onSurfaceVariant = VelvetInkSecondary,
    outline = Color(0xFF313A54),
    error = VelvetRose,
    onError = Color(0xFF4A0A1A)
)

private val LightColorScheme = lightColorScheme(
    primary = SoftIndigo,
    onPrimary = Color.White,
    primaryContainer = SoftIndigoContainer,
    onPrimaryContainer = SoftIndigo,
    secondary = SoftApricot,
    onSecondary = Color.White,
    secondaryContainer = SoftApricotContainer,
    onSecondaryContainer = SoftApricotText,
    tertiary = SoftMint,
    onTertiary = Color.White,
    tertiaryContainer = SoftMintContainer,
    onTertiaryContainer = SoftMintText,
    background = SoftPaper,
    onBackground = SoftInkPrimary,
    surface = SoftWhiteCard,
    onSurface = SoftInkPrimary,
    surfaceVariant = SoftLavenderSurface,
    onSurfaceVariant = SoftInkSecondary,
    outline = SoftBorder,
    error = SoftRose,
    onError = Color.White,
    errorContainer = SoftRoseContainer,
    onErrorContainer = SoftRoseText
)

val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun HscCommerceTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
