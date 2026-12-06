package com.nasara.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Nasara Design Tokens — Minimalist Kente Editorial Luxury × Apple Porcelain Light Mode.
 *
 * Color grammar drawn directly from authentic Akan Kente symbolism with 60/30/10 restraint:
 * - 60% Fitaa (Warm Alabaster / Porcelain White): Purity, breathing space, calm clarity.
 * - 30% Tuntum (Obsidian Charcoal): Razor-sharp editorial typography and hairline structure.
 * - 10% Ahaban Emerald + Sika Futuro Gold + restrained Kokoo Terracotta & Bibrise Indigo.
 */
object NasaraPalette {
    // 60% Fitaa — Warm Porcelain Canvas & Gallery Cards
    val CanvasFitaa = Color(0xFFFAF9F5)
    val SurfacePure = Color(0xFFFFFFFF)
    val SurfaceLinen = Color(0xFFF3F0E8)
    val SurfaceHover = Color(0xFFEDE9DF)
    val BorderHairline = Color(0xFFE5DFD3)
    val BorderStrong = Color(0xFFD4CCB9)

    // 30% Tuntum — High-Contrast Editorial Ink
    val InkTuntum = Color(0xFF15181C)
    val InkSecondary = Color(0xFF565D66)
    val InkMuted = Color(0xFF848B94)

    // 10% Royal Kente Semantic Accents
    val EmeraldAhaban = Color(0xFF0D6B46)
    val EmeraldVibrant = Color(0xFF148E5D)
    val EmeraldLeafLight = Color(0xFF2FA874)
    val EmeraldSoft = Color(0xFFEAF5EF)
    val EmeraldBorder = Color(0xFFC3E3D3)

    val GoldSika = Color(0xFFBD8A20)
    val GoldLuminous = Color(0xFFDBA73B)
    val GoldSoft = Color(0xFFFAF3E0)
    val GoldBorder = Color(0xFFEAD7A4)

    val TerracottaKokoo = Color(0xFFA7452B)
    val TerracottaSoft = Color(0xFFF8ECE7)

    val IndigoBibrise = Color(0xFF233B54)
    val IndigoSoft = Color(0xFFEDF2F7)
}

private val NasaraColorScheme = lightColorScheme(
    primary = NasaraPalette.EmeraldAhaban,
    onPrimary = Color.White,
    primaryContainer = NasaraPalette.EmeraldSoft,
    onPrimaryContainer = NasaraPalette.EmeraldAhaban,
    secondary = NasaraPalette.GoldSika,
    onSecondary = Color.White,
    secondaryContainer = NasaraPalette.GoldSoft,
    onSecondaryContainer = NasaraPalette.InkTuntum,
    tertiary = NasaraPalette.IndigoBibrise,
    background = NasaraPalette.CanvasFitaa,
    onBackground = NasaraPalette.InkTuntum,
    surface = NasaraPalette.SurfacePure,
    onSurface = NasaraPalette.InkTuntum,
    surfaceVariant = NasaraPalette.SurfaceLinen,
    onSurfaceVariant = NasaraPalette.InkSecondary,
    outline = NasaraPalette.BorderHairline,
    outlineVariant = NasaraPalette.BorderStrong,
)

private val NasaraTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.4).sp,
        color = NasaraPalette.InkTuntum,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.3).sp,
        color = NasaraPalette.InkTuntum,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp,
        color = NasaraPalette.InkTuntum,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.1).sp,
        color = NasaraPalette.InkTuntum,
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = NasaraPalette.InkTuntum,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 20.sp,
        color = NasaraPalette.InkSecondary,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        color = NasaraPalette.InkMuted,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.5.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.6.sp,
        color = NasaraPalette.InkSecondary,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        lineHeight = 13.sp,
        letterSpacing = 1.2.sp,
        color = NasaraPalette.InkMuted,
    ),
)

@Composable
fun NasaraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NasaraColorScheme,
        typography = NasaraTypography,
        content = content,
    )
}
