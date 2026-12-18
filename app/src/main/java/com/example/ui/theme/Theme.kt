package com.example.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R

enum class WallpaperStyle(
    val id: String,
    val title: String,
    val subtitle: String,
    @DrawableRes val drawableRes: Int?,
    val prefersDarkSurface: Boolean
) {
    NONE(
        id = "none",
        title = "Off",
        subtitle = "Solid color",
        drawableRes = null,
        prefersDarkSurface = false
    ),
    GALAXY(
        id = "galaxy",
        title = "Galaxy",
        subtitle = "Nebula stars",
        drawableRes = R.drawable.wallpaper_galaxy_nebula_1797614106767,
        prefersDarkSurface = true
    ),
    NATURE(
        id = "nature",
        title = "Nature",
        subtitle = "Misty pines",
        drawableRes = R.drawable.wallpaper_nature_mist_1797614107730,
        prefersDarkSurface = false
    ),
    LIQUID_GLASS(
        id = "liquid_glass",
        title = "Liquid Glass",
        subtitle = "Prism sheen",
        drawableRes = R.drawable.wallpaper_liquid_glass_1797614106847,
        prefersDarkSurface = false
    ),
    AURORA(
        id = "aurora",
        title = "Aurora Lake",
        subtitle = "Night lights",
        drawableRes = R.drawable.wallpaper_aurora_lake_1797614107728,
        prefersDarkSurface = true
    );

    companion object {
        fun fromId(raw: String?): WallpaperStyle =
            entries.firstOrNull { it.id == raw } ?: NONE

        val wallpaperChoices: List<WallpaperStyle> =
            listOf(GALAXY, NATURE, LIQUID_GLASS, AURORA)
    }
}

fun effectiveIsDark(themeStyle: AppThemeStyle, wallpaperStyle: WallpaperStyle): Boolean =
    themeStyle.isDark || wallpaperStyle.prefersDarkSurface

@Immutable
data class ThemeAccents(
    val isDark: Boolean,
    val hasWallpaper: Boolean,
    val frostedGlassEnabled: Boolean,
    val cardSurface: Color,
    val cardBorder: Color,
    val cardShadowElevation: Dp,
    val chromeSurface: Color,
    val wallpaperScrim: Color,
    val oralGradientStart: Color,
    val oralGradientEnd: Color,
    val writtenGradientStart: Color,
    val writtenGradientEnd: Color,
    val progressTrack: Color,
    val softButtonSurface: Color
)

val LocalThemeAccents = staticCompositionLocalOf {
    ThemeAccents(
        isDark = false,
        hasWallpaper = false,
        frostedGlassEnabled = true,
        cardSurface = SoftWhiteCard,
        cardBorder = SoftBorder.copy(alpha = 0.85f),
        cardShadowElevation = 3.dp,
        chromeSurface = SoftWhiteCard,
        wallpaperScrim = Color.Transparent,
        oralGradientStart = SoftApricotDeep,
        oralGradientEnd = SoftApricot,
        writtenGradientStart = SoftIndigo,
        writtenGradientEnd = SoftIndigoLight,
        progressTrack = Color.White.copy(alpha = 0.72f),
        softButtonSurface = Color.White.copy(alpha = 0.85f)
    )
}

fun Color.contrastingForeground(): Color =
    if (luminance() > 0.42f) Color(0xFF141722) else Color.White

enum class AppThemeStyle(
    val id: String,
    val title: String,
    val subtitle: String,
    val isDark: Boolean,
    val previewBackground: Color,
    val previewSwatches: List<Color>
) {
    IVORY_SAPPHIRE(
        id = "ivory_sapphire",
        title = "Ivory Sapphire",
        subtitle = "Sapphire • Terracotta • Sage",
        isDark = false,
        previewBackground = Color(0xFFF9F7F3),
        previewSwatches = listOf(Color(0xFF3E4C9A), Color(0xFFC67A4B), Color(0xFF2E8B6E))
    ),
    ROSEWOOD_GOLD(
        id = "rosewood_gold",
        title = "Rosewood & Gold",
        subtitle = "Rosewood • Gold • Olive Sage",
        isDark = false,
        previewBackground = Color(0xFFFBF7F6),
        previewSwatches = listOf(Color(0xFF9E4760), Color(0xFFB8823A), Color(0xFF3D7A67))
    ),
    BOTANICAL_SAGE(
        id = "botanical_sage",
        title = "Botanical Sage",
        subtitle = "Forest Moss • Amber • Teal",
        isDark = false,
        previewBackground = Color(0xFFF4F8F5),
        previewSwatches = listOf(Color(0xFF2A6B54), Color(0xFFC47539), Color(0xFF386B8A))
    ),
    LAVENDER_DUSK(
        id = "lavender_dusk",
        title = "Lavender Dusk",
        subtitle = "Plum Violet • Coral • Seafoam",
        isDark = false,
        previewBackground = Color(0xFFF7F5FB),
        previewSwatches = listOf(Color(0xFF654E92), Color(0xFFC96A57), Color(0xFF2D8078))
    ),
    ESPRESSO_CREAM(
        id = "espresso_cream",
        title = "Espresso Cream",
        subtitle = "Espresso • Clay • Forest",
        isDark = false,
        previewBackground = Color(0xFFFAF6F1),
        previewSwatches = listOf(Color(0xFF624634), Color(0xFFB86442), Color(0xFF3B785E))
    ),
    MIDNIGHT_VELVET(
        id = "midnight_velvet",
        title = "Midnight Velvet",
        subtitle = "Dark Study • Indigo • Apricot",
        isDark = true,
        previewBackground = Color(0xFF191D29),
        previewSwatches = listOf(Color(0xFF99AAFF), Color(0xFFF0B084), Color(0xFF74DAB6))
    );

    companion object {
        fun fromId(raw: String?): AppThemeStyle =
            entries.firstOrNull { it.id == raw } ?: IVORY_SAPPHIRE
    }
}

private val IvorySapphireScheme = lightColorScheme(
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

private val RosewoodGoldScheme = lightColorScheme(
    primary = Color(0xFF9E4760),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFAEBEF),
    onPrimaryContainer = Color(0xFF732B40),
    secondary = Color(0xFFB8823A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFBF2E2),
    onSecondaryContainer = Color(0xFF754D17),
    tertiary = Color(0xFF3D7A67),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE7F3EE),
    onTertiaryContainer = Color(0xFF1C5141),
    background = Color(0xFFFBF7F6),
    onBackground = Color(0xFF26181D),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF26181D),
    surfaceVariant = Color(0xFFF5ECEA),
    onSurfaceVariant = Color(0xFF756167),
    outline = Color(0xFFEADAD7),
    error = SoftErrorCrimson,
    onError = Color.White,
    errorContainer = SoftErrorContainer,
    onErrorContainer = SoftErrorText
)

private val BotanicalSageScheme = lightColorScheme(
    primary = Color(0xFF2A6B54),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE5F3ED),
    onPrimaryContainer = Color(0xFF184A38),
    secondary = Color(0xFFC47539),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFDF0E4),
    onSecondaryContainer = Color(0xFF804518),
    tertiary = Color(0xFF386B8A),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE6F1F7),
    onTertiaryContainer = Color(0xFF1B4763),
    background = Color(0xFFF4F8F5),
    onBackground = Color(0xFF16241E),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF16241E),
    surfaceVariant = Color(0xFFE9F0EB),
    onSurfaceVariant = Color(0xFF5B6F65),
    outline = Color(0xFFD6E2DA),
    error = SoftErrorCrimson,
    onError = Color.White,
    errorContainer = SoftErrorContainer,
    onErrorContainer = SoftErrorText
)

private val LavenderDuskScheme = lightColorScheme(
    primary = Color(0xFF654E92),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEFEBF9),
    onPrimaryContainer = Color(0xFF47346E),
    secondary = Color(0xFFC96A57),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFCECE8),
    onSecondaryContainer = Color(0xFF853728),
    tertiary = Color(0xFF2D8078),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE6F4F2),
    onTertiaryContainer = Color(0xFF17534D),
    background = Color(0xFFF7F5FB),
    onBackground = Color(0xFF1E192B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1E192B),
    surfaceVariant = Color(0xFFEFEBF6),
    onSurfaceVariant = Color(0xFF69617B),
    outline = Color(0xFFE0D8EC),
    error = SoftErrorCrimson,
    onError = Color.White,
    errorContainer = SoftErrorContainer,
    onErrorContainer = SoftErrorText
)

private val EspressoCreamScheme = lightColorScheme(
    primary = Color(0xFF624634),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF3ECE6),
    onPrimaryContainer = Color(0xFF452E20),
    secondary = Color(0xFFB86442),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFCEEE8),
    onSecondaryContainer = Color(0xFF7D3B20),
    tertiary = Color(0xFF3B785E),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE7F3ED),
    onTertiaryContainer = Color(0xFF1E503B),
    background = Color(0xFFFAF6F1),
    onBackground = Color(0xFF231B15),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF231B15),
    surfaceVariant = Color(0xFFF1EAE1),
    onSurfaceVariant = Color(0xFF736459),
    outline = Color(0xFFE4D9CB),
    error = SoftErrorCrimson,
    onError = Color.White,
    errorContainer = SoftErrorContainer,
    onErrorContainer = SoftErrorText
)

private val MidnightVelvetScheme = darkColorScheme(
    primary = Color(0xFF99AAFF),
    onPrimary = Color(0xFF11131B),
    primaryContainer = Color(0xFF28315E),
    onPrimaryContainer = Color(0xFFE5EAFF),
    secondary = Color(0xFFF0B084),
    onSecondary = Color(0xFF2A1508),
    secondaryContainer = Color(0xFF4F311D),
    onSecondaryContainer = Color(0xFFFDECE0),
    tertiary = Color(0xFF74DAB6),
    onTertiary = Color(0xFF06261B),
    tertiaryContainer = Color(0xFF184637),
    onTertiaryContainer = Color(0xFFE3F8F0),
    background = VelvetBg,
    onBackground = VelvetInk,
    surface = VelvetCard,
    onSurface = VelvetInk,
    surfaceVariant = VelvetCardHigh,
    onSurfaceVariant = Color(0xFFA4AAC0),
    outline = Color(0xFF32394F),
    error = Color(0xFFF499A4),
    onError = Color(0xFF4A0E18),
    errorContainer = Color(0xFF5A1D28),
    onErrorContainer = Color(0xFFFFD9DE)
)

private fun colorSchemeFor(style: AppThemeStyle): ColorScheme = when (style) {
    AppThemeStyle.IVORY_SAPPHIRE -> IvorySapphireScheme
    AppThemeStyle.ROSEWOOD_GOLD -> RosewoodGoldScheme
    AppThemeStyle.BOTANICAL_SAGE -> BotanicalSageScheme
    AppThemeStyle.LAVENDER_DUSK -> LavenderDuskScheme
    AppThemeStyle.ESPRESSO_CREAM -> EspressoCreamScheme
    AppThemeStyle.MIDNIGHT_VELVET -> MidnightVelvetScheme
}

private fun accentsFor(
    style: AppThemeStyle,
    colorScheme: ColorScheme,
    wallpaperStyle: WallpaperStyle,
    frostedGlassEnabled: Boolean
): ThemeAccents {
    val isDark = effectiveIsDark(style, wallpaperStyle)
    val hasWallpaper = wallpaperStyle.drawableRes != null
    val useGlass = hasWallpaper && frostedGlassEnabled

    val (oralStart, oralEnd, writtenStart, writtenEnd) = if (isDark && !style.isDark) {
        when (wallpaperStyle) {
            WallpaperStyle.AURORA -> listOf(
                Color(0xFF1D6E6B), Color(0xFF2D9B8C),
                Color(0xFF1F406E), Color(0xFF3964A3)
            )
            else -> listOf(
                Color(0xFF6B3E8E), Color(0xFF8C59B5),
                Color(0xFF2B3878), Color(0xFF475BA8)
            )
        }
    } else when (style) {
        AppThemeStyle.IVORY_SAPPHIRE -> listOf(SoftApricotDeep, SoftApricot, SoftIndigo, SoftIndigoLight)
        AppThemeStyle.ROSEWOOD_GOLD -> listOf(Color(0xFFA26E2B), Color(0xFFC48B45), Color(0xFF87384F), Color(0xFFAE556F))
        AppThemeStyle.BOTANICAL_SAGE -> listOf(Color(0xFFA85E26), Color(0xFFC87A3B), Color(0xFF235B47), Color(0xFF388369))
        AppThemeStyle.LAVENDER_DUSK -> listOf(Color(0xFFB25543), Color(0xFFD1725C), Color(0xFF543E7E), Color(0xFF7B63AC))
        AppThemeStyle.ESPRESSO_CREAM -> listOf(Color(0xFF9D4F30), Color(0xFFC2704E), Color(0xFF523828), Color(0xFF7B5A45))
        AppThemeStyle.MIDNIGHT_VELVET -> listOf(Color(0xFF8E4E2B), Color(0xFFB3693F), Color(0xFF2F3B78), Color(0xFF4858A6))
    }

    val cardSurface = when {
        useGlass && isDark -> Color(0xFF141828).copy(alpha = 0.66f)
        useGlass -> Color.White.copy(alpha = 0.72f)
        else -> colorScheme.surface
    }

    val cardBorder = when {
        useGlass && isDark -> Color.White.copy(alpha = 0.20f)
        useGlass -> Color.White.copy(alpha = 0.88f)
        else -> colorScheme.outline.copy(alpha = 0.85f)
    }

    val chromeSurface = when {
        useGlass && isDark -> Color(0xFF121625).copy(alpha = 0.74f)
        useGlass -> Color.White.copy(alpha = 0.78f)
        else -> colorScheme.surface
    }

    val wallpaperScrim = when {
        !hasWallpaper -> Color.Transparent
        wallpaperStyle == WallpaperStyle.GALAXY -> Color(0xFF0A0B14).copy(alpha = 0.20f)
        wallpaperStyle == WallpaperStyle.AURORA -> Color(0xFF07111C).copy(alpha = 0.26f)
        isDark -> Color(0xFF0E121E).copy(alpha = 0.56f) // dark theme over light Nature/Glass wallpaper
        wallpaperStyle == WallpaperStyle.NATURE -> Color(0xFFF3F8F5).copy(alpha = 0.24f)
        wallpaperStyle == WallpaperStyle.LIQUID_GLASS -> Color(0xFFF7F8FC).copy(alpha = 0.14f)
        else -> Color.Transparent
    }

    return ThemeAccents(
        isDark = isDark,
        hasWallpaper = hasWallpaper,
        frostedGlassEnabled = useGlass,
        cardSurface = cardSurface,
        cardBorder = cardBorder,
        cardShadowElevation = if (useGlass) 0.dp else 3.dp,
        chromeSurface = chromeSurface,
        wallpaperScrim = wallpaperScrim,
        oralGradientStart = if (useGlass) oralStart.copy(alpha = 0.86f) else oralStart,
        oralGradientEnd = if (useGlass) oralEnd.copy(alpha = 0.82f) else oralEnd,
        writtenGradientStart = if (useGlass) writtenStart.copy(alpha = 0.86f) else writtenStart,
        writtenGradientEnd = if (useGlass) writtenEnd.copy(alpha = 0.82f) else writtenEnd,
        progressTrack = if (isDark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.72f),
        softButtonSurface = if (isDark) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.85f)
    )
}

val AppShapes = Shapes(
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun HscCommerceTheme(
    themeStyle: AppThemeStyle = AppThemeStyle.IVORY_SAPPHIRE,
    wallpaperStyle: WallpaperStyle = WallpaperStyle.NONE,
    frostedGlassEnabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val isDark = effectiveIsDark(themeStyle, wallpaperStyle)
    val baseScheme = if (isDark && !themeStyle.isDark) MidnightVelvetScheme else colorSchemeFor(themeStyle)
    val colorScheme = if (wallpaperStyle == WallpaperStyle.AURORA && isDark && !themeStyle.isDark) {
        baseScheme.copy(
            primary = Color(0xFF7BE4C8),
            onPrimary = Color(0xFF06261E),
            primaryContainer = Color(0xFF143C38),
            onPrimaryContainer = Color(0xFFDCFBF2),
            secondary = Color(0xFF9AC2FF),
            onSecondary = Color(0xFF0D2142),
            secondaryContainer = Color(0xFF1E3254),
            onSecondaryContainer = Color(0xFFE3EEFF)
        )
    } else if (wallpaperStyle == WallpaperStyle.GALAXY && isDark && !themeStyle.isDark) {
        baseScheme.copy(
            primary = Color(0xFFB39DFF),
            onPrimary = Color(0xFF1B1040),
            primaryContainer = Color(0xFF2F2359),
            onPrimaryContainer = Color(0xFFEDE6FF),
            secondary = Color(0xFFF2A6C9),
            onSecondary = Color(0xFF3A1024),
            secondaryContainer = Color(0xFF522238),
            onSecondaryContainer = Color(0xFFFFE5F0)
        )
    } else {
        baseScheme
    }
    val accents = accentsFor(themeStyle, colorScheme, wallpaperStyle, frostedGlassEnabled)

    CompositionLocalProvider(LocalThemeAccents provides accents) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
