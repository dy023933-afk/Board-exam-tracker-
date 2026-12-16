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
    primaryContainer = Color(0xFF28315E),
    onPrimaryContainer = Color(0xFFE5EAFF),
    secondary = VelvetApricot,
    onSecondary = Color(0xFF3A1E0C),
    secondaryContainer = Color(0xFF52321E),
    onSecondaryContainer = SoftApricotContainer,
    tertiary = VelvetMint,
    onTertiary = Color(0xFF072D21),
    tertiaryContainer = Color(0xFF174738),
    onTertiaryContainer = SoftMintContainer,
    background = VelvetBg,
    onBackground = VelvetInk,
    surface = VelvetCard,
    onSurface = VelvetInk,
    surfaceVariant = VelvetCardHigh,
    onSurfaceVariant = VelvetInkSecondary,
    outline = Color(0xFF30364B),
    error = Color(0xFFF499A4),
    onError = Color(0xFF4A0E18)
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
    error = SoftErrorCrimson,
    onError = Color.White,
    errorContainer = SoftErrorContainer,
    onErrorContainer = SoftErrorText
)

val AppShapes = Shapes(
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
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
